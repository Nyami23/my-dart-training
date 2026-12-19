# Architektur und Entscheidungen

Stand: Version 0.2.0. Dieses Dokument wächst mit jeder Version. Die Vorgaben stehen in `TECHNICAL_SPECIFICATION.md`, hier steht, was tatsächlich gebaut wurde und warum.

## Aufbau (0.2.0)
```
app/src/main/java/app/mydart/training/
  MainActivity.kt        Einstieg, setzt Theme und Wurzel-Composable
  AppSection.kt          Die fünf Bereiche der Navigation (reine Kotlin-Klasse, testbar)
  LanguageManager.kt     Sprachwahl System / Deutsch / English
  MyDartApplication.kt   Hält die Datenbank, reicht das Repository an die ViewModels
  data/                  Daten: Profile (Tabelle), ProfileDao, AppDatabase, ProfileRepository
  logic/                 Reine Regeln ohne Android: NicknameRules, PreferredDoubles
  ui/
    MyDartApp.kt         Zeigt je nach Profilzustand Ersteinrichtung oder Scaffold mit Navigation
    ProfileViewModel.kt  Ersteinrichtung, Profil und Einstellungen, speichert jede Änderung sofort
    Components.kt        Karte, Kennzeichen, Auswahl-Chip, Schalterzeile
    screens/             Ersteinrichtung, Startseite, Platzhalter, Profil
    theme/               Farben, Theme, Schrift
```
Noch nicht vorhanden: Spiellogik (Eingabe, Regeln, Statistik). Sie kommt ab 0.3.0 (siehe `ROADMAP.md`).

## Profil und Datenbank (0.2.0)
| Thema | Entscheidung | Begründung |
|---|---|---|
| Speicher | Nur Room, kein DataStore | Die Spezifikation empfiehlt beides. Profil und Einstellungen in einer Datenbankdatei geben der späteren Sicherung (0.10.0) einen konsistenten Stand. **Abweichung von der Empfehlung.** |
| Tabelle | Eine Zeile `profile` mit fester ID 1 | Pro Installation gibt es genau ein Hauptprofil. Keine Zeile bedeutet: Ersteinrichtung steht aus. |
| Modell | Die Tabellenklasse `Profile` ist zugleich das Modell der Oberfläche | Eine Schicht weniger bei einer flachen Tabelle. Bei komplexeren Daten ab 0.3.0 wird getrennt, falls nötig. |
| Schema | Exportiert nach `app/schemas/`, Datenbankversion 1 | Ab der ersten Änderung lassen sich Migrationen gegen alte Fassungen prüfen. Kein destruktiver Neuaufbau (`TECHNICAL_SPECIFICATION.md`). |
| Sprache | Bleibt bei Android (`LocaleManager`), nicht in der Datenbank | Das System merkt sie sich selbst. Bei der Sicherung (0.10.0) wird sie extra mitgenommen. |
| Startniveau | Drei Stufen: Einsteiger, Fortgeschritten, Erfahren | **Vorschlag.** Die Spezifikation verlangt eine manuelle Wahl, nennt aber keine Stufen. Bewusst ohne Zahlen, keine offizielle Einstufung. |
| Spitzname | Pflicht in der Ersteinrichtung, höchstens 100 Zeichen, Emojis zählen einfach | Alles liegt lokal, das Limit schützt nur vor absurden Eingaben. |
| Ersteinrichtung | Überspringbar, dann Standardwerte und leerer Name | Niemand soll vor der ersten Benutzung zu Angaben gezwungen werden. |
| Wurfhand und Tastenlayout | Zwei getrennte Werte | `UI_UX.md` führt beides getrennt auf. Bei der Einrichtung folgt das Layout der Wurfhand. |
| Einstellungen ohne Wirkung | Finishhilfe, Konzentrationsmodus, Countdown-Ton, Tastenlayout und bevorzugte Doppel werden schon gespeichert und als "wirkt mit späteren Funktionen" gekennzeichnet | So geht später kein Wert verloren und es gibt keine unerklärten Schalter. |
| Nicht in 0.2.0 | Trainingsvorgaben, Sicherung, Wiederherstellung, Exporte, Änderungsübersicht | Sie hängen an Übungen (ab 0.4.0) bzw. an 0.10.0. |
| Zugriff | `MyDartApplication` hält die Datenbank, ViewModel-Fabrik holt das Repository | Zwei Zeilen von Hand genügen, keine Injektions-Bibliothek. |

Tests: Logik (`NicknameRules`, `PreferredDoubles`) und `ProfileViewModel` mit einem Speicher im Arbeitsspeicher. Testnamen sind englische Sätze, die das erwartete Verhalten beschreiben.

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
