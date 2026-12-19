# Architektur und Entscheidungen

Stand: Version 0.3.2. Dieses Dokument wächst mit jeder Version. Die Vorgaben stehen in `TECHNICAL_SPECIFICATION.md`, hier steht, was tatsächlich gebaut wurde und warum.

## Aufbau (0.3.0)
```
app/src/main/java/app/mydart/training/
  MainActivity.kt        Einstieg, setzt Theme und Wurzel-Composable
  AppSection.kt          Die fünf Bereiche der Navigation (reine Kotlin-Klasse, testbar)
  LanguageManager.kt     Sprachwahl System / Deutsch / English
  MyDartApplication.kt   Hält die Datenbank, reicht das Repository an die ViewModels
  data/                  Daten: Profile (Tabelle), ProfileDao, AppDatabase, ProfileRepository
  logic/                 Reine Regeln ohne Android: NicknameRules, PreferredDoubles,
                         DartField (Felder und Scheibe), ScoreRules (erreichbare Summen, Checkouts), X01Rules (Aufnahme auswerten)
  ui/
    MyDartApp.kt         Zeigt je nach Profilzustand Ersteinrichtung oder Scaffold mit Navigation
    ProfileViewModel.kt  Ersteinrichtung, Profil und Einstellungen, speichert jede Änderung sofort
    TestVisitViewModel.kt  Eingabe einer Aufnahme: Darts, Gesamtscore, Ersetzen, Automatisch-Buchen, Zurücknehmen
    Components.kt        Karte, Kennzeichen, Auswahl-Chip, Schalterzeile
    screens/             Ersteinrichtung, Startseite, Platzhalter, Profil, Training, Testaufnahme
    theme/               Farben, Theme, Schrift
```
Noch nicht vorhanden: Spielabläufe, Übungen und Statistik. Sie kommen ab 0.4.0 (siehe `ROADMAP.md`).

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

## Eingabe und Spielgrundlagen (0.3.0)
| Thema | Entscheidung | Begründung |
|---|---|---|
| Felder | `DartField` = Segment und Ring (S/D/T, 25, 50, Miss), das Bullseye zählt als Doppel | `REQUIREMENTS.md` (Bullseye gilt als Doppel). Keine Pixel, keine interaktive Scheibe (`UI_UX.md`). |
| Summen prüfen | Über alle 63 Würfe berechnet, nicht über Intervalle | `TECHNICAL_SPECIFICATION.md` verbietet Intervallprüfungen. Ergebnis deckt T01 bis T03 ab (z. B. 179 nie, 159 kein Checkout). |
| Checkout | `canFinish(rest, darts, Regel)`, Regeln `DoubleOut` und `SingleOut` | Matches nutzen immer Double Out, einzelne Übungen Single Out (z. B. A6, `TRAINING_GAMES.md`). |
| Bust | Überworfen, bei Double Out Rest 1 oder Rest 0 ohne Doppel. Rest bleibt wie vor der Aufnahme, Punkte zählen 0 | `STATISTICS.md`: Bustpunkte sind kein Score. |
| Bust-Taste | Nur aktiv, wenn mit den freien Darts ein Bust möglich ist (`canBust`) | **Vorschlag.** Verhindert Unsinn wie "Bust" bei Rest 501. Bei Einzeldarts erkennt die App einen Bust auch selbst. |
| Gesamtscore | Unmögliche Summen werden mit konkretem Grund abgelehnt, die Eingabe bleibt stehen | `UI_UX.md`. Zu hohe Summen und Rest 1 laufen über die Bust-Taste, nicht automatisch. |
| Voreinstellung (0.3.2) | Gesamtscore, umschaltbar auf Einzeldarts | Am Board tippt man üblicherweise eine Zahl statt drei Feldern. Einzeldarts braucht man nur, wenn die Felder wirklich erfasst werden sollen. |
| Aufbau (0.3.2) | Einstellungen oben, darunter der Rest groß und mittig | Der Rest ist die Zahl, auf die man während des Spiels schaut. Im Gesamtscore-Modus passt der Bildschirm damit ohne Scrollen auf ein Telefon, bei Einzeldarts bleibt wegen der größeren Tastatur ein Stück Wischen. |
| Buchen | Nach dem letzten Dart (oder Bust/Checkout) nach 3 Sekunden automatisch. "Jetzt buchen" überspringt die Wartezeit | `UI_UX.md` schlägt drei Sekunden vor. Der Wert ist ein Konstruktorparameter, damit Tests ihn verkürzen. |
| Korrigieren | Dart antippen, nächste Taste ersetzt ihn, die Wartezeit läuft neu. Endet die Aufnahme dadurch früher, entfallen spätere Darts | Spätere Darts würden sonst nach einem Bust oder Checkout stehen bleiben. |
| Zurücknehmen | Eine Taste: zuerst die laufende Aufnahme verwerfen, danach jeweils die letzte gebuchte | Der Rest wird aus den gebuchten Aufnahmen berechnet, daher stellt Zurücknehmen den Ausgangsstand zwangsläufig wieder her (T14). |
| Speicherung | **Keine** Datenbank in 0.3.0, alles im Arbeitsspeicher des ViewModels | Das Datenmodell für Aufnahmen entsteht mit den ersten echten Übungen (0.4.0). So gibt es noch keine Migration. Wiederaufnahme nach Neustart (T16) folgt mit der Speicherung. |
| Tastenlayout | Spalte mit Double, Triple, 25, 50, Miss liegt auf der Seite des Profil-Werts "Tastenlayout" | Daumen erreicht die Sondertasten. Zahlenreihenfolge bleibt gleich, damit Muskelgedächtnis erhalten bleibt. |
| Einstieg | Karte "Testaufnahme" im Bereich Training | Es gibt noch kein Spiel. Der Bildschirm ist als Test gekennzeichnet und verschwindet, sobald A2 spielbar ist. |

Tests: `DartFieldTest`, `ScoreRulesTest`, `X01RulesTest` (reine Logik, T01 bis T04) und `TestVisitViewModelTest` (T14, Buchen, Ersetzen, Zurücknehmen, Gesamtscore) mit künstlicher Zeit.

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
| Code-Optimierung (R8) | **Aus** für den Release-Build | Siehe unten. |

### Release-Build ohne Code-Optimierung (seit 0.3.1)
Der Release-Build hatte die Optimierung mit `packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")` eingeschaltet. R8 verschiebt und benennt dabei Klassen innerhalb dieser Pakete um. In Version 0.3.0 hat es eine Kotlin-Klasse aus ihrem Paket herausgezogen, während deren Elternklasse dort blieb. Die Folge war ein `IllegalAccessError` in `androidx.startup.InitializationProvider`, also ein Absturz direkt beim Start, **nur im Release und bevor eigener Code lief**.

Entscheidung: Optimierung aus. Begründung:
- Die App ist privat und rund 2,5 MB groß. Verkleinern bringt hier nichts.
- Verschleiern schützt nichts, was nicht ohnehin im Repository steht.
- Ein eingeschalteter R8 erzeugt Fehler, die weder in Unit-Tests noch im Debug-Build auftreten. Debug und Release verhalten sich jetzt gleich, und was im Emulator geprüft wurde, ist das, was installiert wird.

Falls die APK später doch zu groß wird, gehört zu einer Wiedereinschaltung zwingend ein Start der Release-APK auf einem Gerät.

## Bewusst weggelassen
- Beispieldaten: Die Startseite zeigt nur Leerzustände, keine erfundenen Statistiken.
- UI-Tests für einzelne Komponenten: Nach `CLAUDE.md` nur Logik-Tests. Der Smoke-Test (App startet) folgt, wenn es Sinn macht.
