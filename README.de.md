# Ninja TV Home

Ein Android-TV-Launcher mit fünf App-Plätzen und einem Ninja-Hintergrund im Regen. Die roten Sharingan-Augen folgen der ausgewählten App sowie den Schaltflächen Eingänge, WLAN und Einstellungen. Die Haare liegen beim rechten Auge wieder im Vordergrund. Dieser persönliche Fork basiert auf [CleanYourTV](https://github.com/Gathin23/cleanyourtv) und wurde auf einem Sony BRAVIA 4K UR3 mit Android TV 10 getestet.

![Ninja TV Home auf einem Sony-Fernseher](docs/preview.png)

[English guide](README.md)

## Funktionen

- Fünf Plätze im Dock: zunächst 30nama, YouTube, Joyn, Prime Video und OwnTV. Fehlende Apps werden übersprungen oder durch installierte Apps ersetzt.
- Animierter Sharingan-Blick für die Apps im Dock und die drei oberen Schaltflächen.
- Nur Quellcode: Die APK wird selbst erstellt. Eine Deinstallation oder Deaktivierung von TV-Apps ist nicht nötig.
- Keine Internet-Berechtigung und kein Netzwerkdienst im Launcher.

## Erstellen

JDK 17, Android SDK Platform 34 und Build Tools 36.0.0 installieren. Im Projektordner ausführen:

```sh
./gradlew assembleDebug
```

Unter Windows: `gradlew.bat assembleDebug`. Die APK liegt anschließend unter `app/build/outputs/apk/debug/app-debug.apk`. Falls das SDK an einem anderen Ort liegt, eine nicht versionierte Datei `local.properties` mit `sdk.dir=/Pfad/zum/Android/Sdk` anlegen.

## Auf einem Android-TV installieren

1. Fernseher und Computer mit demselben Netzwerk verbinden. Am Fernseher **Einstellungen → System → Info** öffnen und bei Bedarf siebenmal auf den Build-Eintrag drücken. In den Entwickleroptionen **ADB-Debugging** einschalten. Manche Geräte benötigen zusätzlich **Netzwerk-Debugging** oder **Wireless Debugging**.
2. Die lokale IP-Adresse des Fernsehers in dessen Netzwerkeinstellungen nachsehen und unten für `<TV_IP>` einsetzen. Die Abfrage zur Computerautorisierung am Fernseher bestätigen.
3. APK installieren:

```sh
adb connect <TV_IP>:5555
adb -s <TV_IP>:5555 install -r app/build/outputs/apk/debug/app-debug.apk
```

4. Auf der Fernbedienung **Home** drücken und **Ninja TV Home** als Standard auswählen. Falls die Auswahl nicht erscheint, den folgenden Android-Befehl verwenden und danach Home drücken:

```sh
adb -s <TV_IP>:5555 shell cmd package set-home-activity --user 0 dev.nextechquantum.ninjatvhome/com.gathin.tvhome.MainActivity
```

5. Alle fünf Apps sowie Eingänge, WLAN und Einstellungen durchgehen und die Augenbewegung prüfen. Die App-Pakete und das Layout lassen sich in `app/src/main/res/values/config.xml` ändern; danach erneut erstellen und installieren. Die Vorgaben stammen von einem einzelnen Fernseher.

Nach der Einrichtung Debugging in den Entwickleroptionen ausschalten und bei Bedarf die ADB-Autorisierungen widerrufen. Der ursprüngliche Launcher und wichtige Systempakete bleiben aktiviert.

## Herkunft und Lizenz

Launcher-Basis: [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv), MIT-Lizenz. Siehe [LICENSE](LICENSE) und [FONT-LICENSE-OFL.txt](FONT-LICENSE-OFL.txt). Das Ninja-Motiv und die Augenanimation gehören zu dieser persönlichen Gestaltung. Dieses inoffizielle Fanprojekt steht in keiner Verbindung zu Sony oder den dargestellten Streamingdiensten.
