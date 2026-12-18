# Architektur und Entscheidungen

Stand: Version 0.1.0. Dieses Dokument wächst mit jeder Version. Die Vorgaben stehen in `TECHNICAL_SPECIFICATION.md`, hier steht, was tatsächlich gebaut wurde und warum.

## Aufbau (0.1.0)
```
app/src/main/java/app/mydart/training/
  MainActivity.kt        Einstieg, setzt Theme und Wurzel-Composable
  AppSection.kt          Die fünf Bereiche der Navigation (reine Kotlin-Klasse, testbar)
  LanguageManager.kt     Sprachwahl System / Deutsch / English
  ui/
    MyDartApp.kt         Scaffold mit unterer Navigation
    Components.kt        Karte und "noch nicht umgesetzt"-Kennzeichen
    screens/             Startseite, Platzhalter, Profil
    theme/               Farben, Theme, Schrift
```
Noch nicht vorhanden: Datenbank, ViewModels, Domänenlogik. Sie kommen ab 0.2.0 bzw. 0.3.0 (siehe `ROADMAP.md`).

## Entscheidungen

| Thema | Entscheidung | Begründung |
|---|---|---|
| Stack | Kotlin, Jetpack Compose, Material 3 | Wie in `TECHNICAL_SPECIFICATION.md` empfohlen, keine Abweichung. |
| Paketkennung | `app.mydart.training` | Muss ab der ersten installierten Fassung stabil bleiben (Updates, Signatur). |
| Mindestversion | Android 14 (API 34) | Vorgabe in `REQUIREMENTS.md`. Target und Compile SDK 37 aus der Android-Studio-Vorlage. |
| Design | Nur dunkel, feste Farben aus `UI_UX.md`, keine dynamischen Systemfarben | `UI_UX.md` verlangt ausschließlich dunkles Erscheinungsbild. Die Roadmap-Formulierung "Dark Mode" ist damit erfüllt, ein Umschalter entfällt. |
| Navigation | Eigener Zustand (`rememberSaveable`) statt Navigation-Bibliothek | Fünf gleichrangige Bereiche ohne Unterseiten. Die Bibliothek kommt, sobald Unterseiten und Spielabläufe (Vollbild) entstehen. |
| Sprache | Android-App-Sprachen (`LocaleManager`), Texte in `values/` (Englisch, Standard) und `values-de/` | Funktioniert ohne Zusatzbibliothek, ohne eigenen Speicher, ändert keine Nutzerdaten. Das System merkt sich die Wahl und startet die Activity neu. |
| Symbole | Vorläufige Symbole aus `material-icons-core` | Ersatz durch eigene Symbole zusammen mit dem Logo. Die Bedeutung steht zusätzlich immer als Text da. |
| App-Icon | Vorläufig: Zielscheibenmitte | Das Logo mit drei Darts und Bullseye folgt später. |
| Berechtigungen | Keine, auch kein Internet | Vollständig lokaler Betrieb laut `REQUIREMENTS.md`. |
| Backup | `allowBackup=false`, Cloud-Kopie ausgeschlossen | Spezifikation: keine automatischen System-Cloudkopien. Eigene Sicherungsdatei kommt in 0.10.0. |
| Ausrichtung | Hochformat gesperrt | Android kann das auf großen Bildschirmen ignorieren. Die Oberfläche begrenzt deshalb die Inhaltsbreite und bleibt bei Größenänderung bedienbar. |

## CI und Release
Workflows liegen in `.github/workflows/`. Einrichtung des Schlüssels: `docs/release-anleitung.md`.

| Thema | Entscheidung | Begründung |
|---|---|---|
| `ci.yml` | Bei jedem Push und PR: `testDebugUnitTest assembleDebug lintDebug` | Entspricht den lokalen Prüfbefehlen. Grüner Build ist Voraussetzung für einen fertigen PR. |
| `release.yml` | Nur bei Tag `vX.Y.Z`: Tests, signierte Release-APK, GitHub Release | Ein Release entsteht nur durch bewusstes Setzen eines Tags (keine Veröffentlichung ohne Freigabe). |
| Tag-Prüfung | Release bricht ab, wenn Tag und `versionName` nicht übereinstimmen | Verhindert eine APK, die sich anders nennt als ihr Release. |
| Signierung | `signingConfigs` in `app/build.gradle.kts`, Werte nur aus Umgebungsvariablen | Ohne Variablen (lokal, normale CI) entsteht eine unsignierte APK ohne Fehler. Keystore und Passwörter sind nie im Repo. |
| Secrets | `RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` | GitHub Secrets sind die einzige Stelle für Schlüsselmaterial. |
| Java 25 in CI | `gradle/gradle-daemon-jvm.properties` verlangt Java 25 | Gleiche Version wie lokal, sonst würde Gradle in CI selbst eines nachladen. |

## Bewusst weggelassen
- Beispieldaten: Die Startseite zeigt nur Leerzustände, keine erfundenen Statistiken.
- UI-Tests für einzelne Komponenten: Nach `CLAUDE.md` nur Logik-Tests. Der Smoke-Test (App startet) folgt, wenn es Sinn macht.
