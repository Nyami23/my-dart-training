# Setzt den Release-Tag passend zur versionName in app/build.gradle.kts und pusht ihn.
# Der Push startet den Workflow .github/workflows/release.yml (signierte APK + GitHub Release).
# Aufruf im Projektordner:  .\scripts\release.ps1
# Die Datei enthaelt bewusst keine Umlaute: Windows PowerShell 5.1 liest sie sonst falsch.

$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)

function Stop-WithMessage($text) {
    Write-Host "Abgebrochen: $text" -ForegroundColor Red
    exit 1
}

# Die Version kommt aus der Gradle-Datei, damit Tag und App nie auseinanderlaufen.
$gradle = Get-Content app/build.gradle.kts -Raw
if ($gradle -notmatch 'versionName = "([^"]+)"') { Stop-WithMessage 'versionName nicht gefunden.' }
$tag = "v$($Matches[1])"

if ((git branch --show-current) -ne 'main') {
    Stop-WithMessage 'Du bist nicht auf main. Zuerst: git checkout main'
}
if (git status --porcelain) {
    Stop-WithMessage 'Es gibt nicht gespeicherte Aenderungen. Zuerst committen oder verwerfen.'
}

git fetch origin --tags --quiet
if ($LASTEXITCODE -ne 0) { Stop-WithMessage 'git fetch ist fehlgeschlagen (Internet?).' }

if ((git rev-parse HEAD) -ne (git rev-parse origin/main)) {
    Stop-WithMessage 'main ist nicht auf dem Stand von GitHub. Zuerst: git pull'
}
if (git tag --list $tag) {
    Stop-WithMessage "Den Tag $tag gibt es schon. Version in app/build.gradle.kts erhoehen."
}

Write-Host "Release $tag wird aus diesem Stand erstellt:"
git log -1 --oneline
$answer = Read-Host "Tag $tag setzen und zu GitHub schicken? (j/n)"
if ($answer -ne 'j') { Stop-WithMessage 'Nichts wurde veraendert.' }

git tag $tag
git push origin $tag
if ($LASTEXITCODE -ne 0) { Stop-WithMessage "Push fehlgeschlagen. Lokalen Tag entfernen mit: git tag -d $tag" }

Write-Host ''
Write-Host "Fertig. Fortschritt: https://github.com/Nyami23/my-dart-training/actions" -ForegroundColor Green
Write-Host "APK danach unter:    https://github.com/Nyami23/my-dart-training/releases" -ForegroundColor Green
