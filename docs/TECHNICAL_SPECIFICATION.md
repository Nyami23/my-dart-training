# Technische Umsetzung
## Architektur und Speicherung
### Rahmen
Android 14 als Untergrenze, Smartphones und Tablets im Hochformat, auch bei Größenänderung bedienbar. Empfehlung Kotlin, Android Studio, Compose, Material Design 3, Room/SQLite, DataStore, MVVM und privates Git. Claude darf Bausteine ersetzen, wenn Offlinebetrieb, Wartbarkeit, Testbarkeit und Datenübernahme erhalten bleiben. Grund und Folgen im Projekt festhalten. Keine bezahlten Dienste. Erstinstallation der Entwicklungswerkzeuge getrennt vom später vollständig lokalen App-Betrieb betrachten.

### Domänenlogik
Android-unabhängige Regelmodule für Dartfelder, Zielwahl, Score, Rest, Checkoutwege, Spielzustände, Zeit und Statistiken. Felder nach Ring und Segment identifizieren. Reihenfolge im Uhrzeigersinn ab 20: 20, 1, 18, 4, 13, 6, 10, 15, 2, 17, 3, 19, 7, 16, 8, 11, 14, 9, 12, 5. Für die Bedienung links und rechts als Nachbarn deutlich beschriften.

Konfigurierbare Regeln statt 68 getrennter Oberflächen. Eingabemodi Einzeldart, Folge, Gesamt, Trefferanzahl und Rest. Ein Regelmodul liefert erlaubte Eingaben, Zielvorschau, Auswertung und Endbedingung. Zufallsgenerator und Uhr austauschbar für Tests. Scorevalidierung über erreichbare Feldkombinationen einschließlich Miss. Keine bloßen Intervallprüfungen.

### Datenmodell als Empfehlung
Profil und Einstellungen, Übungsdefinition mit stabiler ID und Version, gespeicherte Varianten, Favoriten, Plan und Planblöcke, Termine, Ziele, Testserien, Training, Match, Gast, Bot, Leg, Aufgabe, Aufnahme und optionale Dartdetails. IDs, Zeitstempel, aktive Dauer, Sprache unabhängig von Messwerten, Regelkopie und Status speichern. Pro Aufnahme Ziele, Eingabeart, reale und gewertete Dartzahl, Ergebnis, Rest davor und danach, Bust und Doppelversuche. Unbekannte Felder bleiben leer.

Bestätigte Aufnahme und Zustand atomar schreiben. Auswertung aus Originaldaten reproduzieren. Rücknahme korrigiert abhängige Summen. Zufallsziele, Checkpoints und Planfortschritt mitführen. Keine doppelten Einträge bei wiederholtem Speichern.
## Sicherung, Wiederherstellung und Updates
### Lokale Sicherung
Ordner über Android-Dateiauswahl vom Nutzer wählen lassen und Zugriff dauerhaft prüfen. Lokales Ziel empfehlen. Nach abgeschlossener Trainingseinheit automatisch sichern und nur die letzte geprüfte Sicherung behalten. Vorschlag: auch nach vorzeitigem Speichern oder abgeschlossenem Match sichern. Kein externer Dienst. Automatische System-Cloudkopien für App-Daten ausschließen. Keine pauschalen Speicherrechte.

Konsistenten Datenstand einschließlich Einstellungen, Profil, Verlauf, aktiver Pläne und Version als temporäre Datei schreiben. Lesbarkeit, Prüfsumme, Schema und Beziehungen kontrollieren. Erst dann alte Sicherung ersetzen. Bei Fehler letzte funktionierende Datei und interne Ergebnisse erhalten. Im Profil letzten Erfolg bzw. Problem und erneute Ordnerwahl zeigen. Kein Push. Prüfsumme erkennt Schäden, bietet keinen Herkunftsnachweis.

### Wiederherstellen
Manuell Datei wählen, Kompatibilität, Datum und enthaltene Daten anzeigen. Vor Überschreiben bestätigen lassen. Bestehende Daten vorab lokal als Rettungskopie sichern. In getrenntem Zustand importieren, gegebenenfalls migrieren und prüfen. Erst danach umschalten. Bei Fehler vollständig zurückrollen. Temporäre Rettungskopie nach erfolgreicher Prüfung entfernen. Auf neuem Gerät Sicherungsziel neu wählen. Einziger lokaler Sicherungsstand schützt nicht vor Geräteverlust, wenn die Datei ebenfalls verloren geht.

### APK und Lieferung
Paketkennung ab erster installierter Fassung stabil halten. Versionscode erhöhen, lesbare Version und Änderungen anzeigen. Gleichbleibende Signatur für kompatible Updates. Signaturschlüssel lokal geschützt und separat sichern. Keine Passwörter oder Schlüssel in Chat, Git, APK-Ressourcen oder Projektarchiv. Debug- und private Release-Installation sauber unterscheiden.

Vor jeder Schemaänderung Migration mit Daten einer alten Fassung prüfen. Kein destruktiver Datenbank-Neuaufbau. Manuelle Installation unter Windows und auf Android in einfachen deutschen Schritten dokumentieren. Keine unnötigen Rechte, Internetzugriffe, Tracker oder extern geladenen Schriftarten.
