package com.gathin.tvhome;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** GPU-rendered nine-tail backdrop for the Naruto theme. */
public final class NarutoFireGame extends ApplicationAdapter {
    private static final float W = 1672f, H = 941f;
    private static final int TAILS = 9, SEGMENTS = 64;
    private static final float[] END_X = {35f, 165f, 315f, 470f, 330f, 1115f, 1320f, 1510f, 1655f};
    private static final float[] END_Y = {430f, 270f, 140f, 40f, 610f, 55f, 165f, 330f, 520f};
    private SpriteBatch batch;
    private Texture village, naruto, tailAtlas;
    private Texture spark;
    private TextureRegion villageRegion, narutoRegion;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private ShaderProgram fireShader;
    private Mesh tails;
    private float[] vertices;
    private short[] indices;
    private float seconds, focus, logClock;
    private volatile float targetFocus;

    void setFocus(float value) { targetFocus = Math.max(-1f, Math.min(1f, value)); }

    @Override public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(W, H, camera);
        camera.setToOrtho(true, W, H);
        village = new Texture(Gdx.files.internal("naruto/village.png"));
        naruto = new Texture(Gdx.files.internal("naruto/character.png"));
        tailAtlas = new Texture(Gdx.files.internal("naruto/tail_atlas.png"));
        tailAtlas.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Pixmap sparkPixels = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        for (int y = 0; y < 32; y++) for (int x = 0; x < 32; x++) {
            float radius = (float) Math.hypot(x - 15.5f, y - 15.5f) / 15.5f;
            float alpha = Math.max(0f, 1f - radius);
            sparkPixels.setColor(1f, .82f, .25f, alpha * alpha);
            sparkPixels.drawPixel(x, y);
        }
        spark = new Texture(sparkPixels);
        sparkPixels.dispose();
        villageRegion = new TextureRegion(village);
        narutoRegion = new TextureRegion(naruto);
        villageRegion.flip(false, true);
        narutoRegion.flip(false, true);
        final String vertex = "attribute vec2 a_position;\n" +
                "attribute vec2 a_texCoord0;\n" +
                "uniform mat4 u_projTrans;\n" +
                "varying vec2 v_uv;\n" +
                "void main(){v_uv=a_texCoord0;gl_Position=u_projTrans*vec4(a_position,0.0,1.0);}\n";
        final String fragment = "#ifdef GL_ES\nprecision mediump float;\n#endif\n" +
                "varying vec2 v_uv;uniform float u_time;uniform sampler2D u_texture;\n" +
                "float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}\n" +
                "float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);" +
                "return mix(mix(hash(i),hash(i+vec2(1.,0.)),f.x)," +
                "mix(hash(i+vec2(0.,1.)),hash(i+vec2(1.,1.)),f.x),f.y);}\n" +
                "void main(){float t=fract(v_uv.x*3.);float side=fract(v_uv.y*3.);" +
                "vec4 art=texture2D(u_texture,v_uv);float edge=abs(side-.5)*2.;" +
                "float drift=u_time*(.25+.12*t);" +
                "float n=noise(vec2(t*17.-drift*2.,side*7.+drift));" +
                "float fine=noise(vec2(t*73.-u_time*1.6,side*27.+t*11.));" +
                "float rag=.66+.15*n+.09*fine+.07*sin(t*91.+side*18.-u_time*3.);" +
                "float alpha=1.-smoothstep(rag,rag+.19,edge);" +
                "float strand=sin((side-.5)*42.+t*51.+sin(t*19.)*2.-u_time*.55);" +
                "strand=pow(max(0.,strand),7.);" +
                "float strand2=sin((side-.5)*83.-t*76.+u_time*.34);" +
                "strand2=pow(max(0.,strand2),12.);" +
                "float core=1.-smoothstep(.04,.44,edge);" +
                "float hot=clamp(core*.72+strand*.58+strand2*.31+fine*.15,0.,1.);" +
                "vec3 ember=vec3(.75,.075,.002),orange=vec3(1.,.32,.006);" +
                "vec3 gold=vec3(1.,.69,.035),white=vec3(1.,.96,.62);" +
                "vec3 col=mix(ember,orange,clamp(1.-edge*.72+n*.12,0.,1.));" +
                "col=mix(col,gold,clamp(hot*1.1,0.,1.));" +
                "col=mix(col,white,pow(hot,4.)*.88);" +
                "alpha*=.76+.24*min(1.,hot+strand*.5);" +
                "alpha*=1.-smoothstep(.975,1.,t);" +
                "gl_FragColor=vec4(min(vec3(1.),mix(art.rgb,col,.27)*1.12),art.a*alpha);}\n";
        fireShader = new ShaderProgram(vertex, fragment);
        if (!fireShader.isCompiled()) throw new IllegalStateException(fireShader.getLog());
        int vertexCount = TAILS * (SEGMENTS + 1) * 2;
        vertices = new float[vertexCount * 4];
        indices = new short[TAILS * SEGMENTS * 6];
        for (int tail = 0; tail < TAILS; tail++) {
            int base = tail * (SEGMENTS + 1) * 2;
            for (int j = 0; j < SEGMENTS; j++) {
                int k = (tail * SEGMENTS + j) * 6;
                int a = base + j * 2;
                indices[k] = (short)a; indices[k+1] = (short)(a+1); indices[k+2] = (short)(a+2);
                indices[k+3] = (short)(a+1); indices[k+4] = (short)(a+3); indices[k+5] = (short)(a+2);
            }
        }
        tails = new Mesh(false, vertexCount, indices.length,
                new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"),
                new VertexAttribute(VertexAttributes.Usage.TextureCoordinates, 2, "a_texCoord0"));
        tails.setIndices(indices);
        Gdx.app.log("NarutoFire", "GL=" + Gdx.gl.glGetString(GL20.GL_RENDERER));
    }

    @Override public void resize(int width, int height) { viewport.update(width, height, true); }

    @Override public void render() {
        float dt = Math.min(.05f, Gdx.graphics.getDeltaTime());
        seconds += dt;
        focus += (targetFocus - focus) * Math.min(1f, dt*2.5f);
        Gdx.gl.glClearColor(.02f,.02f,.07f,1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(villageRegion, 0, 0, W, H);
        batch.end();
        updateTails();
        fireShader.bind();
        tailAtlas.bind(0);
        fireShader.setUniformMatrix("u_projTrans", camera.combined);
        fireShader.setUniformf("u_time", seconds);
        fireShader.setUniformi("u_texture", 0);
        tails.render(fireShader, GL20.GL_TRIANGLES);
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        batch.begin();
        for (int i = 0; i < TAILS; i++) for (int p = 0; p < 4; p++) {
            float phase = (seconds * (.13f + p * .021f) + i * .29f + p * .23f) % 1f;
            int step = Math.min(SEGMENTS, 9 + p * 13);
            int k = (i * (SEGMENTS + 1) + step) * 8;
            float x = (vertices[k] + vertices[k + 4]) * .5f;
            float y = (vertices[k + 1] + vertices[k + 5]) * .5f;
            float side = (i + p) % 2 == 0 ? -1f : 1f;
            float drift = phase * 70f;
            float size = 8f + 6f * (1f - phase);
            batch.setColor(1f, .62f, .18f, .36f * (1f - phase));
            batch.draw(spark, x + side * drift - size / 2f,
                    y - drift * .55f - size / 2f, size, size);
        }
        batch.end();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(1f, 1f, 1f, 1f);
        batch.begin();
        batch.draw(narutoRegion, 0, 0, W, H);
        batch.end();
        logClock += dt;
        if (logClock > 3f) {
            Gdx.app.log("NarutoFire", "fps=" + Gdx.graphics.getFramesPerSecond()
                    + " focus=" + focus);
            logClock = 0f;
        }
    }

    private void updateTails() {
        for (int i = 0; i < TAILS; i++) {
            boolean left = i < 5;
            float startX = left ? 765f : 920f;
            float startY = 555f + (left ? i : i-5)*29f;
            float wave = (float)Math.sin(seconds*(1.2f+i*.09f)+i*1.7f);
            float tipX = END_X[i]+focus*105f+wave*22f;
            float tipY = END_Y[i]+(float)Math.sin(seconds*.8f+i)*18f;
            float turn = left ? -1f : 1f;
            float c1x = startX+turn*(170f+i*13f), c1y=startY-126f+wave*18f;
            float c2x=tipX-turn*(185f+i*8f), c2y=tipY+105f+wave*34f;
            for (int j = 0; j <= SEGMENTS; j++) {
                float t=j/(float)SEGMENTS, u=1f-t;
                float x=u*u*u*startX+3f*u*u*t*c1x+3f*u*t*t*c2x+t*t*t*tipX;
                float y=u*u*u*startY+3f*u*u*t*c1y+3f*u*t*t*c2y+t*t*t*tipY;
                float dx=3f*u*u*(c1x-startX)+6f*u*t*(c2x-c1x)+3f*t*t*(tipX-c2x);
                float dy=3f*u*u*(c1y-startY)+6f*u*t*(c2y-c1y)+3f*t*t*(tipY-c2y);
                float len=Math.max(1f,(float)Math.hypot(dx,dy));
                float width=(16f+35f*(float)Math.sin(Math.PI*t))*(float)Math.pow(1f-t,.43f);
                // Uneven flame tongues on both edges break the smooth ribbon silhouette.
                float flareA = Math.max(0f, (float)Math.sin(t*16f+i*2.7f+seconds*.42f));
                float flareB = Math.max(0f, (float)Math.sin(t*19f+i*3.1f-seconds*.38f));
                float leftWidth = width*(.94f+.06f*flareA*flareA)
                        + 3f*flareA*flareA*(float)Math.sin(Math.PI*t);
                float rightWidth = width*(.94f+.06f*flareB*flareB)
                        + 3f*flareB*flareB*(float)Math.sin(Math.PI*t);
                float flutter=(float)Math.sin(t*12f+seconds*1.5f+i*1.7f)
                        *(float)Math.sin(Math.PI*t)*10f;
                x-=dy/len*flutter; y+=dx/len*flutter;
                int k=(i*(SEGMENTS+1)+j)*8;
                vertices[k]=x-dy/len*leftWidth; vertices[k+1]=y+dx/len*leftWidth;
                int col=i%3, row=i/3;
                vertices[k+2]=(col+t)/3f; vertices[k+3]=row/3f;
                vertices[k+4]=x+dy/len*rightWidth; vertices[k+5]=y-dx/len*rightWidth;
                vertices[k+6]=(col+t)/3f; vertices[k+7]=(row+1f)/3f;
            }
        }
        tails.setVertices(vertices);
    }

    @Override public void dispose() {
        batch.dispose(); village.dispose(); naruto.dispose(); tailAtlas.dispose(); spark.dispose();
        tails.dispose(); fireShader.dispose();
    }
}
