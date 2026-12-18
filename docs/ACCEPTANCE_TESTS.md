# Abnahme und Testdaten
## Regeltests
Diese Fälle beschreiben erwartetes Verhalten für die spätere App. Sie sind kein Testprotokoll einer vorhandenen APK.
- T01 • Zwei Darts, 41–110. Genau 99, 102, 103, 105, 106, 108 und 109 ausschließen. 110 über T20/50 zulassen.
- T02 • Drei Darts, 2–170. Genau 159, 162, 163, 165, 166, 168 und 169 ausschließen. Neun-Dart-Aufgaben dürfen sie enthalten.
- T03 • Gesamtscore 163 und 179 mit drei Darts ablehnen. 171, 174, 177 nur in 170+, 180 nur in 180. 110 mit einem Dart ablehnen.
- T04 • Bei 40 Double Out ist D20 Erfolg. S20/S20, S20/S19 oder T20 führen jeweils zum Bust mit 40 Rest. A6 Single Out lässt S20/S20 zu.
- T05 • Bei 74 T14/D16 und T18/D10 zulassen. Fest vorgegebene Zufallswerte prüfen beide Zweige der 70/30-Auswahl. Nach Wiederaufnahme dieselbe Empfehlung. Bei 40 keine Live-Hilfe.
- T06 • Catch 40 von 61 bis 100. Alle außer 99 in zwei Darts, 99 in drei, ergibt 119. Wiederholung ändert diesen Wert nicht.
- T07 • Bob’s 27 mit 2/1/0/3/0 Treffern auf D1–D5 ergibt 43. Bei 0 weiterspielen, bei −1 Schluss.
- T08 • A12 ab 60 bei fünf Fehlversuchen 55, 50, 45, 40, 40. Nach fünf Erfolgen 45. G7 bei 60 akzeptiert 50 und 70, lehnt 49 und 71 ab.
- T09 • B9 startet mit zwei Miss bei −2. C2/D1 spätestens nach 15 erfolglosen Darts weiter. D4 genau zwölf Neunerblöcke mit je 36 Darts auf T20, T19 und T18.
- T10 • E4 letztes Leben und Miss beendet sofort. E5 zwei 25er und eine 50 geben 100, vier Treffer in drei Würfen abweisen.
- T11 • C9 bei 32, S16/D8/50. Checkout nach zwei, nur der dritte Dart zusätzlich in der Bullstatistik. Bei S7 als Erstwurf bleiben 25.
- T12 • H8 genau 57 Darts. S10/D10/T10 ergibt 160. H1 gleiche Aufnahme nur 60 und ein Shanghai.
## Bedienung, Statistik und Betrieb
- T13 • Frische Installation im Flugmodus. Profil anlegen, Sprache und Händigkeit wechseln. App ohne Konto nutzen. Auf Telefon und Tablet bleiben alle Hauptaktionen erreichbar.
- T14 • D5 drei Ziele vorab. T20, S5, S19 ergeben bei allgemeiner Einzeldarteingabe 84. S5 direkt durch S20 ersetzen ergibt 99. Nur eine Aufnahme speichern. Rücknahme stellt Ausgangsstand wieder her.
- T15 • Zeitspiel mit 20 Sekunden Wurfzeit und 12 Sekunden Eingabe belastet nur 20 Sekunden. Hintergrund und Anruf pausieren. Nur letzter Zehn-Sekunden-Countdown hörbar.
- T16 • Prozess nach bestätigter Aufnahme und zwei unbestätigten Darts beenden. Letzter bestätigter Stand wiederhergestellt. Nur fortsetzen oder speichern und beenden. Keine Doppeleinträge, kein Spielrekord aus Teilabschluss.
- T17 • 60 Punkte in drei und 180 in sechs Darts ergeben zusammen 80 Average. Gesamtscore 60 erzeugt keine Segmenttreffer. Unbekannte Quote bleibt leer.
- T18 • 29 gezielte D16-Versuche reichen für C6 nicht, 30 reichen. Neun Versuche für F15 reichen nicht, zehn reichen. Warm-up genau einmal berücksichtigen.
- T19 • Best of 5 endet beim dritten gewonnenen Leg. Anwurf rotiert nach Ausbullen. Bei Double In S20/D16/S20 zählen 52. Gastdaten nicht ins Hauptprofil übernehmen.
- T20 • Bot erhält nur legale Scores, kann überwerfen und zeigt nur die Summe. Ghost spielt bekannte Aufnahmen unverändert ab. Nicht kompatible Historie ausschließen.
- T21 • Plan bei zu wenig Zeit kürzen, indem eine weniger wichtige Übung entfällt. Verpassten Termin einmal verschieben. Monatlicher Test bleibt trotz Niveauänderung identisch.
- T22 • Zwei abgeschlossene Einheiten erzeugen genau eine aktuelle Sicherung. Schreibabbruch lässt letzte gültige Kopie bestehen. Beschädigte Sicherung vor Überschreiben ablehnen.
- T23 • Sicherung auf zweitem Gerät importieren. Profil, Pläne, Sprache und Stichprobe historischer Ergebnisse vergleichen. Signiertes Update erhält alle Daten.
- T24 • Alle 68 IDs einmalig im Katalog, je ein erfolgreicher und ein ungünstiger Verlauf pro ID als automatisierter Fall. Randwerte für Dartzahl, Undo, Ende und Neustart prüfen. Keine echten Nutzerdaten für Testfixtures.
