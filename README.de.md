# Living TV Home

Living TV Home ist ein Android-TV-Launcher auf Basis von [CleanYourTV](https://github.com/Gathin23/cleanyourtv), **Launcher-Version 3.7**. CleanYourTV und seine Mitwirkenden liefern den Launcher, die App-Navigation, Einstellungen und die Gerätekompatibilität. Dieses unabhängige Projekt ergänzt mitgelieferte Hintergrunddesigns und optionale Bewegungseffekte. Die Arbeit von CleanYourTV wird ausdrücklich als Grundlage genannt.

Das Bild zeigt das erste mitgelieferte Design, **Itachi Sharingan**: einen Ninja im Regen mit animierten Augen. Die bildschirmfüllende Galerie enthält außerdem **Itachi Mangekyou**, **Inosuke Hashibira**, **Assassin’s Creed Storm** und **Naruto · Kurama Chakra**. Nutzer wählen aus den Designs der App; Bilder aus der eigenen Galerie werden nicht importiert.

![Ninja-Beispiel auf einem Sony Android TV](docs/preview.png)

![Designgalerie auf Android TV](docs/design-gallery.png)

[English guide](README.md)

## Bedienung am Fernseher

Öffne **Living TV Home → Launcher settings → Background design**. Wähle mit Links und Rechts zwischen den beiden Itachi-Designs, Inosuke, Storm, Naruto und **Kein Design** und drücke OK. Jedes Design hat eigene Bewegungen: Itachis Augen folgen der Auswahl; Inosukes getrennte Kopfebene dreht sich und blauer Nebel folgt dem Fokus; bei Storm neigt sich der Regen zur ausgewählten App; Narutos Chakra-Schweife schwingen in ihre Richtung, während sich ein Rasengan in seiner Hand formt. Beim Öffnen einer App erscheint der jeweilige Übergang. Bewegung und Ton lassen sich in den Launcher-Einstellungen ausschalten.

Beim Öffnen einer App mit einem der Ninja-Designs erscheinen kurz Krähen und ein Krähenruf ertönt. Bewegung und Ton lassen sich in den Launcher-Einstellungen direkt unter der Designkarte getrennt ausschalten. Der Ton stammt aus einer gemeinfreien [Aufnahme einer Amerikanerkrähe von G McGrane](https://commons.wikimedia.org/wiki/File:American_Crow.ogg); eine Stimme aus dem Anime ist nicht enthalten.

Für einen privaten Build kann optional eine Datei `ninja_activation_local.m4a` unter `app/src/main/res/raw/` liegen. Sie ersetzt den Krähenruf, wird von Git ignoriert und gehört nicht zum öffentlichen Quellcode.

Narutos Szene besteht aus getrennten Bildern für Dorf und Figur; Schweife und Rasengan werden in Java animiert. Nach OK fliegt der Rasengan zur ausgewählten App. Für den Ton kann ein privater Build `naruto_rasengan_local.mp3` unter `app/src/main/res/raw/` enthalten. Diese Datei wird von Git ignoriert und gehört nicht zum öffentlichen Quellcode.

Für ein neues Design im Quellcode: Bild unter `app/src/main/res/drawable-nodpi/` ablegen, Titel in `strings.xml` ergänzen und das Design in `DesignCatalog.java` registrieren. `ninjaEyes` bleibt `false`, solange die Augen nicht dieselben Koordinaten haben. Für ein anderes Gesicht braucht es einen eigenen Bewegungseffekt.

Living TV Home erscheint in der App-Liste des Fernsehers und lässt sich auch öffnen, wenn ein anderer Launcher voreingestellt ist. Um es als Startbildschirm festzulegen, drücke Home auf der Fernbedienung und wähle Living TV Home im Android-Dialog.

Das Dock hat anfangs fünf Plätze: 30nama, YouTube, Joyn, Prime Video und OwnTV. Fehlende Apps werden durch installierte Apps ersetzt. Die Liste kann vor dem Bauen in `app/src/main/res/values/config.xml` angepasst werden. Weitere Einstellungen sind direkt am Fernseher erreichbar.

## Bauen und installieren

Benötigt werden JDK 17, Android SDK Platform 34 und Build Tools 34.0.0. Baue die APK aus dem Quellcode:

```sh
./gradlew assembleDebug
```

Unter Windows: `gradlew.bat assembleDebug`. Die APK liegt unter `app/build/outputs/apk/debug/app-debug.apk`. Bei Bedarf kann `sdk.dir=/path/to/Android/Sdk` in einer nicht eingecheckten `local.properties` stehen.

Computer und Android TV müssen im selben Netzwerk sein. Aktiviere ADB-Debugging am Fernseher und bestätige den eigenen Computer. Ersetze `<TV_IP>` durch die lokale Adresse des Fernsehers:

```sh
adb connect <TV_IP>:5555
adb -s <TV_IP>:5555 install -r app/build/outputs/apk/debug/app-debug.apk
```

Wenn Android keine Auswahl für den Startbildschirm zeigt:

```sh
adb -s <TV_IP>:5555 shell cmd package set-home-activity --user 0 dev.nextechquantum.ninjatvhome/com.gathin.tvhome.MainActivity
```

Die Paket-ID `dev.nextechquantum.ninjatvhome` bleibt wegen der Update-Kompatibilität bestehen. Wer zuvor eine eigene `launcherApplicationId` verwendet hat, muss denselben Wert erneut verwenden. Den ursprünglichen TV-Launcher und wichtige Systempakete nicht entfernen. Debugging nach Abschluss ausschalten, sofern es nicht bewusst aktiviert bleiben soll.

## Herkunft und Lizenz

**Launcher-Grundlage:** [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) und seine Mitwirkenden, unter der [MIT-Lizenz](LICENSE). Die mitgelieferten Designs und Augenbewegung sind unsere Ergänzungen. Dieses Projekt ist nicht mit CleanYourTV, Sony oder den gezeigten Streamingdiensten verbunden.

**Storm-Bilder und Wettereffekt mit mehreren Ebenen:** adaptiert von [xxxpanixxx84-pixel/Android-TV-Launcher](https://github.com/xxxpanixxx84-pixel/Android-TV-Launcher), Commit `a140750`, mit Namensnennung des Urhebers. Dieses Projekt ergänzt zur Auswahl geneigten Regen und den Blitz beim Öffnen einer App. Optionale Tondateien des privaten Fernsehers sind nicht Teil dieses öffentlichen Repositories.
