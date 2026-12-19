# Release-Anleitung

So entsteht aus einer Version eine signierte APK zum Download. Einmalig: Schlüssel anlegen und als Secrets hinterlegen. Danach pro Version nur noch ein Tag.

## Einmalig: Signaturschlüssel erzeugen (Windows, PowerShell)
Der Schlüssel ist die Identität der App. **Ohne ihn lassen sich spätere Versionen nicht mehr über die alte installieren.** Datei und Passwörter deshalb zusätzlich separat sichern (z. B. Passwortmanager und USB-Stick). Nie ins Repo, nie in den Chat.

```powershell
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -keystore "$HOME\mydart-release.jks" -alias mydart -keyalg RSA -keysize 2048 -validity 10000
```
`keytool` fragt nach zwei Passwörtern (Keystore und Schlüssel, dürfen gleich sein) und nach Namensangaben (dürfen beliebig sein).

## Einmalig: Secrets in GitHub anlegen
Repo auf GitHub, Settings, Secrets and variables, Actions, New repository secret. Vier Secrets:

| Name | Inhalt |
|---|---|
| `RELEASE_KEYSTORE_PASSWORD` | Keystore-Passwort |
| `RELEASE_KEY_ALIAS` | `mydart` |
| `RELEASE_KEY_PASSWORD` | Schlüssel-Passwort |
| `RELEASE_KEYSTORE_BASE64` | Die Datei als Text, siehe unten |

Den Inhalt für `RELEASE_KEYSTORE_BASE64` in die Zwischenablage kopieren und im Browser einfügen:
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$HOME\mydart-release.jks")) | Set-Clipboard
```

## Pro Version: Release auslösen
1. In `app/build.gradle.kts` `versionName` anpassen und `versionCode` um 1 erhöhen. Das ist Teil des PRs der Version.
2. Nach dem Merge das Skript ausführen. Es prüft, dass `main` aktuell und sauber ist, liest die Version aus der Gradle-Datei, fragt einmal nach und setzt dann den Tag:
```powershell
.\scripts\release.ps1
```
   Von Hand geht dasselbe so (Beispiel Version 0.1.0):
```powershell
git checkout main
git pull
git tag v0.1.0
git push origin v0.1.0
```
3. Unter "Actions" läuft der Workflow "Release". Danach liegt die APK `MyDartTraining-v0.1.0.apk` auf der Seite "Releases" des Repos.

## Vor dem Tag: Release-APK einmal starten
Der Release-Build ist anders gebaut als die Debug-Version. In Version 0.3.0 stürzte die App nur im Release beim Start ab, obwohl alle Tests grün waren und die Debug-Version lief (siehe `docs/architecture.md`, "Release-Build ohne Code-Optimierung").

Deshalb vor jedem Tag einmal die Release-APK bauen, installieren und starten. Unit-Tests und der Debug-Build finden solche Fehler nicht.

## Installation auf dem Handy
APK auf das Handy laden und öffnen. Android fragt einmalig, ob der Quelle (Browser oder Dateien) die Installation erlaubt ist. Neuere Versionen lassen sich über die alte installieren, solange derselbe Schlüssel verwendet wurde.

## Wer darf herunterladen?
Das Repo ist privat. Wer die Release-Seite sehen soll, braucht einen GitHub-Zugang mit Leserechten (Settings, Collaborators).
