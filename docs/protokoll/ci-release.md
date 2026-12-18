# Protokoll: CI und Release-Workflow

Branch `feature/ci-release`. Keine neue App-Version, die App selbst bleibt bei 0.1.0.

## Geänderte Dateien
- `.github/workflows/ci.yml` (neu)
- `.github/workflows/release.yml` (neu)
- `app/build.gradle.kts`: `signingConfigs` aus Umgebungsvariablen
- `docs/architecture.md`: Abschnitt "CI und Release"
- `docs/release-anleitung.md` (neu)

## Ausgeführte Befehle und Ergebnis
| Befehl | Ergebnis |
|---|---|
| `./gradlew assembleRelease` mit Wegwerf-Keystore (Variablen gesetzt) | BUILD SUCCESSFUL, `apksigner verify` bestätigt Signatur |

| `ci.yml` auf GitHub, erster Lauf | Fehler: `gradlew` war nicht ausführbar (Windows-Datei). Behoben mit `git update-index --chmod=+x gradlew`. |
| `ci.yml` auf GitHub, zweiter Lauf | Grün. Java 25 (Temurin) ist bei `setup-java` verfügbar. Hinweis auf veraltete Action-Versionen (v4), noch ohne Folgen. |

Der Wegwerf-Keystore lag nur im temporären Ordner und wurde gelöscht. Er hat nichts mit dem späteren Release-Schlüssel zu tun.

## Nicht geprüft
- Release-Build ohne Signaturvariablen (soll unsigniert durchlaufen).
- `release.yml` ist erst mit echten Secrets und einem Tag prüfbar.

## Offene Punkte
- Schlüssel erzeugen und vier Secrets anlegen (siehe `release-anleitung.md`), durch die Eigentümerin.
- Zugang zur Release-Seite für den Ehemann klären (privates Repo).
- Erstes Release `v0.1.0` auslösen, sobald die Secrets stehen.
