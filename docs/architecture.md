# Architektur und Entscheidungen

Stand: Version 0.5.3 (Kategorie F, Finishvarianten ohne Routensuche). Dieses Dokument wächst mit jeder Version. Die Vorgaben stehen in `TECHNICAL_SPECIFICATION.md`, hier steht, was tatsächlich gebaut wurde und warum.

### Versionsnummern in Phase "0.4.0"
Die Roadmap-Phase "0.4.0" (Trainingseinheiten, Kategorien A bis E) ist in Schritte aufgeteilt, jeder mit eigener, steigender Version: Schritt 1 (`0.4.0`) deckte A2 bis A4 ab, Schritt 2 (`0.4.1`) den Rest von Kategorie A. Schritt 3 (`0.4.2`, dieser Schritt) deckt nur Kategorie B ab (B1, B3, B5, B6, B7, B9, B10), statt wie ursprünglich vorgesehen mehrere Kategorien auf einmal — der vorherige Schritt war bereits groß, deshalb enger geschnitten. B8 wartet auf C6 (gleiche Datenmangel-Regel, siehe unten). Kategorien C, D und E folgen in weiteren, noch nicht nummerierten Schritten. Die Phase gilt erst als abgeschlossen, wenn alle 36 Varianten stehen.

## Aufbau (0.4.0)
```
app/src/main/java/app/mydart/training/
  MainActivity.kt        Einstieg, setzt Theme und Wurzel-Composable
  AppSection.kt          Die fünf Bereiche der Navigation (reine Kotlin-Klasse, testbar)
  LanguageManager.kt     Sprachwahl System / Deutsch / English
  MyDartApplication.kt   Hält die Datenbank, reicht die Repositories an die ViewModels
  data/                  Tabellen und Zugriff: Profile, TrainingSession, TrainingVisit, VisitDart,
                         GameFavorite, die beiden Daos, AppDatabase (mit Migration), die Repositories
                         und VisitMapping (Regeln <-> Zeilen)
  logic/                 Reine Regeln ohne Android: NicknameRules, PreferredDoubles,
                         DartField (Felder und Scheibe), ScoreRules (erreichbare Summen, Checkouts), X01Rules (Aufnahme auswerten)
  logic/game/            Regelmodule: TrainingGame (Schnittstelle), GameRunner (Ablauf und Rücknahme),
                         GameSettings (Regelkopie), GameCatalog (36 IDs der Kategorien A–E),
                         TargetPracticeGame (A2, A3, A4)
  ui/
    MyDartApp.kt         Zeigt je nach Profilzustand Ersteinrichtung oder Scaffold mit Navigation
    ProfileViewModel.kt  Ersteinrichtung, Profil und Einstellungen, speichert jede Änderung sofort
    TrainingCatalogViewModel.kt  Übungsliste, Favoriten, Rekorde, unterbrochene Einheit
    TrainingSessionViewModel.kt  Ablauf einer Einheit: Info, Spielen, Pause, Ergebnis, Fortsetzen
    TestVisitViewModel.kt  Eingabe einer Aufnahme: Darts, Gesamtscore, Ersetzen, Automatisch-Buchen, Zurücknehmen
    Components.kt        Karte, Kennzeichen, Auswahl-Chip, Schalterzeile
    screens/             Ersteinrichtung, Startseite, Platzhalter, Profil, Training, Trainingseinheit, Testaufnahme
    theme/               Farben, Theme, Schrift
```
Noch nicht vorhanden: die Übungen außer A2 bis A4, die Kategorien F bis I, Matches und Statistik
(siehe `ROADMAP.md`).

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

## Trainingseinheiten (0.4.0, Schritt 1)
| Thema | Entscheidung | Begründung |
|---|---|---|
| Regelmodul | `TrainingGame<S>` mit unveränderlichem Zustand `S`: Startzustand, Ziele der nächsten Aufnahme, Dartzahl der nächsten Aufnahme, Auswertung, Endbedingung, Ergebnis | Alle 36 Übungen teilen sich einen Bildschirm und einen Ablauf. Unveränderlich, weil die Rücknahme dann nur den vorherigen Zustand zurückholt statt Zähler rückwärts zu rechnen (T14). |
| Ablauf | `GameRunner<S>` kapselt den Zustandstyp und merkt sich die Zustände vor jeder Aufnahme | Das ViewModel arbeitet mit `GameRunner<*>` und kommt trotzdem an alles heran, was der Bildschirm braucht. |
| Zufall und Uhr | Kommen als `Random` und `GameClock` von außen | Tests geben feste Werte vor. Der Startwert des Zufalls gehört zur Regelkopie, damit eine unterbrochene Einheit dieselbe Zielfolge bekommt (A10, D5). |
| Eingabearten | Vier: Kategorie je Dart, Gesamtscore, Trefferanzahl, Feld je Dart | So steht in `TRAINING_GAMES.md` je Übung, was erfasst wird. Aus einem reinen Gesamtscore entstehen keine Einzeldarts und damit keine Feldstatistik (T17). |
| Katalog | Die 36 IDs der Kategorien A bis E liegen im Code, nicht in der Datenbank | Die IDs sind verbindlich und ändern sich nicht durch Nutzereingaben. Übungsnamen bleiben unübersetzt ("Bob's 27"), weil es feststehende Bezeichnungen sind. |
| Regelkopie | Feste Felder (`GameSettings`) plus ein kleines `extras`-Feld im Format `a=1;b=2` statt JSON | Room liest feste Felder ohne zusätzliche Bibliothek. Die Werte bleiben lesbar, auch wenn der Katalog im Code sich später ändert. |
| Datenmodell | Drei Tabellen: `training_session` (Einheit mit Regelkopie und Ergebnis), `training_visit` (Aufnahme), `visit_dart` (Dart, optional) | `STATISTICS.md` braucht je Dart Ziel und Treffer, damit B8, C6 und D6 später zählen können, wie oft ein Feld angespielt und getroffen wurde. Bei Gesamtscore-Eingabe entstehen bewusst keine Dartzeilen. |
| Reale und gewertete Darts | Getrennte Spalten je Aufnahme | Bei einem Bust mit Dartbudget verfallen Restplätze, geworfen wurde trotzdem (`TRAINING_GAMES.md`, Abschnitt F). |
| Migration | `MIGRATION_1_2` legt die vier neuen Tabellen an, das Profil bleibt unberührt | Daten müssen Updates überleben (`TECHNICAL_SPECIFICATION.md`). Kein destruktiver Neuaufbau. |
| Fortsetzen (T16) | Die gespeicherten Aufnahmen werden erneut ausgewertet, statt einen Zwischenstand zu speichern | So gibt es nur eine Wahrheit. Ein Fortsetzen kann nicht von den gespeicherten Aufnahmen abweichen, und es entstehen keine Doppeleinträge. |
| Abschnitte | Info und Einstellungen auf einem Bildschirm, dann Spielen, Pause, Ergebnis | Die Erklärung einer Übung ist kurz. Ein eigener Schritt nur für zwei Einstellungen wäre ein Klick ohne Gewinn. |
| Abbrechen | Zurückgehen fragt nach. Die Einheit bleibt als "abgebrochen" gespeichert und zählt nicht als Rekord | `UI_UX.md` verlangt die Sicherheitsabfrage. Geworfene Darts gehen nicht verloren, erfinden aber auch keinen Rekord. |
| Bildschirm | Bleibt während des Spielens an | Zwischen zwei Aufnahmen vergeht am Board mehr Zeit als die übliche Abschaltzeit. |
| Buchen | Wie bei der Testaufnahme: nach dem letzten Dart drei Sekunden Korrekturzeit, "Jetzt buchen" überspringt sie | Dieselbe Bedienung wie in 0.3.x, damit nichts neu gelernt werden muss. |
| Favoriten | Eigene Tabelle `game_favorite`, nur die ID | Alles Weitere steht im Katalog im Code. |
| Rekorde | Aus den abgeschlossenen Einheiten berechnet, keine eigene Tabelle | Es gibt dann keinen zweiten Stand, der veralten kann. Abgebrochene Einheiten zählen nicht. |
| Erklärungen zu Übungen | Als Texte in der Oberfläche, nicht im Katalog | So bleibt `logic/game` frei von Android-Ressourcen und ohne Gerät testbar. |

Tests: `TargetPracticeGameTest` (A2-Regeln inkl. letzter Ein-Dart-Aufnahme), `GameRunnerTest` (T14, T16),
`GameCatalogTest` (36 IDs einmalig, Vorarbeit für T24), `GameSettingsTest`, `VisitMappingTest`
(Rundreise durch die Zeilen) sowie `TrainingSessionViewModelTest` und `TrainingCatalogViewModelTest`
mit einem Speicher im Arbeitsspeicher und gestellter Uhr.

Offen: Ein automatischer Migrationstest fehlt. Rooms `MigrationTestHelper` läuft nur auf einem Gerät
oder mit Robolectric; beides ist in der CI heute nicht eingerichtet. Die Migration 1→2 wurde für
diese Version von Hand im Emulator geprüft (siehe `protokoll/0.4.0-schritt-1.md`).

## Restliche Scoring-Übungen (0.4.1, Schritt 2)
| Thema | Entscheidung | Begründung |
|---|---|---|
| Übungen | A5 Highscore, A6 3001 Scoring, A10 Scoring Switch, A11 First Nine, A12 Konstanz | Rest von Kategorie A laut `ROADMAP.md`. |
| Richtung des Rekords | `TrainingGame.lowerIsBetter: Boolean` (A6 = true, da weniger Darts besser ist) | Bisher war jeder Rekord "je höher, desto besser". A6 zählt die Darts bis 3001, dort ist weniger besser. Zieht sich durch `GameCatalog`, `TrainingRepository.bestResult`, `TrainingCatalogViewModel` und die SQL-Abfragen (`TrainingDao`: getrennte `bestResultMax`/`bestResultMin` statt eines einzigen `MAX`). |
| Rekorde je Richtung | `TrainingDao.observeFinishedSessions()` liefert alle beendeten Einheiten, die Richtung entscheidet erst in `TrainingCatalogViewModel.bestPerGame`, welche davon der Rekord ist | Eine SQL-`MAX`-Abfrage kann die Richtung nicht pro Übung unterscheiden. Die Auswahl des besten Ergebnisses passiert deshalb in Kotlin, mit der Übung als Nachschlagewert aus dem Katalog. |
| Eingabearten (neu) | `TotalScore` (A5, A6, A11, A12) und `FieldPerDart` (A10) zusätzlich zu `CategoryPerDart` | `TRAINING_GAMES.md` verlangt bei A5/A6/A11/A12 eine Gesamtsumme je Aufnahme (wie am Board üblich), bei A10 das tatsächlich getroffene Feld je Dart (für die Auswertung, ob das Zielfeld getroffen wurde). |
| Bust-Eingabe | `VisitInput.Bust(darts: Int)` als eigener Eingabetyp, keine Sonderzahl | Ein Bust ist kein Score von 0, sondern ein eigenes Ereignis (siehe auch 0.3.0-Eintrag zu Bust). Eine eigene Taste verhindert Verwechslung mit einer echten Null-Aufnahme. |
| Checkout-Dartzahl | `totalFinishesWithCheckout(state, total)` meldet der Oberfläche, dass vor dem Buchen nachgefragt werden muss, wie viele Darts (1 bis 3) zum Finish gebraucht wurden | Bei Gesamtscore-Eingabe weiß die App nicht, mit welchem Dart genau ausgecheckt wurde. Das wird aber für die Statistik gebraucht (z. B. Checkout-Quote, `STATISTICS.md`). |
| Zufällige Zielfolge (A10) | Ziel je Aufnahme wird deterministisch aus `(Seed, Aufnahme-Nummer)` berechnet, kein veränderlicher Zufallszustand | Dieselbe Regelkopie liefert bei Rücknahme oder Fortsetzen nach Unterbrechung immer dieselbe Zielfolge, ohne dass der Zufallszustand extra gespeichert werden muss. Der Seed selbst liegt in `GameSettings.extras` (`GameExtras.SEED_KEY`), gesetzt aus der Uhrzeit beim Start der Einheit. |
| Oberfläche je Eingabeart | `TotalScoreKeys` (Zifferntastatur mit Bust-Taste) und `FieldKeys` (Ring-Tastatur Triple/Single/Double/Miss) zusätzlich zur bestehenden `CategoryKeys` | Folgt demselben Bedienmuster wie die Testaufnahme (0.3.2): am Board tippt man eine Zahl, bei A10 geht es um das getroffene Feld, nicht um eine Summe. |
| Umfang der UI | UI wurde im selben Schritt gebaut, nicht erst in einem späteren Teilschritt | Bewusste Entscheidung, damit Regeln und Bedienung zusammen geprüft werden können, bevor der Schritt als fertig gilt. |

Beim manuellen Test im Emulator wurden zwei Fehler gefunden und behoben:
- Die "Zielzahl 1 bis 20"-Auswahl auf dem Info-Bildschirm erschien fälschlich auch bei Übungen ohne Scheibenzahl als Ziel. Jetzt an `inputKind == CategoryPerDart` gebunden (A12 hat zwar auch ein `target`, aber als Punkteziel, keine Scheibenzahl).
- Die Zifferntasten der Gesamtscore-Tastatur lagen ohne Gewichtung nebeneinander in einer Zeile und überlappten sich dadurch vollständig (nur ein Tipp-Ziel pro Zeile). Ursache: `CategoryKey` legt intern `Modifier.fillMaxWidth()` fest; ohne `Box(Modifier.weight(1f))`-Hülle um jede Taste in der Zeile bricht das Layout. Jetzt überall mit dieser Hülle versehen.

Tests: `HighscoreGameTest`, `X01CountdownGameTest`, `FirstNineGameTest`, `ConsistencyGameTest`,
`ScoringSwitchGameTest` (je eine Logikdatei pro Übung), `GameCatalogTest` (Spielbarkeit und Rekordrichtung),
`VisitMappingTest` (Bust-Rekonstruktion), `TrainingCatalogViewModelTest` (Rekord nach Richtung). Manueller
Test im Emulator: A6 (Scoring, Bust, Rücknahme, Fortsetzen nach Neustart) und A10 (Zielwechsel,
Treffererkennung, Punkteberechnung, Rücknahme) durchgespielt, siehe `protokoll/0.4.1-schritt-2.md`.

## Kategorie B: Singles und Präzision (0.4.2, Schritt 3)
| Thema | Entscheidung | Begründung |
|---|---|---|
| Übungen | B1 Around the Clock, B3 Big Singles, B5 Single Challenge, B6 Switch Training, B7 Grouping, B9 Number Master, B10 Perfect Round | Kategorie B laut `TRAINING_GAMES.md`, ohne B8. |
| B8 verschoben | `GameEntry("B8", ...)` bleibt ohne `factory`, also nicht spielbar | B8 teilt sich laut Spezifikation die Datenmangel-Regel mit C6 ("gleiche Stichprobenregel wie C6"). C6 existiert noch nicht; eine Regel jetzt zu erfinden und später an C6 anzugleichen wäre doppelte Arbeit. Nutzerentscheidung, nicht Vorschlag. |
| B1/B9: Ziel bei Bull | "25 oder 50" aus der Spezifikation als ein einziges Ziel gelesen: jeder Bull-Treffer (außen oder innen) zählt | Die Spezifikation trennt an dieser Stelle nicht zwischen Bull-Ringen. Vorschlag. |
| B5: Anzeige-Metrik | Die drei in der Spezifikation genannten Varianten (meiste Treffer, Trefferquote, Rekordjagd) sind nur unterschiedliche Anzeigen derselben Zahl (Treffer von 99 Darts), keine eigene Spielmechanik | Vermeidet drei fast gleiche Regelmodule für eine Übung. Vorschlag. |
| B6: Zielauswahl | Zielpool ist immer 1 bis 20, keine wählbare Teilmenge | Die Spezifikation nennt "eigene Auswahl" als Möglichkeit, aber keine Pflicht. Eine wählbare Teilmenge bräuchte eine eigene Oberfläche vor dem Start; das hebt sich dieser Schritt für Bedarf auf. Damit entfällt auch der Sonderfall "nur ein verfügbares Ziel" aus der Spezifikation, der sonst eintreten könnte. Vorschlag. |
| B7: Kleines/großes Single | `DartField` unterscheidet innen und außen am Single nicht (nur `multiplier = 1`). Die Variante "exakt gleiche Fläche" prüft deshalb nur auf gleiche Zahl plus gleichen Ring, nicht die beiden Singleflächen getrennt | Eine Trennung bräuchte eine Erweiterung von `DartField` und eine Datenbankmigration, weit über den Rahmen dieses Schritts hinaus. In `GroupingGame`s KDoc als Vorschlag vermerkt, siehe `TRAINING_GAMES.md`, B7. |
| B9: Ergebnis-Metrik | Darts insgesamt, weniger ist besser (`lowerIsBetter = true`) | Die Spezifikation nennt die Zehn-Treffer-netto-Regel, aber keine Ergebniszahl. Darts insgesamt passt zum Muster von B1 und A6. Vorschlag. |
| B10: Zeitlimit | Die Regel-Schicht (`PerfectRoundGame.isFinished`) kennt kein Zeitlimit, da sie nur den Spielstand kennt, keine Uhrzeit. `TrainingSessionViewModel` zählt stattdessen `playedMillis` gegen `settings.timeLimitSeconds` in einer eigenen Corountine (`watchTimeLimit`), die die Einheit nach 15 Minuten beendet | Hält die Regel-Schicht rein und testbar; die Uhrzeit ist Sache der Oberflächen-Schicht, die Pausen ohnehin schon über `playedMillis` herausrechnet. |
| Eingabe ohne vorgegebenes Ziel (B7) | Neues Feld `pendingFieldSegment` in `TrainingSessionUiState` plus Zahlenauswahl (`NumberChips`, wiederverwendet) vor den Ringtasten | Bei A10 und B6 steht das Ziel schon fest (wanderndes Ziel), die Ringtaste allein reicht. B7 hat kein von außen vorgegebenes Ziel; ohne Zahlenauswahl hätte jeder Ringtastendruck als Fehlwurf gebucht, weil keine Zielzahl bekannt war (im Emulatortest gefunden, siehe unten). |
| Zwei-Tasten-Layout (`CategoryKeys`) | Rendert jetzt nach `categoryOptions` statt fest vier Tasten (Treffer, Links, Rechts, Daneben) zu zeigen | Die neuen binären Übungen (B1, B3, B5, B9, B10) kennen keine Nachbarfelder; "Links"/"Rechts" wäre dort sinnlos. `categoryOptions` war seit 0.4.0 in der Datenschicht vorhanden, aber von der Oberfläche nie gelesen worden. |

Beim manuellen Test im Emulator wurde ein Fehler gefunden und behoben:
- Bei B7 (Grouping) gab es keine Möglichkeit, die getroffene Zahl einzugeben: Die Ringtasten allein buchten jeden Dart als Fehlwurf, weil `pressRing` die Zielzahl aus `targets(state)` liest, B7 aber kein festes Ziel hat (`targets()` liefert eine leere Liste). Behoben durch die oben genannte Zahlenauswahl und einen Rückfall in `pressRing` auf die vorgemerkte Zahl, wenn kein Ziel vorgegeben ist.

Tests: `AroundTheClockGameTest`, `BigSinglesGameTest`, `SingleChallengeGameTest`, `SwitchTrainingGameTest`,
`GroupingGameTest`, `NumberMasterGameTest`, `PerfectRoundGameTest` (je eine Logikdatei pro Übung),
`GameCatalogTest` (B1 bis B10 spielbar bzw. B8 nicht, Rekordrichtung). Manueller Test im Emulator:
alle sieben Übungen durchgespielt (B1 Zielwechsel nach einem Treffer, B3 Zielwechsel nach jedem Ziel
unabhängig von Treffern, B5 festes Ziel über 99 Darts, B6 Ringwert statt echter Score, B9
Zwei-Tasten-Eingabe und Net-Zähler, B7 Zahlenauswahl und Feld-Erfassung, B10 Zeitlimit-Anzeige),
siehe `protokoll/0.4.2-schritt-3.md`.

## Issue #9: Bedienung und A2–A4 (0.4.3)
| Thema | Entscheidung | Begründung |
|---|---|---|
| Tasten-Kontrast | `CategoryKey` setzt für nicht hervorgehobene Tasten (Nachbar, Fehlwurf, Ziffern) jetzt explizit `contentColor = TextPrimary` | `InputSurface` entspricht keiner Theme-Rolle, darum lieferte `contentColorFor(InputSurface)` keine passende Textfarbe. Der Text wirkte kontrastarm, die Taste wie deaktiviert. Nutzerfund, Issue #9. |
| Wortlaut Bestätigen | `game_book_now` ("Book now"/"Jetzt buchen") → "Confirm now"/"Jetzt bestätigen"; `game_booking_hint` nennt jetzt die tatsächlichen 3 Sekunden (`BOOKING_DELAY_MILLIS`) | "Buchen" beschreibt für die spielende Person keinen erkennbaren Vorgang, "Bestätigen" passt zur Wirkung (Aufnahme wird übernommen). Nutzervorschlag, Issue #9. |
| A2/A3/A4 zusammengelegt | Nur noch ein Katalogeintrag `A2` ("100 Darts", Ziel 1–20 frei wählbar, Voreinstellung 20). A3 und A4 entfallen als eigene IDs | A3 und A4 hatten dieselbe Regel wie A2 (`TargetPracticeGame`) und dieselbe freie Zielwahl in der Oberfläche — drei Kacheln für eine Übung. Die analogen Einzel-Übungen C4 (100 Darts at Double), D3 (100 Darts at Triple) und E1 (100 Darts at Bull) haben ebenfalls nur eine ID je Ring; A2–A4 war hier die Ausnahme. `TRAINING_GAMES.md` (jetzt 66 statt 68 IDs), `REQUIREMENTS.md`, `ROADMAP.md` (0.4.0: 34 statt 36 Varianten) und `ACCEPTANCE_TESTS.md` T24 entsprechend angepasst. Nutzerentscheidung nach Rückfrage, nicht Vorschlag. |

Kein Datenverlust bei bestehenden Einheiten: `GameCatalog.find("A3")`/`"A4"` liefert jetzt `null`, was alle Aufrufstellen bereits vertragen (z. B. `bestPerGame` in `TrainingCatalogViewModel`, das bei unbekannter ID nur `lowerIsBetter = false` annimmt). Es gab keine Schemaänderung, daher keine Room-Migration nötig. Sollten auf einem Testgerät bereits Einheiten unter `gameId` "A3" oder "A4" liegen, bleiben sie in der Datenbank erhalten, tauchen aber nicht mehr unter einer eigenen Kachel auf — auf dem aktuellen Testgerät sind das laut Protokoll ausschließlich A2-Testläufe, A3/A4 wurden nie manuell gespielt.

## Kategorie C: Doppeltraining (0.4.4, Schritt 4)
| Thema | Entscheidung | Begründung |
|---|---|---|
| Übungen | C1 Bob's 27, C2 Around the Clock Doubles, C4 100 Darts at Double, C5 Lieblingsdoppel, C7 Doubles Lock, C9 Doppelketten, C10 3 Darts Doubles, C11 Double Pressure | Kategorie C laut `TRAINING_GAMES.md`, ohne C6. |
| C6 verschoben | `GameEntry("C6", ...)` bleibt ohne `factory`, also nicht spielbar | C6 teilt sich laut Spezifikation dieselbe Datenmangel-Regel mit B8 (siehe `GameCatalog.kt`, Kommentar bei B8/C6). Beide bleiben zurückgestellt, bis diese Regel existiert. Nutzerentscheidung, nicht Vorschlag, wie schon bei B8 in 0.4.2. |
| Neue Eingabeart `HitCount` | C1, C5, C7, C10 fragen pro Aufnahme nur, wie viele der drei Darts getroffen haben (`HitCountDraft`/`HitCountKeys`, Zahlen 0–3) statt jeden Dart einzeln zu erfassen | Die Spezifikation zählt bei diesen vier Übungen nur Trefferanzahl pro Aufnahme, nicht welcher Dart traf. `InputKind.HitCount` und `VisitInput.Hits` waren seit 0.4.0 in der Datenschicht vorbereitet, aber ohne Oberfläche. |
| C4: Innen/Außen-Tasten | `CategoryKeys` bekommt eine zusätzliche Reihe (Innen, Außen) zwischen Treffer und den Nachbartasten, sichtbar nur wenn `categoryOptions` beide enthält | `HitCategory.InnerMiss`/`OuterMiss` existierten seit 0.4.0 für genau diesen Fall, die Oberfläche hat sie bisher nicht gelesen. Reihenfolge (Treffer, Innen, Außen, Links, Rechts, Daneben) folgt `TRAINING_GAMES.md`, C4. |
| C9: `X01Rules` wiederverwendet | Doppelketten nutzt `X01Rules.evaluateDarts`/`FinishRule.DoubleOut` unverändert, nur mit wechselndem Rest statt festem Startscore | Dieselbe Bust-/Checkout-Logik wie bei A6 (3001 Scoring); ein zweites Regelmodul für "Scoren bis zum Doppel" wäre doppelte Logik für denselben Fachbegriff (`TECHNICAL_SPECIFICATION.md`). |
| C9: Standardkette | 15 Durchgänge, Rest fällt reihum durch `[40, 36, 32, 28, 24, 16]` | Die Spezifikation nennt eine "fallende Kette von Resten", aber keine konkreten Zahlen. Werte liegen alle unter 170 (Double-Out ohne Finish-Tabelle sinnvoll) und wiederholen sich, damit auch bei 15 Durchgängen Abwechslung bleibt. Vorschlag. |
| C9: Bonus-Dart bei Bull | Die Spezifikation erwähnt einen Bonus-Dart bei Bull-Finish nicht gesondert; `DartField` kennt Bull nur als Ziel 25 mit `isDouble` für Bull's Eye, kein eigener Bonus-Mechanismus | Vereinfachung: Bull wird wie jedes andere Doppel behandelt (`X01Rules` prüft nur `isDouble`). Vorschlag, dokumentiert auch im KDoc von `DoubleChainGame`. |
| C11: Standardleiter | D20 → D16 → D10, 99 Darts Obergrenze | Die Spezifikation nennt "eine feste Leiter von Doppeln", aber keine Zahlen. Drei Stufen passen zum 99-Darts-Rahmen der übrigen B/C-Übungen mit Dart-Obergrenze (B5, B9). Vorschlag. |
| C11: Auf/Ab-Regel | Mindestens ein Treffer in einer Aufnahme rückt eine Stufe auf, sonst eine Stufe zurück auf den Start (nicht nur eine Stufe runter) | Spezifikationstext: "sonst zurück auf Start". Erzwingt echten Druck statt eines langsamen Abstiegs. |
| C5: Standardliste | 20, 16, 8, 10, 4 | Die Spezifikation lässt die Auswahl der "Lieblingsdoppel" offen; eine feste Vorgabe ist nötig, solange es keine Oberfläche zum Einstellen eigener Listen gibt (kommt mit den Favoriten/Einstellungen einer späteren Version). Vorschlag. |
| C7: Trefferzahl pro Doppel | 3 Treffer pro Doppel, in beliebig vielen Aufnahmen gesammelt (`HITS_NEEDED = 3`) | Spezifikation: "Sammle drei Treffer auf jedem Doppel". Die Anzeige `extra` zeigt den Fortschritt je Doppel (z. B. "D1 · 1/3"). |

Beim manuellen Test im Emulator wurden keine neuen Fehler gefunden. Eine vorbestehende Kopfzeilen-Beschriftung
fiel dabei auf: Für alle `CategoryPerDart`-Übungen (auch B1, seit 0.4.2) zeigt die laufende Aufnahme-Kopfzeile
immer "Hits N" an, auch wenn `resultUnit` z. B. "darts" ist (B1, C2, C11) — die Zahl selbst
(`progress.value`) ist dabei korrekt (z. B. geworfene Darts), nur die Beschriftung passt nicht zum Einheitennamen.
Da dieses Verhalten unverändert aus 0.4.2 übernommen wird und kein neuer Fehler dieses Schritts ist, bleibt es
hier unangetastet; Korrektur wäre ein eigener, kategorieübergreifender Schritt.

Tests: `BobsTwentySevenGameTest`, `AroundTheClockDoublesGameTest`, `DoublePracticeGameTest`,
`FavouriteDoublesGameTest`, `DoublesLockGameTest`, `DoublesTourGameTest`, `DoublePressureGameTest`,
`DoubleChainGameTest` (je eine Logikdatei pro Übung), `GameCatalogTest` (C1–C11 spielbar bzw. C6 nicht,
Rekordrichtung), `TrainingSessionViewModelTest` (HitCount-Entwurf und Buchung). Manueller Test im Emulator:
alle acht Übungen durchgespielt (C1 Zielwechsel D1→D2 nach Trefferzahl, C5 Standardliste 20→16, C7
Trefferzähler je Doppel, C10 Zielwechsel unabhängig von Treffern, C4 Innen/Außen-Tasten, C9 Bust-Erkennung
über `X01Rules`, C11 Leiteraufstieg nach Treffer, C2 Wiederholung bei null Treffern), siehe
`protokoll/0.4.4-kategorie-c.md`.

## Kategorie D: Tripletraining (0.4.5, Schritt 5)
| Thema | Entscheidung | Begründung |
|---|---|---|
| Übungen | D1 Around the Clock Triples, D3 100 Darts at Triple, D4 Power Scoring, D5 Triple Switch, D7 Triple Lock, D8 Triple Challenge | Kategorie D laut `TRAINING_GAMES.md`, ohne D6. |
| D6 verschoben | `GameEntry("D6", ...)` bleibt ohne `factory`, also nicht spielbar | Die Spezifikation verweist für D6 ausdrücklich auf dieselbe Datenmangel-Regel wie C6 ("bei Datenmangel wie C6"). D6 teilt sich diese Regel mit B8 und C6 (siehe `GameCatalog.kt`, gemeinsamer Kommentar). Alle drei bleiben zurückgestellt, bis die 30-Tage-Schwächenauswertung aus 0.6.0 existiert. |
| D1: kein Bull | `AroundTheClockTriplesGame` nutzt `SEQUENCE = (1..20).toList()` ohne Bull, sonst identisch zu C2 (Around the Clock Doubles) | Der Triple-Ring existiert auf dem Bull nicht; eine aufsteigende Folge bis T20 ist die einzige sinnvolle Auslegung. |
| D3: eigene Kategorie `DoubleMiss` | `HitCategory` bekommt einen fünften Wert `DoubleMiss`; `TriplePracticeGame` nutzt `CATEGORIES = [Hit, InnerMiss, OuterMiss, DoubleMiss]` | Bei einem Treffer auf Doppel/Single gibt es beim Triple-Ring zwei Außenzonen (großes Single, dann Doppelring), bei C4 (Double-Ziel) dagegen nur eine (Draht/daneben). `TRAINING_GAMES.md`, D3: "Treffer, kleines Single innen, großes Single außen, Doppel, linker/rechter Nachbar, sonstiger Miss". |
| D3: Oberfläche verallgemeinert | `CategoryKeys` filtert eine Liste `[InnerMiss, OuterMiss, DoubleMiss]` nach den tatsächlich vorhandenen `categoryOptions`, statt wie bisher ein festes Innen/Außen-Paar zu zeichnen | So bleibt die Reihe für C4 (zwei Tasten) unverändert und zeigt bei D3 automatisch drei Tasten, ohne doppelten UI-Code. |
| D4: neues Muster, feste Zielfolge | `PowerScoringGame` wechselt das Ziel nach jedem Visit zyklisch T20 → T19 → T18 (`visitIndex % 3`), unabhängig vom Treffer; 108 Darts gesamt | Einzige Übung dieser Art in Kategorie D: kein wanderndes oder aufsteigendes Ziel, sondern ein fester, sich wiederholender Rhythmus. Spezifikation nennt 108 Darts gesamt und 36 je Ziel; beides ist nur mit einem festen 3er-Zyklus über 36 Wiederholungen konsistent. |
| D4: "Blöcke" nicht separat modelliert | Der Spezifikationstext "Neun Darts je Block... vier Blöcke und damit 36 Darts je Ziel" ist in sich widersprüchlich (9 Darts/Block × 4 Blöcke wäre 36, nicht 108 Darts gesamt; 108 Darts passen nur zu 36 je Ziel bei zyklischem Wechsel jeden Visit). Umgesetzt sind die beiden widerspruchsfreien Zahlen (108 gesamt, 36 je Ziel), eine Block-Zählung wirkt sich auf die Punktzahl nicht aus und entfällt. | Vorschlag, dokumentiert im KDoc von `PowerScoringGame`. |
| D5: `ScoringSwitchGame.visitTargets` wiederverwendet | `TripleSwitchGame` ruft die bestehende, öffentliche Funktion `ScoringSwitchGame.visitTargets(seed, visitIndex)` (aus A10) direkt auf, statt den wandernden Zielalgorithmus zu duplizieren | Die Spezifikation merkt bei D5 ausdrücklich an: "Vorschlag zur Auslegung für A10 und D5" — beide Übungen sollen denselben Algorithmus für den Zielwechsel teilen. Nur die Zählregel unterscheidet sich (siehe nächste Zeile). |
| D5: nur echter Tripletreffer zählt | Ein Dart zählt nur dann einen Punkt, wenn `segment == target && multiplier == 3`; bei A10 zählt dagegen jeder Ring mit dem passenden Segment (dessen Punktwert) | Die Übung heißt "Triple Switch" und soll Tripletreffer unter wechselndem Ziel trainieren, nicht Gesamtscore wie A10. Ein Single- oder Doppeltreffer auf das richtige Segment zählt daher bewusst nicht. |
| D7: 5 statt 3 Treffer, kein Bull | `TripleLockGame` mirrort C7 (Doubles Lock), aber mit `HITS_NEEDED = 5` und `SEQUENCE = (20 downTo 10).toList()` ohne Bull | Spezifikation D7: "Sammle fünf Treffer auf jedem Triple", Reihenfolge T20 bis T10. Da ein Visit höchstens 3 Treffer liefert (`DARTS_PER_VISIT = 3`), braucht jedes Ziel mindestens zwei Visits, bevor es weiterspringt — im Unit-Test ursprünglich falsch mit nur einem Visit angenommen, beim Schreiben korrigiert (siehe Tests). |
| D8: freies Ziel, Zählung pro Dart | `TripleChallengeGame` mirrort B7 (Grouping, kein festes Ziel, `targets()` liefert eine leere Liste), zählt aber pro einzelnem Dart statt pro Gruppe: ein Punkt für jeden echten Tripletreffer mit `segment in 10..20` | Spezifikation: "99 Darts, kein festes Ziel, jedes Triple von T10 bis T20 zählt einen Punkt" — anders als B7 keine Mindestanzahl gleicher Treffer pro Aufnahme nötig. |
| Neue Ressource `unit_hits` | String-Ressource `unit_hits` ("Hits"/"Treffer") ergänzt, dazu ein `"hits" -> stringResource(R.string.unit_hits)`-Zweig in `resultUnitLabel()` | D8 ist die erste `FieldPerDart`-Übung mit `resultUnit == "hits"`; bisher traf nur `CategoryPerDart`/`HitCount` auf diesen Einheitennamen, dort fing ein anderer Code-Zweig ihn schon vorher ab. Ohne die Ergänzung hätte die Ergebnisanzeige bei D8 keine Einheit gezeigt. |

Beim manuellen Test im Emulator wurden keine neuen Fehler gefunden; die bereits aus 0.4.4 bekannte
"Hits"-Kopfzeilen-Beschriftung betrifft jetzt zusätzlich D1 und D4 (beide `resultUnit != "hits"`), bleibt aber
aus denselben Gründen unangetastet (siehe Abschnitt zu Kategorie C oben).

Tests: `AroundTheClockTriplesGameTest`, `TriplePracticeGameTest`, `PowerScoringGameTest`,
`TripleSwitchGameTest`, `TripleLockGameTest`, `TripleChallengeGameTest` (je eine Logikdatei pro Übung),
`GameCatalogTest` (D1, D3–D5, D7, D8 spielbar, D6 weiterhin nicht, Rekordrichtung bei D1/D7). Manueller Test
im Emulator: alle sechs Übungen durchgespielt (D1 Zielwechsel T1→T2 nach Treffer, D3 alle fünf Kategorien
inkl. neuer Doppel-Taste, D4 Zielwechsel T20→T19 nach drei Darts, D5 echter Tripletreffer zählt, Single/Triple
daneben nicht, D7 Zielwechsel T20→T19 erst nach fünf Treffern über zwei Aufnahmen, D8 freie Zielwahl mit
Zählung nur für Triple im Bereich T10–T20), siehe `protokoll/0.4.5-kategorie-d.md`.

## Kategorie E: Bulltraining (0.4.6, Schritt 6, letzter Schritt von 0.4.0)
| Thema | Entscheidung | Begründung |
|---|---|---|
| Übungen | E1 100 Darts at Bull, E4 Bull Streak, E5 Bull Scoring, E6 Bull Switch | Kategorie E laut `TRAINING_GAMES.md`. Anders als B8/C6/D6 hängt kein E-Spiel an der noch fehlenden Datenmangel-Regel; alle vier sind spielbar. Damit ist 0.4.0 (A–E, 34 Varianten) vollständig, bis auf die drei bewusst zurückgestellten B8/C6/D6. |
| Neue `HitCategory`-Werte | `OuterBull` (25 Punkte) und `Bullseye` (50 Punkte) ergänzt | E1 und E5 brauchen eine Einordnung je Dart mit zwei Trefferstufen statt einer; die bestehenden Kategorien (Hit/InnerMiss/OuterMiss/DoubleMiss) bilden kein Punktegefälle ab. |
| E1: reale Bullpunkte statt Trainingspunkte | `BullPracticeGame.resultValue` summiert echte Punktwerte (0/25/50) statt der in `TRAINING_GAMES.md` beschriebenen Trainingspunkte (0/1/2) | Beide Skalen haben dasselbe 2:1-Verhältnis; echte Punkte lassen sich direkt mit dem bestehenden `ResultSection`-Code zeigen, ohne eine dritte Punkteskala einzuführen. Reiche Auswertung (längste Serie, "150er"-Bonus) ist laut `ROADMAP.md` ohnehin erst für 0.7.0 vorgesehen. Vorschlag, dokumentiert im KDoc von `BullPracticeGame`. |
| E5: Wiederverwendung von E1s Dart-für-Dart-Mechanik | `BullScoringGame` nutzt exakt `BullPracticeGame.CATEGORIES`/`pointsOf` (Miss/25/50 je Dart) statt eines neuen Eingabetyps für getrennte 25er-/50er-Zähler je Aufnahme | Die Spezifikation beschreibt zwei separate Zähler pro Aufnahme, was einen neuen `VisitInput`-Fall nur für ein einziges Spiel bedeutet hätte. Die Punkteformel (25×Anzahl + 50×Anzahl) ist mit der Dart-für-Dart-Zählung automatisch erfüllt. Der optionale Zielmodus "≥500 Punkte" aus der Spezifikation ist nicht umgesetzt (offener Punkt), da er mit der bestehenden 1–20-Zielzahlauswahl kollidieren würde. Vorschlag, dokumentiert im KDoc von `BullScoringGame`. |
| E4: "Leben" als neuer Mechanismus | `BullStreakGame` führt zehn Leben (`DEFAULT_LIVES = 10`, fest verdrahtet) ein; ein Fehlwurf kostet ein Leben und setzt die laufende Serie zurück, bei null Leben endet die Übung sofort mitten in der Aufnahme | Erste `CategoryPerDart`-Übung mit Abbruch mitten in einer Aufnahme. Die Spezifikation nennt "einstellbare Leben", eine Oberfläche dafür existiert aber noch nicht; zehn feste Leben sind der im Fließtext genannte Richtwert. Vorschlag, dokumentiert im KDoc von `BullStreakGame`. |
| E6: sieben feste Kombinationen statt freier Auswahl | `BullSwitchGame.COMBOS` enthält sieben der neun in `TRAINING_GAMES.md` genannten Kombinationen, automatisch zyklisch über alle 33 Aufnahmen (`visitIndex % 7`) | Die genannten Modi "Zufall" und "eigene Kombinationen" bräuchten eine neue Auswahloberfläche; die bestehende 1–20-Zahlenauswahl passt nicht zu einer Liste benannter Dreier-Kombinationen. Automatische Rotation zeigt trotzdem alle Kombinationen regelmäßig, ohne neue UI. "Zufall"/"eigene Kombinationen" bleiben offener Punkt. Vorschlag, dokumentiert im KDoc von `BullSwitchGame`. |
| E6: Ring bei Triple/Double fest, Segment frei | `BullSwitchTarget.TripleAny`/`DoubleAny` prüfen nur `multiplier`, nicht `segment` | Die Spezifikation nennt für die Kombinationen "Triple/Triple/Bull" und "Triple/Bull/Double" keine Segmentzahl, merkt aber selbst an: "Bei ausdrücklich als Triple oder Double definierten Aufgaben gilt der verlangte Ring." Das legt die Auslegung "Ring fest, Segment frei" nahe. |
| `ResultSection`: echter Bugfix für Bullpunkte und Serie | Neuer Zweig `isBullPoints` (zeigt Bullseye/Outer-Bull/Miss-Aufschlüsselung) sowie `state.resultUnit != "streak"` in der bestehenden Hits/Quote-Bedingung ergänzt | Ohne den Fix hätte die bisherige Quote-Berechnung (`result * 100 / darts`) bei E1/E5 falsche Werte gezeigt (Bullpunkte können die Dartzahl übersteigen) und bei E4 die längste Serie fälschlich als Trefferquote dargestellt. Anders als die bekannte "Hits"-Kopfzeile ist das ein echter, vor der Auslieferung behobener Fehler, kein dokumentiertes Altproblem. |
| `FieldKeys`: Bugfix für das Bull-Ziel in E6 | Beim manuellen Test fiel auf, dass der Bull-Slot einer Aufnahme (Ziellabel "Bull") mit den bisherigen Ringtasten (Triple/Single/Double) nicht getroffen werden konnte: `targetSegment` löste für das nicht-numerische Label "Bull" immer zu `null` auf, jeder Tastendruck wurde fälschlich als Fehlwurf gebucht. Behoben durch eine Sonderauflösung auf `DartField.BULL_SEGMENT` in `TrainingSessionViewModel.pressRing` sowie eigene "50"/"25"-Tasten in `FieldKeys`, sobald der aktive Slot auf "Bull" zielt. | Echter, beim manuellen Emulatortest gefundener und noch vor der Auslieferung behobener Fehler (siehe Protokoll). Ohne den Fix wäre E6 nicht wie spezifiziert spielbar gewesen. |
| Info-Box ohne Darts-Zeile bei E6 | `InfoSection` zeigt nur `plannedDarts`, nicht `plannedVisits`; E6 (wie A5, A11, A12, B7, C9, D5, D8) nutzt `plannedVisits` und hat daher eine leere Infozeile | Vorbestehendes, nicht durch E6 verursachtes Verhalten (betrifft bereits sieben ausgelieferte Übungen); bleibt aus denselben Gründen unangetastet wie die "Hits"-Kopfzeile. |

Beim manuellen Test im Emulator wurde außer dem oben beschriebenen, noch vor der Auslieferung behobenen
E6-Bug kein weiterer neuer Fehler gefunden. Die bereits bekannte "Hits"-Kopfzeilen-Beschriftung betrifft jetzt
zusätzlich E1, E4 und E5, bleibt aber aus denselben Gründen unangetastet (siehe Abschnitt zu Kategorie C oben).

Tests: `BullPracticeGameTest`, `BullStreakGameTest`, `BullScoringGameTest`, `BullSwitchGameTest` (je eine
Logikdatei pro Übung), `GameCatalogTest` (E1/E4/E5/E6 spielbar, korrekter `InputKind`, E6-Rotation über 33
Aufnahmen). Manueller Test im Emulator: alle vier Übungen durchgespielt (E1 Dart-für-Dart-Eingabe 50/25/Miss,
Hits-Anzeige zeigt reale Bullpunkte; E4 Leben/Serie: ein Fehlwurf setzt die Serie zurück und kostet ein Leben;
E5 Formel 25+25+50=100 korrekt; E6 Zielrotation "20 Bull 20" → "19 Bull 19" nach einer Aufnahme, Bull-Slot nach
dem Fix korrekt mit 50/25-Tasten spielbar, alle drei Darts einer Aufnahme zählen als Treffer), siehe
`protokoll/0.4.6-kategorie-e.md`.

## Kategorie F, Teil 1: Checkouttraining (0.5.1, Schritt 7)

| Thema | Entscheidung | Begründung |
|---|---|---|
| Übungen | F1 121 Checkout, F2 170 Checkout, F3 Catch 40 | Die drei reinen Score-Herunterzähl-Spiele aus Kategorie F, am nächsten an der bestehenden `TotalScore`-Eingabe (A6/A11). F4, F5, F8, F9, F11, F14, F16, F17, F18 bleiben als Platzhalter angelegt, analog zum Vorgehen bei den anderen Kategorien (alle Spiel-IDs einer Kategorie werden gemeinsam gescaffoldet, siehe Commit `b49d4a8`). |
| F15 zurückgestellt | Kein Eintrag für F15 "Problemfinishes" angelegt außer dem Platzhalter | Braucht wie B8/C6/D6 die 30-Tage-Schwächenauswertung aus `ROADMAP.md` 0.6.0; dieselbe Begründung wie bei den drei bereits zurückgestellten Übungen. |
| Neue `SkillGroup.Checkout` | Eigene Gruppe statt Wiederverwendung von `Scoring` | Kategorie F ist fachlich eigenständig (Checkout-/Finish-Training statt reinem Scoring) und hat laut `TRAINING_GAMES.md` eine eigene Überschrift. |
| F1: fester Dartbudget statt Schwierigkeitsauswahl | `CheckoutPracticeGame` nutzt einen festen Standardwert (121 Start, 60 Darts), keine Oberfläche für "Zeitlimit oder unbegrenzt" bzw. "Dartbudget nach Schwierigkeit" aus der Spezifikation | Es gibt aktuell keine Oberfläche, um `GameSettings` pro Sitzung zu verändern (alle Werte kommen fest aus `GameEntry.defaultSettings`); eine neue Einstellungsoberfläche nur für F1 wäre Überengineering für diesen Schritt. Vorschlag, dokumentiert im KDoc von `CheckoutPracticeGame`. |
| F1/F2/F3: `dartsInNextVisit` bleibt fix, Rundenende erst nachträglich geprüft | Alle drei Spiele geben immer `ScoreRules.DARTS_PER_VISIT` (3) zurück und prüfen das Budget-/Rundenende erst nach dem Anwenden einer vollen Aufnahme (wie `FirstNineGame`), nie durch Kürzen der angeforderten Dartzahl | `TrainingSessionViewModel.confirmTotal()` bucht eine Nicht-Checkout-Aufnahme immer mit den vollen 3 Darts; eine gekürzte `dartsInNextVisit`-Rückgabe (wie bei `ScoringSwitchGame`, das aber `FieldPerDart` nutzt) hätte bei `TotalScore`-Eingabe keine Wirkung gehabt und wäre ein inkonsistentes Muster gewesen. |
| F2: Rundenende bei Checkout oder 9 Darts | `CheckoutSprintGame` beendet eine Runde, sobald entweder eingecheckt wurde oder 9 Darts in der Runde verbraucht sind (`MAX_DARTS_PER_ROUND = 9`), danach Rest zurück auf 170 | Direkte Umsetzung der Spezifikation ("10 Durchgänge, max. 9 Darts"); Ergebnis ist die Summe aller tatsächlich geworfenen Darts über 10 Runden, weniger ist besser (`lowerIsBetter = true`). |
| F3: Punkteformel über Dartzahl der Aufnahme | `CatchFortyGame.pointsFor(darts)`: 2 Darts → 3 Punkte, 3 Darts → 2 Punkte, 4–6 Darts → 1 Punkt, kein Finish nach 6 Darts → 0 Punkte, Rest rückt in jedem Fall zur nächsten Zahl (61 bis 100) vor | Direkte Umsetzung der in `TRAINING_GAMES.md` beschriebenen Punktestufen. Dass 99 nicht mit 2 Darts auscheckbar ist (maximal 119/120 Punkte möglich), wird nicht gesondert geprüft, sondern ergibt sich automatisch aus den vom Nutzer gemeldeten Dartzahlen, genau wie bei jeder anderen `TotalScore`-Übung; per Unit-Test anhand von `ScoreRules.canFinish` dokumentiert. |
| Bugfix: `training_soon` ohne feste Versionsnummer | Text für noch nicht spielbare Übungen geändert von "Kommt später in 0.4.0" zu "Noch nicht gebaut" (beide Sprachen) | Beim manuellen Test fiel auf, dass der alte, fest verdrahtete Text bei den zehn neuen F-Platzhaltern (und bereits vorher bei B8/C6/D6) eine falsche, veraltete Versionsnummer zeigte. Echter, vor der Auslieferung behobener Fehler. |

Tests: `CheckoutPracticeGameTest`, `CheckoutSprintGameTest`, `CatchFortyGameTest` (je eine Logikdatei pro
Übung, inkl. eines Tests, der die 99-mit-2-Darts-Grenze über `ScoreRules.canFinish` belegt), `GameCatalogTest`
(47 IDs insgesamt, F1/F2/F3 spielbar und übrige F-IDs noch nicht, korrekter `InputKind` und `lowerIsBetter`).
Manueller Test im Emulator: F1 (Checkout bucht korrekt, Rest setzt auf 121 zurück, Undo funktioniert), F2
(sofortiger 3-Dart-Checkout beendet die Runde vorzeitig, zwei Busts à 3 Darts füllen das 9-Dart-Budget und
beenden die Runde automatisch ohne Checkout), F3 (2-Dart-Checkout gibt 3 Punkte, eine Runde ohne Finish nach
6 Darts gibt 0 Punkte und rückt trotzdem zur nächsten Zahl vor). Dabei kein neuer Fehler außer dem oben
beschriebenen, noch vor der Auslieferung behobenen `training_soon`-Bug gefunden, siehe
`protokoll/0.5.1-kategorie-f-teil1.md`.

## Feedback Runde 1 (0.5.2)

| Thema | Entscheidung | Begründung |
|---|---|---|
| 99 statt 100 Darts (A2, A10, B6, C4, D3, D5, E1) | `DEFAULT_DARTS`/`DEFAULT_PLANNED_DARTS` bei allen sieben Übungen von 100 auf 99 gesetzt, vier Titel mit "100" im Namen umbenannt ("100 Darts" → "99 Darts" usw.) | 99 ist durch 3 teilbar (33 volle Aufnahmen), 100 endet mit einer unvollständigen letzten Aufnahme. Stellt die Konsistenz zu B5, C11 und D8 her, die schon immer 99 nutzten. Nutzerfeedback 12/2026. |
| Around the Clock (B1, C2, D1): Modus "Fortlaufend" | Neue Einstellung auf dem Info-Bildschirm vor dem Start: "Je Aufnahme" (Standard, heutiges Verhalten) oder "Fortlaufend" (Ziel wechselt sofort nach einem Treffer, auch innerhalb derselben Aufnahme) | Ursprünglich als erzwungene Verhaltensänderung angefragt, dann vom Nutzer selbst zu einer Option revidiert, um das bestehende Verhalten nicht zu verlieren. Über `GameSettings.extras` gespeichert (wie der Zufalls-Startwert), bleibt bei "Nochmal spielen" erhalten. |
| `TrainingGame.liveTargets()` als neue, defaultimplementierte Methode | Zusätzlich zu `targets(state)` (fest für die ganze Aufnahme) gibt es jetzt `liveTargets(state, draftSoFar)`, das aus der schon eingegebenen, aber noch nicht gebuchten Aufnahme das Ziel für den nächsten offenen Dart berechnet; nur B1/C2/D1 überschreiben sie | Die 3-Dart-Aufnahme wird weiterhin als Ganzes gebucht (gleicher Booking-Takt wie "Je Aufnahme", kein 3-Sekunden-Delay nach jedem einzelnen Dart), aber die Zielanzeige soll sich schon beim Eintippen aktualisieren. Eine Alternative (jeder Dart als eigene 1-Dart-Aufnahme) wurde verworfen, weil sie "Fortlaufend" durch den Auto-Buchungs-Delay langsamer gemacht hätte als "Je Aufnahme" — das Gegenteil der gewünschten Wirkung. |
| C2/D1: 15-Fehlwürfe-Deckel pro Dart statt pro Aufnahme in "Fortlaufend" | `applyPerHit` prüft den Deckel nach jedem einzelnen Dart, nicht erst am Ende der Aufnahme | Im Modus "Fortlaufend" kann eine Aufnahme mehrere Ziele durchlaufen; der Deckel muss sich auf das jeweils aktuelle Ziel beziehen, nicht auf die ganze Aufnahme, sonst würde ein Zielwechsel mitten in der Aufnahme den Fehlwurf-Zähler des neuen Ziels falsch vorbelegen. |
| `playAgain()` behält andere `extras` | Vorher `settings.copy(extras = "")`, jetzt `settings.withoutExtra(GameExtras.SEED_KEY)` | Hätte sonst bei jedem "Nochmal spielen" den gewählten Zielwechsel-Modus stillschweigend auf "Je Aufnahme" zurückgesetzt. Nur der sitzungsgebundene Zufalls-Startwert soll beim Neustart verschwinden. |
| Infotext größer statt Info-Icon | `bodyMedium` → `bodyLarge` im Infotext vor einer Übung | Einfacher umzusetzen als ein zusätzliches Icon mit eigenem Klickziel, kein zusätzlicher Interaktionsschritt. Nutzerfeedback 12/2026. |
| Trainingsliste merkt sich die Scroll-Position | `ScrollState` liegt jetzt in `MainContent` (`MyDartApp.kt`) statt in `TrainingScreen` selbst, mit `rememberSaveable(saver = ScrollState.Saver)` | `TrainingScreen` wird beim Öffnen einer Übung aus der Komposition entfernt (manuelles `when` in `MainContent`, keine Jetpack Navigation) und beim Zurückgehen neu aufgebaut; ein dort selbst gehaltener Scroll-Status ginge dabei jedes Mal verloren. `MainContent` bleibt über diesen Wechsel hinweg komponiert. |

## Finishvarianten ohne Routensuche (0.5.3)

F4, F5, F8, F9, F11 und F14 (sechs der verbleibenden acht Übungen von Kategorie F) sind jetzt spielbar. Alle sechs
validieren weiterhin nur über `ScoreRules.canFinish`/`X01Rules.checkTotal`, ob ein Rest grundsätzlich auschecken
lässt — **ohne** zu wissen, welcher Weg dahin der beste ist. Die eigentliche Routensuche (bevorzugte Doppel,
Stellwege, 70/30-Gewichtung) ist bewusst zurückgestellt und betrifft erst F16–F18, siehe Abschnitt
"Routensuche (Entwurf, noch nicht gebaut)" unten.

| Thema | Entscheidung | Begründung |
|---|---|---|
| `X01Rules.checkTotal(..., maxDarts: Int = ScoreRules.DARTS_PER_VISIT)` | Neuer optionaler Parameter statt der bisher festen 3 | F4 braucht pro Versuch nur 2 Darts statt 3. Rückwärtskompatibel (Standardwert 3), alle anderen Aufrufer unverändert. Ein Rest wie 99 ist mit 2 Darts zwar als Summe erreichbar (T19+T14), aber nicht als Doppel-Finish — `checkTotal` liefert dafür korrekt `CannotFinish`, nicht `NotReachable`. |
| `TrainingSessionUiState.maxTotalDarts` + `DartCountDialog(1..state.maxTotalDarts)` | Der "Wie viele Darts"-Dialog zeigt jetzt je Übung 1 bis `dartsInNextVisit()` Knöpfe, vorher immer fest 1–3 | Ohne diese Änderung hätte F4 nach einem Checkout trotzdem 3 Darts zur Auswahl angeboten, obwohl nur maximal 2 geworfen werden. Manuell im Emulator bestätigt: F4 zeigt nur "1"/"2", F9 weiterhin "1"/"2"/"3" (Einzelbesuch bleibt bei 3). |
| `confirmTotal()`: nicht-Checkout bucht `active.dartsInNextVisit` statt fest 3 | Eine normale (nicht auschecken, nicht Bust) Eingabe hat per Definition den ganzen Budget-Rahmen des Versuchs verbraucht | Folgerichtig aus dem vorigen Punkt: Sonst hätte F4 bei einem Fehlversuch weiterhin 3 Darts gebucht statt der tatsächlichen 2. Im Emulator verifiziert (Dart-Zähler sprang korrekt von 2 auf 4, nicht auf 5). |
| Reichweiten-Filter nur bei F4 und F5, nicht bei F8/F9/F11/F14 | F4 (2 Darts) und F5 (3 Darts) ziehen ihre 20 Zufallswerte nur aus mit `ScoreRules.canFinish` geprüften Resten (schließt z. B. 99/105 bei F4, die sieben 3-Dart-Bogeys bei F5 aus); F8 (9 Darts), F9 (Leiter, 6 Darts/Runde), F11 (6 Darts, Bereich 41–80) und F14 (6 Darts) brauchen keinen Filter | Mit mehr als einem 3-Dart-Besuch lässt sich praktisch jeder Rest im jeweiligen Bereich lösen (zur Not über einen Zwischenwurf), das deckt sich mit der unabhängigen Berechnung aus dem Opus-Entwurf der Routensuche. F11s Bereich 41–80 liegt ohnehin komplett unterhalb der 3-Dart-Bogeys, ein einzelner Besuch reicht immer. |
| F14 Lieblingsfinishes: eine Liste, kein mehrere benannte Listen | `GameSettings.extra("finishes")` (kommagetrennt) + `extra("order")` ("fixed"/"random"), ohne eigene Listen-Verwaltung; Fallback `40, 32, 24, 20, 16, 12`, wenn keine eigene Liste hinterlegt ist | Nutzerentscheidung: "Eine Liste zum Start" statt mehrerer benannter Listen, um keine zusätzliche Verwaltungsoberfläche zu brauchen. Eine Eingabemaske für die eigene Liste existiert in diesem Schritt noch nicht (nur die Spiellogik liest die Einstellung); das Anlegen einer eigenen Liste in der Oberfläche ist ein offener Punkt für einen späteren Schritt. |
| F9 Checkout Ladder: `+5` nach Checkout, `-1` nach Fehlversuch, Begrenzung auf 2–170 | Start bei Rest 61 | Manuell im Emulator bestätigt (Checkout von 40 → nächster Rest 45). Begrenzung verhindert, dass die Leiter unter den kleinsten bzw. über den größten sinnvollen Rest hinausläuft. |
| "Fehlversuche am Ende wiederholen" (laut Spec-Text bei F3/F4/F5/F11 "optional") weiterhin nicht gebaut | Keine Änderung gegenüber F1–F3 | Bereits dort zurückgestellt (siehe `protokoll/0.5.1-kategorie-f-teil1.md`), hier aus Konsistenzgründen genauso gehandhabt. Offener Punkt für einen späteren Schritt. |

### Routensuche (Entwurf, noch nicht gebaut)
Für F16 (Setup Training), F17 (Checkout-Rechner) und F18 (Checkout-Quiz) braucht es mehr als "ist der Rest
auschecken-fähig": Es muss der *beste* Weg vorgeschlagen werden (bevorzugtes Doppel, Stellweg bei den sieben
"Bogey Numbers", 70/30-Gewichtung bei zwei gleichwertigen Wegen). Ein Entwurf dafür (Module `DoublePreferences`,
`CheckoutRoutes`, `CheckoutAdvisor`, in sieben kleinen PRs) wurde ausgearbeitet; drei Regelfragen daraus sind
bereits mit dem Nutzer geklärt und gelten für die spätere Umsetzung:

| Frage | Entscheidung |
|---|---|
| Stärke der Doppel-Präferenz | Spürbar, aber moderat — ein Wunschdoppel verschiebt die Wahl, rechtfertigt aber keinen unnötigen Extra-Dart (z. B. bei 130 reicht D8 statt D16). |
| Bull bei Resten wie 50/110 | Gleichwertig zu einem normalen Doppel behandelt, nicht wie im Spec-Wortlaut ("Bull nur wenn keine gleich kurze Alternative") besonders benachteiligt — bewusste Abweichung vom Spec-Wortlaut, als Vorschlag umgesetzt. |
| Markieren eines Doppels als bevorzugt/zu vermeiden | Dreistufig per Antippen (neutral → bevorzugt → vermeiden je Doppelfeld, an Farbe/Symbol erkennbar). |

Die Implementierung selbst ist noch nicht beauftragt und folgt in einem eigenen, späteren Schritt.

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
