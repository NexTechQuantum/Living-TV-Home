"""Generate the Living TV Home icon and Android TV banner from simple shapes."""

from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageFont


ROOT = Path(__file__).resolve().parents[1] / "app" / "src" / "main" / "res"
S = 4


def font(size, bold=False):
    candidates = (
        [Path("C:/Windows/Fonts/segoeuib.ttf"), Path("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf")]
        if bold else
        [Path("C:/Windows/Fonts/segoeui.ttf"), Path("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf")]
    )
    for candidate in candidates:
        if candidate.exists():
            return ImageFont.truetype(str(candidate), size * S)
    raise FileNotFoundError("Install Segoe UI or DejaVu Sans to regenerate the banner")


def gradient(size, top, bottom):
    im = Image.new("RGB", size)
    px = im.load()
    for y in range(size[1]):
        t = y / max(1, size[1] - 1)
        color = tuple(int(a * (1 - t) + b * t) for a, b in zip(top, bottom))
        for x in range(size[0]):
            px[x, y] = color
    return im


def mark(canvas, x, y, side):
    """Draw a compact TV frame containing three selectable design cards."""
    unit = side / 256
    def box(coords):
        return tuple(round((x + coords[i] * unit) if i % 2 == 0 else (y + coords[i] * unit)) for i in range(4))
    def radius(v):
        return round(v * unit)

    glow = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    g = ImageDraw.Draw(glow)
    g.rounded_rectangle(box((18, 30, 238, 210)), radius(34), fill=(39, 208, 213, 100))
    canvas.alpha_composite(glow.filter(ImageFilter.GaussianBlur(radius(20))))

    d = ImageDraw.Draw(canvas)
    d.rounded_rectangle(box((16, 29, 240, 211)), radius(31), fill=(231, 248, 253, 255))
    d.rounded_rectangle(box((23, 36, 233, 204)), radius(25), fill=(11, 24, 43, 255))
    d.rounded_rectangle(box((38, 51, 101, 188)), radius(14), fill=(37, 74, 113, 255))
    d.rounded_rectangle(box((105, 51, 168, 188)), radius(14), fill=(36, 192, 198, 255))
    d.rounded_rectangle(box((172, 51, 218, 188)), radius(14), fill=(111, 92, 181, 255))
    d.ellipse(box((121, 67, 154, 100)), fill=(160, 247, 232, 210))
    d.rounded_rectangle(box((83, 218, 173, 228)), radius(5), fill=(231, 248, 253, 255))
    d.rounded_rectangle(box((108, 205, 148, 222)), radius(5), fill=(231, 248, 253, 255))


def save_icon():
    size = 512 * S
    background = gradient((size, size), (19, 42, 68), (8, 15, 32)).convert("RGBA")
    mark(background, 70 * S, 102 * S, 372 * S)
    background.convert("RGB").resize((512, 512), Image.Resampling.LANCZOS).save(
        ROOT / "mipmap-xhdpi" / "ic_launcher.jpg", quality=94, subsampling=0
    )


def save_banner():
    width, height = 640, 360
    background = gradient((width * S, height * S), (18, 39, 65), (8, 15, 32)).convert("RGBA")
    mark(background, 42 * S, 56 * S, 248 * S)
    d = ImageDraw.Draw(background)
    d.text((316 * S, 124 * S), "LIVING", font=font(40, True), fill=(234, 249, 253, 255))
    d.text((316 * S, 179 * S), "TV HOME", font=font(40, True), fill=(59, 217, 215, 255))
    background.convert("RGB").resize((width, height), Image.Resampling.LANCZOS).save(
        ROOT / "drawable-nodpi" / "banner.jpg", quality=94, subsampling=0
    )


if __name__ == "__main__":
    save_icon()
    save_banner()
