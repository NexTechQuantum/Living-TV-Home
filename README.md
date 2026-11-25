# Ninja TV Home

A five-app Android TV launcher with a rainy ninja wallpaper. Its red three-tomoe eyes follow the focused dock app and the Inputs, Wi-Fi, and Settings controls. Foreground hair remains in front of the right eye. Built as a personal fork of [CleanYourTV](https://github.com/Gathin23/cleanyourtv), tested on a Sony BRAVIA 4K UR3 running Android TV 10.

![Ninja TV Home on a Sony TV](docs/preview.png)

[Deutsche Anleitung](README.de.md)

## What is included

- Five dock positions, initially set to 30nama, YouTube, Joyn, Prime Video, and OwnTV. Missing apps are skipped or filled from installed apps.
- Animated Sharingan gaze for the dock and the three top controls.
- Source code only. Build the APK yourself. No debloating or package disabling is needed.
- No launcher Internet permission or network service. The launcher reads the TV's local app and input information.

## Build

Install JDK 17 and Android SDK Platform 34 with Build Tools 36.0.0. From this repository:

```sh
./gradlew assembleDebug
```

On Windows use `gradlew.bat assembleDebug`. The APK is at `app/build/outputs/apk/debug/app-debug.apk`. If your SDK is in a nonstandard location, create an untracked `local.properties` containing `sdk.dir=/path/to/Android/Sdk`.

## Install on an Android TV

1. Connect the TV and computer to the same network. On the TV, open **Settings → System → About** and press the Build entry seven times if Developer options are hidden. Enable **ADB debugging** in Developer options. Some TVs also require **Network debugging** or **Wireless debugging**.
2. Find the TV's local IP in its network settings. Replace `<TV_IP>` below with that address. If a permission prompt appears on the TV, approve your own computer.
3. Install the APK:

```sh
adb connect <TV_IP>:5555
adb -s <TV_IP>:5555 install -r app/build/outputs/apk/debug/app-debug.apk
```

4. Press **Home** on the TV remote and choose **Ninja TV Home** as the default launcher. If your TV does not show the chooser, use the non-destructive Android command below and then press Home:

```sh
adb -s <TV_IP>:5555 shell cmd package set-home-activity --user 0 dev.nextechquantum.ninjatvhome/com.gathin.tvhome.MainActivity
```

5. Move through all five dock apps and Inputs, Wi-Fi, and Settings to check the gaze. You can change the dock packages and layout in `app/src/main/res/values/config.xml`, then rebuild and reinstall. The defaults reflect one TV; they are not required packages.

After setup, turn debugging off in the TV's Developer options and revoke ADB authorizations if you no longer need them. Leave the TV's stock launcher and core packages enabled; this project does not require removing anything.

## Credits and license

Launcher base: [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv), MIT license. See [LICENSE](LICENSE) and [FONT-LICENSE-OFL.txt](FONT-LICENSE-OFL.txt). The ninja artwork and eye overlay are part of this personal visual customization. This is an unofficial fan project, unaffiliated with Sony or the represented streaming services.
