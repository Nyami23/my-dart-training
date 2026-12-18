# MyDart Training · Produktanforderungen
## Projektauftrag und Prioritäten
### Zielbild
Zwei Personen trainieren Steeldart auf eigenen Android-Geräten. Jede Person erkennt anhand ihrer Würfe, was sie gezielt üben sollte, und kann einen Wochenplan direkt am Board abarbeiten. Ein vollständiger Besuch am Board gelingt ohne Griff zum Gerät. Alle Funktionen arbeiten im Flugmodus.

### Verbindlicher Umfang
Android ab Version 14, Smartphone und Tablet, Hochformat, Deutsch und Englisch umschaltbar. Private APK, kein Store. Je Installation ein lokales Hauptprofil mit Spitzname und Wurfhand. Kurze Ersteinrichtung mit manueller Wahl des Startniveaus. Später passt sich das Niveau anhand gemessener Leistungen an. Gäste erhalten keine eigenen dauerhaften Profile.

Keine Konten, Synchronisierung, Kamera, Sprachsteuerung, Werbung, Käufe, Telemetrie, Server, externen KI-Dienste oder kostenpflichtigen Schnittstellen. Ziel sind 0 Euro laufende Kosten. Keine Dartset-Verwaltung, Tagesformabfragen, Abzeichen, Benachrichtigungen oder allgemeine Punktebewertung der Person.

### Leseschlüssel
Die neun Markdown-Dateien bilden gemeinsam die Spezifikation vom 18.12.2026. Die PDF dient als Lesefassung. Anforderungen gelten für die Zielversion. „Optional“ bezeichnet eine spätere Erweiterung. „Vorschlag“ kennzeichnet eine ergänzte Entscheidung, die vor Umsetzung geändert werden kann. „Offen“ bezeichnet fehlende Festlegungen. Die Roadmap bestimmt die Reihenfolge.

TRAINING_GAMES.md enthält 68 stabile IDs einschließlich Varianten, Rechner und Quiz. UI_UX.md beschreibt die Bedienung. STATISTICS.md regelt Berechnungen. TECHNICAL_SPECIFICATION.md behandelt Architektur und Daten. ROADMAP.md und ACCEPTANCE_TESTS.md steuern die Lieferung. CLAUDE.md und STARTPROMPT.md sind der Einstieg für Claude.
## Übung, Plan und Wiederholung
### Übungen konfigurieren
Jede Übung erhält eine Infoseite mit Ziel, Regeln, Wertung, Beispielaufnahme, Einstellungen, trainierten Fähigkeiten, Tipps, persönlichem Bestwert und bisheriger Anzahl. Geeignete Parameter ändern lassen, etwa Dart- und Rundenzahl, benötigte Treffer, Zielfelder, Reihenfolge, Zeit, Schwierigkeit und Ziel. Unsinnige Kombinationen mit Begründung sperren.

Varianten mit frei gewähltem Namen speichern. Spiele, Varianten und Pläne unbegrenzt favorisieren, sortieren und vom Dashboard starten. Eine historische Einheit lässt sich ansehen und mit ihrem damaligen Regelsatz wiederholen. Keine nachträgliche Wurfkorrektur in abgeschlossenen Einheiten.

### Wochenplanung
Eigene, vorgefertigte, schwächenbasierte und zielbasierte Pläne anbieten. Name, Beschreibung, Ziel, frei sortierbare Übungen inklusive Wiederholungen, individuelle Einstellungen, Zeit oder Dartzahl, Pausen und geschätzte Gesamtdauer. Speichern, bearbeiten, duplizieren und favorisieren. Geplante und absolvierte Einheiten im Kalender verbinden.

Während eines Plans darf man Übungen überspringen, wiederholen, austauschen oder ergänzen, pausieren, später fortsetzen und vorzeitig speichern. Restdauer und Fortschritt anzeigen. Änderungen der laufenden Einheit lassen die gespeicherte Vorlage unangetastet.

### Automatische Planung
Zeitbudget, freie Tage, Niveau, Schwächen, Ziele, zuletzt trainierte Übungen, Favoriten, Verlauf und anstehende Matches oder Turniere berücksichtigen. Termine lokal eintragen. Bei knapper Zeit zuerst weniger wichtige Übungen weglassen. Entfallene Blöcke vor dem Start zeigen. Passt kein Block, eine kurze Alternative anbieten.

Verpasste Einheiten auf den nächsten freien Trainingstag verschieben. Bestehende Termine erhalten und Doppelbuchungen vermeiden. Vorschlag bei vollem Kalender: Einheit als ausstehend anzeigen und beim nächsten freien Termin zuordnen. Keine Systembenachrichtigung.
## Ziele und Trainingsprogramme
### Ziele
Täglich, wöchentlich, monatlich, jährlich, bis zu einem Datum oder ohne Frist. Ziele für Average, Doppel-, Triple- und Checkoutquote, 180er, Darts, Dauer, Einheiten, Rekorde, Trefferquote auf ein Feld, erfolgreiche Checkouts und einzelne Übungen. Ist, Soll, Prozent, Restleistung und Restzeit anzeigen. Abgeschlossene Ziele archivieren und wiederkehrende Ziele periodisch erneuern.

### 15 vorinstallierte Pläne
Die Namen und Dauern sind festgelegt. Die folgenden Übungsfolgen sind Vorschläge. Zeiten in Minuten sind Budgets. Für zeitbasierte Varianten die letzte begonnene Aufnahme abschließen. Bei festen Aufgaben neue Durchgänge nur starten, wenn Zeit übrig ist.
- Quick Training 15 • A2 5, C4 5, F11 5
- Feierabendtraining 30 • I2 10, A5 10, C5 10
- Standardtraining 60 • I2 10, A5 15, C2 15, F8 20
- Intensivtraining 90 • I2 10, D4 20, A11 15, C1 15, F1 30
- Profitraining 120 • I3 20, A10 20, D5 15, C11 20, F3 25, G6 20
- Scoring verbessern 45 • A2 10, A10 15, A11 20
- Doppelquote verbessern 45 • C5 10, C6 15, C9 20
- Checkouttraining 45 • F11 10, F4 15, F5 20
- Konstanz verbessern 45 • A12 20, G7 25
- Präzision verbessern 45 • B3 15, B6 15, B7 15
- Wettkampfvorbereitung 60 • I3 20, G5 15, G6 25
- Turniervorbereitung 90 • I3 20, G3 15, G8 25, G6 30
- Bullseye-Training 30 • E1 10, E5 10, E6 10
- Anfängertraining 30 • B1 15, B5 10, C5 5
- Wiedereinstieg 30 • I2 10, B3 10, A5 10
## Leistungstest und Anpassung
### Monatlicher MyDart Performance Test
Jeden Monat im Kalender anbieten. Unter gleichen Bedingungen sechs Abschnitte absolvieren. Reihenfolge und Aufgaben über alle Messungen beibehalten. Ergebnisse je Disziplin samt Veränderung zum vorherigen vollständigen Test getrennt ausweisen.
- 99 Darts Highscore
- 60 Darts auf T20
- Je drei Darts auf D1 bis D20
- 30 Darts auf Bull
- Zehn feste Checkoutwerte
- Fünf Durchgänge First 9

Vorschlag für die zehn Restwerte mit je sechs Darts: 32, 40, 50, 60, 64, 74, 81, 92, 100, 121. Bei Änderung der Testversion neue Vergleichsreihe anlegen.

### Automatische Schwierigkeitsanpassung
Die App verändert künftige Aufgaben automatisch. Feste Testbedingungen, gespeicherte Originalvorlagen, aktive Aufnahmen und historische Daten bleiben unverändert. Messwerte und Anlass jeder Empfehlung erklären. Bei fehlender belastbarer Grundlage das gewählte Startniveau beibehalten.

Vorschlag für einen ersten nachvollziehbaren Algorithmus: Pro Übung die letzten fünf vergleichbaren abgeschlossenen Einheiten mit explizitem Ziel betrachten. Bei vier oder fünf Zielerreichungen eine Stufe schwerer, bei null oder einer eine Stufe leichter, sonst beibehalten. Nach Änderung neue Stichprobe sammeln. Nur definierte Parameter ändern, etwa A12 um fünf Punkte innerhalb der zulässigen Grenzen. Ohne definierte Stufen keine Änderung.

### Abgrenzung
Die Routine I7 bewertet messbare Schwächen über 30 Tage. Der Wochenplan kombiniert diese Analyse mit persönlichen Zielen und verfügbarer Zeit. Der monatliche Test verändert seine Schwierigkeit nie. Die Person erhält keine Gesamtbewertung von 0 bis 100.
## Matches am selben Gerät
### Regeln
301 und 501, Solo, gegen Bot oder lokal mit insgesamt bis zu vier Personen. Hauptprofil und Gäste mit optional gespeicherten Namen. Gäste im Matchverlauf getrennt ausweisen. Keine Netzwerkpartien. Cricket bleibt Solo.

Single In oder Double In, immer Double Out. Bei Double In zählt ab dem ersten gültigen Doppel einschließlich seines Werts. Vorherige Darts zählen als geworfen. Bei Gesamtscore vor der Eröffnung zusätzlich „Doppel getroffen?“ erfassen und nur zählende Punkte eingeben. Eingabe gegen mögliche Eröffnungsfolgen prüfen. Bullseye gilt als Doppel.

First to X oder Best of X Legs. Best of erfordert ungerades X, Sieg bei (X+1)/2. Keine Sets. Gewinner des Ausbullens manuell festlegen, anschließend Anwurf je Leg zyklisch wechseln. Bei Solo entfällt das Ausbullen. Jeder Spieler startet jedes Leg mit vollem Rest.

### Bedienung
Gesamtscore für alle menschlichen Spieler. Checkoutzusätze gemäß UI_UX.md. Aktive Person und Anwurf deutlich markieren. Rest, Legs, Average, First 9, Darts, Checkoutquote und letzte drei Aufnahmen je Person. Finishhilfe und Konzentrationsmodus beachten. Bei vier Spielern muss der aktive Rest gleichzeitig mit der Eingabe sichtbar bleiben.

Revanche mit denselben Einstellungen oder gewechseltem Anwurf, Gegner- und Schwierigkeitswechsel, Statistik oder Übersicht. Spielverlauf jedes Legs dauerhaft speichern.

### Ghost-Modus
Gegen den eigenen 30-Tage-Average simulieren oder letzte, beste bzw. ausgewählte historische Partie mit ihren tatsächlichen Aufnahmen wiedergeben. Nur kompatible Startwerte und Regeln zulassen. Vorschlag: Rekordmatch nach höchstem Average wählen. Wenn der historische Spieler ein Leg verloren hat und Würfe fehlen, vorab kennzeichnen und nur den fehlenden Teil mit einem Bot in historischer Stärke ergänzen. Simulation sichtbar vom Original trennen.
## Dartbot und offene Entscheidungen
### Gegner
Zehn feste Stufen mit Ziel-Averages von 20 bis 110 in Zehnerschritten. Einsteiger, Anfänger, Gelegenheitsspieler, Hobbyspieler, Fortgeschritten, Vereinsspieler, Ligaspieler, Experte, Profi, Weltklasse. Zusätzlich eigene Gegner mit Name, Ziel-Average, Doppelquote, Triplequote, Konstanz und bevorzugtem Doppel und Triple. Adaptiver Bot orientiert sich am persönlichen Average ohne Aufschlag.

Intern jeden Dart simulieren, außen ausschließlich Aufnahmegesamtwert zeigen. Geschwindigkeit von sofortiger Anzeige bis frei wählbarem Zeitabstand. Benachbarte Segmente, verfehlte Doppel, Busts, passende Finishentscheidungen und natürliche Schwankungen berücksichtigen. Niemals Treffer nachträglich ändern, um einen Sieg zu erzwingen. Unvereinbare Wunschwerte als Näherung kennzeichnen.

### Prüfvermerke für die Umsetzung
Vorschläge im Dokument sind änderbare Ausgangswerte. Folgende Punkte vor dem jeweiligen Modul prüfen und Abweichungen protokollieren.
- F1 mit anpassbarem Start und Untergrenze 121. Vorschlag: Start 121–170, Checkpoint sichert den ausgecheckten Wert. Bei 170 bleiben, bis Zeit abläuft oder manuell beendet wird.
- H8 nutzt die bestätigte 57-Dart-Fassung. Offizielle Schwellen für Leistungsstufen sind offen. Keine erfundenen Einstufungen anzeigen.
- Bei Mehrspieler-Best-of ist die mathematische Mehrheit nicht in jedem Verlauf erreichbar. Vorschlag: Für drei oder vier Personen nur First to anbieten und die Einschränkung erklären.
- Ein Zeitlimit ohne Eingabe während des Werfens braucht ein eindeutiges Ende. Vorschlag: laufende Aufnahme beim Signal abschließen und erfassen. Keine neue starten.
- Für die lokale Sicherung gilt eine aufbewahrte Version. Die vor Wiederherstellung erzeugte Rettungskopie nur bis zur erfolgreichen Prüfung behalten.
