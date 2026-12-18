# Dart-App (Darts-Spiel)

MyDart Training: Android-App zum Dart-Training (Steeldart), komplett offline, private APK ohne Store.

## Spezifikation (Quelle der Wahrheit, nicht raten)
Alles liegt in `docs/`. Zuerst `docs/CLAUDE.md` lesen (Arbeitsanweisung), dann je nach Aufgabe:
- `REQUIREMENTS.md`: Umfang und Anforderungen
- `ROADMAP.md`: Reihenfolge der Versionen (0.1.0 bis 1.0.0), immer nur eine Phase auf einmal
- `TECHNICAL_SPECIFICATION.md`: Architektur, Daten, Sicherung, APK
- `TRAINING_GAMES.md`: die 68 Spiel-IDs (verbindlich)
- `UI_UX.md`, `STATISTICS.md`: Bedienung und Berechnungen
- `ACCEPTANCE_TESTS.md`: Mindestprüfungen (T01 bis T24)
Wenn diese Datei und `docs/CLAUDE.md` sich widersprechen, gilt `docs/CLAUDE.md` für Fachliches, diese Datei für Arbeitsweise und Git.

## Tech-Stack
- Kotlin, Jetpack Compose, Android Studio / Gradle
- Architektur: ViewModel + einfache Schichten (UI, Logik, Daten). Nicht überengineeren.
- Lokale Daten bei Bedarf mit Room

## Arbeitsweise
- Erst Plan, dann Code. Bei neuen Features zuerst einen kurzen Plan vorschlagen und auf Freigabe warten.
- In kleinen Schritten arbeiten: ein Feature pro Branch/PR.
- Nach jedem funktionierenden Schritt committen. Kleine, verständliche Commits.
- Nicht auf `main` arbeiten, immer Feature-Branch + Pull Request.
- Bei unklaren Anforderungen nachfragen statt annehmen.

## Tests
- Unit-Tests nur für Logik (z. B. Punkteberechnung, Checkout-Regeln) und ViewModels.
- Keine UI-/Scroll-Tests für einzelne Compose-Komponenten.
- Maximal 1-2 Smoke-Tests (App startet, Hauptbildschirm erscheint).
- Der Build in der CI muss grün sein, bevor ein PR fertig ist.

## CI und Release
- GitHub Actions: bei jedem Push bauen und Unit-Tests ausführen.
- Release bei Git-Tag `vX.Y.Z`: signierte APK bauen und an ein GitHub Release anhängen.
- `versionCode` muss pro Release steigen.
- Keystore, Passwörter und Schlüssel nie ins Repo. Nur als GitHub Secrets.

## Doku und Kommentare
Der Code wird größtenteils von KI geschrieben und von Menschen geprüft. Alles muss für beide lesbar sein.
- Kommentare erklären das **Warum** (Entscheidung, Regel, Sonderfall), nicht das **Was**. Gute Namen ersetzen Was-Kommentare.
- Fachregeln aus dem Darts-Spiel (z. B. Double-Out, Bust) im Code kurz erklären und auf die passende Datei in `docs/` verweisen (z. B. `TRAINING_GAMES.md`, Spiel-ID nennen).
- Öffentliche Klassen und Funktionen mit kurzem KDoc: Zweck in 1-2 Sätzen, Besonderheiten, keine Parameter-Wiederholung.
- Keine veralteten oder auskommentierten Code-Reste. Kommentare bei Änderungen mitpflegen.
- Doku in Markdown unter `docs/`: kurze Abschnitte, klare Überschriften, konkrete Beispiele statt Prosa.
  - Die vorhandenen Spezifikationsdateien nicht umbenennen oder löschen.
  - Neu: `docs/architecture.md` (Aufbau und Entscheidungen mit Begründung, auch Abweichungen von der Empfehlung) und pro Version ein kurzes Protokoll (geänderte Dateien, ausgeführte Befehle, Testergebnis, offene Punkte).
- Bei jedem Feature die betroffene Doku im selben PR aktualisieren.
- Begriffe einheitlich verwenden (z. B. immer "Leg", "Aufnahme", "Checkout") wie in den Spezifikationsdateien.

## Sprache
- Antworten, Commit-Messages und PR-Beschreibungen auf Deutsch.
- Code, Klassen- und Funktionsnamen auf Englisch.
