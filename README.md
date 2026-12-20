# Living TV Home

Living TV Home is an Android TV launcher built on [CleanYourTV](https://github.com/Gathin23/cleanyourtv) **launcher 3.7**. CleanYourTV and its contributors provide the launcher, app navigation, settings, and device compatibility. This independent project adds bundled background designs and optional motion effects. It does not claim the CleanYourTV work as its own.

The screenshot shows the first included design, **Itachi Sharingan**: a rainy ninja with animated eyes. A full-screen gallery previews each bundled design before selection. The gallery also includes **Itachi Mangekyou**, **Inosuke Hashibira**, **Assassin’s Creed Storm**, and **Naruto · Kurama Chakra**. Users choose among designs shipped with the app; the app does not import images from the user's gallery.

![Example ninja design on a Sony Android TV](docs/preview.png)

![Built-in design gallery on Android TV](docs/design-gallery.png)

[Deutsche Anleitung](README.de.md)

## Use on the TV

Open **Living TV Home → Launcher settings → Background design**. Use Left and Right on the remote to preview the two Itachi designs, Inosuke, Storm, Naruto, or **No design**, then press OK. Each design keeps its own motion: Itachi's eyes track focus; Inosuke's separate head layer turns and blue mist follows focus; Storm's rain leans toward the selected item; Naruto's chakra tails sway toward it while a Rasengan forms in his hand. Opening an app shows the selected design's transition. Motion and sound can be switched off in Launcher settings.

With either ninja design, a short crow flight and crow call play when you open an app. **Launcher settings**, directly below the design card, has separate switches for the crow motion and sound. The sound is a public-domain [American Crow recording by G McGrane](https://commons.wikimedia.org/wiki/File:American_Crow.ogg); no anime voice recording is included.

A personal build can place an optional `ninja_activation_local.m4a` in `app/src/main/res/raw/` to replace the crow sound. That file is ignored by Git and is never part of the public source.

Naruto's scene is composed from separate village and character images with tails and Rasengan motion drawn in Java. On OK, the Rasengan flies toward the selected app. A personal build can add `naruto_rasengan_local.mp3` to `app/src/main/res/raw/` for the sound; this file is Git-ignored and not included in the public source.

To add a design to the source, place its image in `app/src/main/res/drawable-nodpi/`, add its title to `strings.xml`, and register it in `DesignCatalog.java`. Mark `ninjaEyes` as `false` unless the artwork uses the same eye coordinates; create a dedicated motion effect for a different face.

You can open Living TV Home from the TV's app list, even if another launcher is the default. To make it the Home screen, press the remote's Home button and choose Living TV Home when Android asks.

The initial dock has five positions: 30nama, YouTube, Joyn, Prime Video, and OwnTV. Missing apps are filled from installed apps. You can change this list in `app/src/main/res/values/config.xml` before building. Other launcher settings can be changed on the TV.

## Build and install

Install JDK 17, Android SDK Platform 34, and Build Tools 34.0.0. Build from source:

```sh
./gradlew assembleDebug
```

On Windows use `gradlew.bat assembleDebug`. The APK is at `app/build/outputs/apk/debug/app-debug.apk`. If needed, put `sdk.dir=/path/to/Android/Sdk` in an untracked `local.properties` file.

Connect the computer and Android TV to the same network, enable ADB debugging in the TV's Developer options, and approve your own computer on the TV. Replace `<TV_IP>` with the TV's local IP:

```sh
adb connect <TV_IP>:5555
adb -s <TV_IP>:5555 install -r app/build/outputs/apk/debug/app-debug.apk
```

If the Home chooser does not appear, Android can set the launcher explicitly:

```sh
adb -s <TV_IP>:5555 shell cmd package set-home-activity --user 0 dev.nextechquantum.ninjatvhome/com.gathin.tvhome.MainActivity
```

The default package ID remains `dev.nextechquantum.ninjatvhome` for upgrade compatibility. If you previously built with a custom `launcherApplicationId`, use the same value again; Android treats a different package ID as another app. Do not remove the stock launcher or core TV packages. Turn debugging off when you are finished, unless you intentionally keep it enabled.

## Credit and license

**Launcher foundation:** [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv), by its original contributors, under the [MIT license](LICENSE). Their launcher and compatibility improvements are the foundation of this project. The bundled designs and eye tracking are our additions. This project is not affiliated with CleanYourTV, Sony, or the streaming services shown in the example.

**Storm artwork and layered weather effect:** adapted from [xxxpanixxx84-pixel/Android-TV-Launcher](https://github.com/xxxpanixxx84-pixel/Android-TV-Launcher), commit `a140750`, with credit to its creator. This project adds focus-directed rain and the OK lightning strike. The optional voice/effect clips used on a personal TV are excluded from this public repository.
