# Spielkatalog · 66 IDs
## A · Scoring
Die Buchstaben und Lücken in der Nummerierung entsprechen der Auswahl. Eine Aufnahme umfasst bis zu drei Darts. Angaben gelten als Voreinstellungen. Für Übungen ohne festgelegte Länge oder Ende gilt als Vorschlag 33 Aufnahmen, bei Zielen bis zur Erfüllung. Für fehlende Zielvorgaben zunächst Auswahl beim Start verlangen. Jede Eingabe erfolgt nach der Aufnahme.

### A2 · 100 Darts
100 Darts, zuletzt ein einzelner Dart. Jeder Treffer im Zahlensegment bringt einen Punkt unabhängig vom Ring. Eingabe Treffer, linker Nachbar, rechter Nachbar oder sonstiger Fehlwurf. Bei 20 sind 5 und 1 die Nachbarn. Für andere Zahlen Nachbarn aus der Boardreihenfolge bestimmen. Vergleich mit Durchschnitt und Rekord, Verlauf, Dauer und Fehlerverteilung. Ziele 1–20 frei wählbar, Voreinstellung 20. Kein realer Score aus binären Treffern.

Bis Version 0.4.2 standen 19 (A3) und 18 (A4) als eigene IDs mit sonst identischer Regel hier, wie bei den analogen Einzel-Übungen C4, D3 und E1 (je nur eine ID je Ring). Nach Issue #9 zu einem Eintrag zusammengelegt: eine Kachel, Zielzahl wird beim Start gewählt.
### A5 · Highscore
33 Aufnahmen, 99 Darts. Vorab Gesamtscore oder Einzeldarts wählen. Höchste Summe gewinnt. Jede Aufnahme genau einer Scoreklasse zuordnen.
### A6 · 3001 Scoring
Von 3001 exakt auf null. Wahl Single Out oder Double Out, regulärer Bust. Gesamtscore eingeben, beim Finish tatsächliche Dartanzahl abfragen. Weniger Darts sind besser.
### A10 · Scoring Switch
20, 19, 18. Blockaden wie D5 vorab generieren. Nur realer Wert im vorgegebenen Segment zählt. Pro Dart Ring oder Miss erfassen.
### A11 · First 9
Zehn Mal 501 starten, nach neun Darts zurücksetzen. Gesamtscore je Aufnahme, Rest, Summe, First 9, bester Durchgang, Rekord und Durchschnitt. Erste, zweite und dritte Aufnahmen getrennt vergleichen.
### A12 · Konstanz
30 Aufnahmen. Start 50, 60, 80 oder 100, optional am Average. Nach je fünf Erfolgen in Folge +5, bei Fehlschlag −5 bis mindestens 40 und Serie auf null. Längste Serie zählt. Vorschlag: Obergrenze 180.
## B · Singles und Präzision
### B1 · Around the Clock
Von 1 bis 20 aufsteigend, anschließend 25 oder 50. Alle Ringe einer Zahl zählen. Nach mindestens einem Treffer erst mit der nächsten Aufnahme weiterschalten. Bis zum Abschluss spielen, Darts zählen.
### B3 · Big Singles
Nur großes Single zwischen Triple- und Doppelring. Von 1 bis 20 je drei Treffer sammeln. Treffer oder Miss. Vorschlag: Wechsel zur nächsten Aufnahme.
### B5 · Single Challenge
99 Darts auf eine ausgewählte Zahl. Beide Singleflächen gültig. Wahl zwischen möglichst vielen Treffern, Zielquote und Rekordjagd.
### B6 · Switch Training
Vor jeder Aufnahme drei wechselnde Ziele aus 1–20 oder eigener Auswahl anzeigen. Pro richtigem Segment S = 1, D = 2, T = 3, sonst 0. Bei nur einem verfügbaren Ziel zweiten Wert verlangen.
### B7 · Grouping
33 Aufnahmen. Wahlweise dreimal dieselbe Zahl, dreimal exakt dieselbe Fläche oder der erste Dart definiert das Ziel für beide folgenden. Für exakt gleiche Fläche kleines und großes Single unterscheiden. Anzahl erfüllter Aufnahmen messen. Vorschlag: Erster Miss ergibt keine erfolgreiche Gruppe. Ohne Positionsdaten keine Abstände ausweisen.
### B8 · Schwächste Singles
Letzte 30 Tage. Fünf schwächste Zahlen ab je 30 gezielten Würfen. Gleichmäßig trainieren. Nur Würfe mit erkennbarer Single-Aufgabe berücksichtigen. Gleiche Stichprobenregel wie C6 bei Datenmangel.
### B9 · Number Master
1–20 und Bull. Zehn Treffer netto je Ziel. Treffer +1, Miss −1, negative Zähler erlaubt. Vorschlag: ganzes Segment bzw. beide Bullflächen, mit zehn Punkten Ziel abschließen und beim nächsten Besuch wechseln. Innerhalb der Aufnahme Reihenfolge erfassen.
### B10 · Perfect Round
15 Minuten. Drei zufällige Ziele vorab anzeigen. Alle drei in exakter Reihenfolge treffen. Bei Fehler dieselbe Kombination wiederholen, bei Erfolg neue ziehen. Perfekte Aufnahmen zählen.
## C · Doppeltraining
### C1 · Bob’s 27
27 Startpunkte. D1–D20, dann 50. Je drei Darts, Tasten 0–3 Treffer. Bei Treffern deren Anzahl mal Doppelwert addieren. Bei null Treffern einmal Doppelwert abziehen. Erst unter null ausscheiden. Endwert, Höchststand, Ausscheidensfeld, Gesamt- und Feldquote, Null- und Dreiertreffer, Rekord und Verlauf.
### C2 · Around the Clock Doubles
D20 abwärts bis D1, dann 50. Mindestens ein Treffer pro Ziel. Wechsel nach kompletter Aufnahme. Nach 15 erfolglosen Darts Feld als verfehlt markieren und weitergehen.
### C4 · 100 Darts at Double
D20 voreingestellt, alle Doppel wählbar, D18 und D15 leicht erreichbar. Eingabe Treffer, innen, außen, links, rechts oder sonstiger Miss. Trefferzahl und Quote, längste Treffer- und Fehlserie, Fehlerverteilung, Quote je Drittel, Durchschnitt, Rekord und Aufnahmen mit 0–3 Treffern. Letzte Teilaufnahme gesondert kennzeichnen.
### C5 · Lieblingsdoppel
Eigene Liste in fester Reihenfolge, je drei Darts. Trefferzahl und Quote je Doppel.
### C6 · Schwächste Doppel
Fünf niedrigste Trefferquoten über 30 Tage aus Doppel- und Checkouttraining. Nur bekannte Zielversuche ab 30 pro Feld, keine Matches. Bei weniger Feldern nur qualifizierte verwenden, gleichmäßig verteilen. Bei leerer Liste Grund und freies Doppeltraining anbieten.
### C7 · Doubles Lock
D1–D20 und 50. Je drei Treffer über beliebig viele Aufnahmen sammeln. Vorschlag: nach Aufnahme wechseln, Dartbedarf je Ziel speichern.
### C9 · Doppelketten
15 Durchgänge, etwa 40, 36, 32, 28, 24 oder 16 Rest. Tatsächliche Treffer nacherfassen und Rest neu berechnen. Bei 32 und S7 bleiben 25. Nach Finish alle übrigen Darts auf Bull, separat und in Bullstatistik zählen. Eigene Ketten optional. Vorschlag: ein Durchgang bis zum Finish, Bust setzt nur Aufnahme zurück.
### C10 · 3 Darts Doubles
D1–D20 und 50, je drei Darts. Nur statistische Auswertung.
### C11 · Double Pressure
Mindestens ein Treffer bringt eine Stufe weiter, sonst eine zurück bis Start. Ende bei Erfolg oder 99 Darts. D20/16/10 oder D20/16/12/10/8, zehn verschiedene, alle 20 oder eigene Folge.
## D · Tripletraining
### D1 · Around the Clock Triples
T1 bis T20, nach mindestens einem Treffer zur nächsten Aufnahme wechseln. Nach 15 erfolglosen Darts Feld als verfehlt markieren und fortfahren.
### D3 · 100 Darts at Triple
T20 voreingestellt, alle Triple wählbar. Treffer, kleines Single innen, großes Single außen, Doppel, linker und rechter Nachbar oder sonstiger Miss. Statistik analog C4, zusätzlich Verhältnis Triple zu Singles, Innen-/Außenverteilung, Quote je zehn Würfe. Tatsächliche Summe nur bei vollständig bekannten Punkten.
### D4 · Power Scoring
T20, T19, T18 im Zyklus. Neun Darts je Block, 108 insgesamt. Vier Blöcke und damit 36 Darts je Ziel. Jeder korrekte Tripletreffer gibt einen Punkt.
### D5 · Triple Switch
T20, T19, T18. Vor jeder Aufnahme alle drei Ziele festlegen und anzeigen. Ein Punkt je passendem Tripletreffer. Simulierte Blockade mit 33 % Wahrscheinlichkeit. Vorschlag zur Auslegung für A10 und D5: zufälliges Startfeld, je 33 % Wechselchance vor dem zweiten und dritten Dart. Bei Wechsel anderes freies Feld wählen. Zielsequenz bei Rücknahme oder Neustart erhalten.
### D6 · Schwächste Triple
T20 bis einschließlich T10. Fünf niedrigste Quoten der letzten 30 Tage mit mindestens 30 gezielten Würfen je Feld. Triple-, Scoring- und Checkouttraining bei bekanntem Ziel und Ergebnis. Gleichmäßig verteilen, bei Datenmangel wie C6.
### D7 · Triple Lock
T20 abwärts bis T10. Fünf korrekte Treffer je Triple sammeln. Erst nach abgeschlossener Aufnahme wechseln. Benötigte Darts und Quote je Feld anzeigen.
### D8 · Triple Challenge
99 Darts. Jedes Triple von T10 bis T20 einschließlich zählt einen Punkt. Optionale Ziele für Trefferanzahl, Quote, Aufnahmen mit zwei Tripletreffern oder Rekord.
## E · Bulltraining
### E1 · 100 Darts at Bull
100 Darts. Pro Dart Miss, 25 oder 50 erfassen. Miss gibt 0, Single Bull 1 und Bullseye 2 Trainingspunkte. Zusätzlich tatsächliche Bullpunkte 0/25/50 getrennt führen.

Anzahl und Quoten für 25 und 50 separat und gemeinsam, Gesamtpunkte, reale Bullpunkte je Aufnahme, längste gemischte Serie, längste reine 50er-Serie, drei Bulltreffer pro Aufnahme, 150er, Rekord, Durchschnittsvergleich und Verlauf. Eine 150 ist auch eine Aufnahme mit drei Bulltreffern.
### E4 · Bull Streak
60 Darts, zehn einstellbare Leben. 25 und 50 verlängern die Serie gleichwertig. Jeder Miss kostet ein Leben und beendet die Serie. Bei null Leben sofort beenden. Reihenfolge der Darts nach der Aufnahme erfassen und Folgewürfe nach Spielende ignorieren.
### E5 · Bull Scoring
60 Darts. Anzahl der 25er und 50er pro Aufnahme erfassen, übrige Würfe sind Miss. Summe der Trefferzahlen darf die Zahl geworfener Darts nicht überschreiten. Ergebnis 25 × einfache plus 50 × doppelte Bulltreffer. Optionales Zielspiel bis mindestens 500 Punkte, Überschreiten erlaubt.
### E6 · Bull Switch
33 Aufnahmen, alle drei Ziele vorab sichtbar. 20/Bull/20, 19/Bull/19, 18/Bull/18, Bull/20/Bull, Bull/19/Bull, Triple/Triple/Bull, Triple/Bull/Double, Zufall und eigene Kombinationen. Beide Bullflächen gültig. Für Zahlen zählt das ganze Segment. Vorschlag: Bei ausdrücklich als Triple oder Double definierten Aufgaben gilt der verlangte Ring. Ausschließlich statistisch auswerten.

### Erfassung
Für echte Serien ist eine geordnete Folge nötig. Bei E5 liefert die bloße Trefferanzahl keine Reihenfolge. Keine rekonstruierten Serien aus diesen Daten bilden.
## F · Gemeinsame Checkoutregeln
### Gültigkeit
Double Out einschließlich 50. Von jedem Dart dessen Wert abziehen. Bei Überwurf, Rest 1 oder null ohne gültiges Schlussdoppel sofort Bust, Anfangsrest der Aufnahme wiederherstellen. Mit begrenztem Dartbudget endet die Aufnahme beim Bust. Vorschlag: Restplätze dieses Besuchs verfallen. Tatsächliche Würfe separat erfassen. A6 erlaubt zusätzlich Single Out, dort ist Rest 1 gültig.

### Routensuche
Zulässige Treffer S1–20, D1–20, T1–20, 25 und 50. Für Validierung auch Miss. Alle legalen Wege bis zur verfügbaren Dartzahl berücksichtigen. Für Finishvorschläge nur echte Trefferfolgen ohne künstliche Miss-Darts bilden. Jeder Präfix muss legal sein. Erreichbarkeit mit höchstens N Darts rekursiv prüfen, längere Budgets über Rest und Dartzahl zwischenspeichern.

D20, D18, D15 und jedes weitere Doppel einschließlich 50 sind für Mehrfachauswahl verfügbar. Status bevorzugt, neutral, vermeiden. Keine persönliche Triplepräferenz. Klassische sinnvolle Wege und Doppelwünsche kombinieren. Bull als Finish nur ohne gleich kurze andere Lösung. Ein guter Weg lässt auch beim entsprechenden Single möglichst einen Checkout offen.

### Anzeige
Ab 301 abwärts Stellwege anbieten, bei nicht auscheckbaren Dreidartwerten 169, 168, 166, 165, 163, 162 und 159 auf ein gutes nächstes Finish stellen. Von 41 bis 170 bei möglichem Finish Hauptweg und eine gültige Alternative in Kurzform, soweit vorhanden. Dazu Folgeweg bei entsprechendem Single und abrufbare Begründung. Bei höchstens 40 Rest keine Live-Empfehlungen. Je Übung abschaltbar.

Bei zwei sinnvollen Wegen langfristig 70 % bevorzugt und 30 % Alternative als Hauptweg wählen, etwa bei 74 T14/D16 oder T18/D10. Pro Aufnahme stabil halten. Vorschlag: Strategien Standard und Training zuerst, Sicher und Offensiv optional. Im Training sinnvolle Alternativen variieren.

### Eingabe
Neuen Rest und Doppelversuche nach jeder relevanten Aufnahme erfassen. Bei Erfolg zusätzlich benötigte Darts und Abschlussdoppel. Separate Bust-Taste. Für genaue Feldstatistik nur bestätigte Zielangaben verwenden. Keine Vorschläge als tatsächliche Würfe buchen.
## F · 121, 170 und Catch 40
### F1 · 121 Checkout
Start 121, einstellbar. Zeitlimit oder unbegrenzt. Dartbudget nach Schwierigkeit. Alle Stufen müssen auch Bogey Numbers ermöglichen.

Erfolg mit 1–3 Darts erhöht den nächsten Start um 3, mit 4–6 um 2, mit 7–9 um 1. Misserfolg senkt um 1, nie unter 121 oder den letzten Checkpoint. Checkout innerhalb dreier Darts sichert einen Checkpoint. Bogey Numbers regulär spielen. Vorschlag: Budget immer mindestens vier, höchstens neun, etwa 9/8/6. Bei 170 deckeln.

Höchster erreichter und ausgecheckter Startwert, schnellster Aufstieg 121–170, längste Erfolgsserie, geringster Dartbedarf und höchste Checkoutquote speichern.
### F2 · 170 Checkout
Zehn Starts bei 170, höchstens neun Darts je Durchgang. Wenige Darts sind besser. Nach neun ohne Finish gescheitert, nächster Durchgang erneut 170. Keine zusätzliche Punktewertung.

Big Fish, zweimal T20 mit anschließend verfehltem Bullseye, Bullquote bei konkreter 170er-Chance und Durchgänge bis zum ersten Big Fish ausweisen. Bei unklarer erster Aufnahme gezielt nach T20/T20 und Bullversuch fragen. Die Restzahl allein genügt nicht.
### F3 · Catch 40
Genau 40 Durchgänge von 61 bis 100 aufsteigend. Sechs Darts pro Restwert, unabhängig vom Ergebnis zur nächsten Zahl. Checkout mit zwei Darts 3 Punkte, mit drei 2, mit vier bis sechs 1, Fehlschlag 0. 99 ist mit zwei Darts unmöglich. Deshalb sind in dieser Variante maximal 119 Punkte erreichbar.

Gesamtwert, Mittel pro Finishaufgabe, Verteilung 0–3, erfolgreiche und gescheiterte Werte, Rekord, Vergleich zur letzten Einheit und beschriftete farbige Übersicht aller 40 Werte. Sofortige Wiederholung der Fehlschläge anbieten. Das Ursprungsergebnis bleibt unverändert.
## F · Finishvarianten und Lernhilfen
### F4 · 2-Dart-Finishes
20 zufällige lösbare Werte aus 41–110. Höchstens zwei Darts. 110 über T20/50 zulässig, 105 und 99 ausgeschlossen. Nächster Wert nach Misserfolg, optional am Ende wiederholen.
### F5 · 3-Dart-Finishes
Analog F4, 41–170 und höchstens drei Darts. Nur lösbare Aufgaben. Kürzere legale Lösungen akzeptieren.
### F8 · Random Checkout
20 zufällige Aufgaben aus 61–170, neun Darts. Bereich und Budget einstellbar, nur lösbare Werte ziehen.
### F9 · Checkout Ladder
20 Durchgänge, Start 61. Sechs Darts, bei Erfolg +5, sonst −1. Auf 2–170 begrenzen.
### F11 · Mid Finishes
20 zufällige Werte 41–80, sechs Darts. Gescheiterte am Ende zur Wiederholung anbieten.
### F14 · Lieblingsfinishes
Benannte Listen mit beliebigen gültigen Restwerten, feste oder zufällige Reihenfolge. 20 Durchgänge, je sechs Darts.
### F15 · Problemfinishes
Die fünf schwächsten Restwerte in 30 Tagen ab zehn Versuchen je Wert. Gleichmäßig auf 20 Durchgänge verteilen, sechs Darts. Bei Datenmangel wie C6.
### F16 · Setup Training
Aus 121–170 bevorzugtes Doppel stellen, aus 171–230 lösbares Finish vorbereiten, Bogeys vermeiden, konkretes Doppel stellen oder letzten Dart optimieren. Nur erreichbare Aufgaben. Erfolg am tatsächlichen Rest prüfen.
### F17 · Checkout-Rechner
Rest und 1–3 Darts eingeben. Haupt- und Alternativwege, Lieblingsdoppel, Erklärung, Single-Fehlwurf und Stellwege. Vorschlag: ausdrücklich gestarteter Rechner löst auch unter 41, Live-Hilfe bleibt aus.
### F18 · Checkout-Quiz
20 Aufgaben, drei Niveaus, optional Zeitdruck. Eine von drei Antworten, eigene Route, Rest berechnen, Lösbarkeit oder Stellweg wählen. Gleichwertige legale Antworten anerkennen. Fehler erklären und wiederholen. Theorie getrennt ohne geworfene Darts erfassen.
## G · Konzentration und Druck
G1 und G3 bieten Singles, Doubles, Triples, Bull, Mindestscore und Checkout. Vorschlag: freie Zielauswahl je Kategorie, Standard 50 als Mindestscore. Ergebnisse nur innerhalb derselben Variante vergleichen. Bei G2 und allen anderen Zeitspielen pausiert die Uhr bei der Eingabe. Nur der letzte Zehn-Sekunden-Countdown ist hörbar.

### G1 · Sudden Death
Drei Darts je zufälliger Aufgabe. Mindestens ein korrekter Treffer bzw. Zielscore oder Checkout erforderlich. Erster erfolgloser Besuch beendet das Spiel. Rekord in überstandenen Aufnahmen.
### G2 · Beat the Clock
Fünf Minuten. Scoring summiert Punkte, Singles/Doubles/Triples zählen getroffene Ziele, Checkout erfolgreiche Finishes und Bull gültige Bulltreffer.
### G3 · Survival
Zehn Leben, drei Darts je Aufgabe. Misserfolg kostet ein Leben, bei null Ende. Nach fünf erfolgreichen Aufgaben steigen Schwierigkeit und Leben um eins. Besondere Leistung bringt zusätzliches Leben. Vorschlag: drei gültige Treffer oder bei Checkout ein Finish mit dem ersten Dart. Fünferblöcke kumulativ zählen.
### G4 · Beat Yourself
Letzte Einheit, Rekord, Mittel über 7 oder 30 Tage, Gesamtmittel oder manuell gewählte Einheit. Identische Regeln und Messgröße. Bei Dartbedarf ist weniger besser, bei Punkten mehr.
### G5 · Matchdart Training
20 Situationen. Ein, zwei oder drei Darts auf ein Doppel, drei auf ein Finish bei Gegner auf Doppel oder entscheidendes Leg. Tatsächliche Chancen und Erfolge erfassen.
### G6 · Pressure Checkout
Zehn Duelle, eigener Start zufällig 41–170. Bot mit eigenem Rest und wählbarer Stärke nach jeder eigenen Aufnahme. Erster gültiger Checkout gewinnt. Bot kann verfehlen und überwerfen.
### G7 · Consistency Challenge
33 Aufnahmen. Zielwert ±10 einschließlich Grenzen. Bei 60 sind 50–70 erfolgreich, auch 71 ist außerhalb. Anteil im Zielbereich und Streuung ausweisen.
### G8 · Comeback Challenge
Zehn Duelle. Eigener Rest 301 gegen 251, 201, 151, 101, 61 oder 40 je Stufe. Beide Restwerte, Anwurf und Stärke veränderbar. Aufholsiege separat zählen.
## H · Klassische Spiele
### H1 · Shanghai
1–20 je drei Darts. Punkte nur der Zielzahl. S, D und T in beliebiger Reihenfolge als Shanghai zählen und weiterspielen. Kein Bonus.
### H2 · Solo Cricket
20–15 und Bull schließen. Pro Feld drei Markierungen, S/D/T bringen 1/2/3, 25/50 bringen 1/2. Überzählige verfallen. Wenigste Darts bis zum letzten geschlossenen Feld.
### H4 · Bermuda Triangle
Je drei Darts auf 12, 13, 14, beliebiges Doppel, 15, 16, 17, beliebiges Triple, 18, 19, 20, 25 und 50. Gültige echte Punkte addieren. Bei kompletter Nullrunde bisherigen Stand halbieren und abrunden.
### H6 · Golf
9 oder 18 Löcher in Zahlenfolge. Ein bis drei Darts, freiwillig aufhören, nur letzter zählt. D/T/kleines S/großes S/Miss ergeben 1/2/3/4/5 Strafpunkte. Geringste Summe gewinnt. Zahl geworfener Darts nachmelden.
### H8 · JDC Challenge
Je drei auf 10–15, je einer auf D1–D20 und 50, je drei auf 15–20. Die 15 kommt zweimal vor. 57 Darts. Bei Shanghai echte Punkte der Zielzahl plus 100 für S+D+T innerhalb einer Aufnahme. Doppel je 50, getroffenes Bullseye 100 inklusive Bonus. Abschnittswerte, Gesamt, Verlauf und Rekord. Leistungsstufen erst nach belegten Schwellen aktivieren.

Regelgrundlage für diese Fassung: https://www.godartspro.com/app/jdc-practice-routine/ . Die ältere Anleitung https://www.godartspro.com/use-jdc-challenge-application/ führt 16–20. Maßgeblich ist hier die gewählte Variante 15–20.
### H10 · 51–100
Sechs Darts je Wert. Erfolg +1, sonst gleichen Wert wiederholen. Nach Erfolg bei 100 Ende. Tagesübergreifend fortsetzbar. Wurfzahl und Versuche je Wert, Dauer, schwierigste Werte und Rekord.
### H12 · Round the Board
1–20 mit je S, D, T. Am Ende 25 und 50. Maximal 15 Darts je Zahl. Dann automatisch weiter, fehlende Felder markieren. Vorschlag: über Aufnahmen in vorgegebener Reihenfolge sammeln.
## I · Warm-up und Schwächenanalyse
### I2 · Standard Warm-up
Zehn aktive Minuten. Zwei Minuten frei einwerfen, zwei auf 20, zwei Wechsel zwischen 20/19/18, zwei Lieblingsdoppel, eine Bull und eine kurze Checkouts. Nächsten Abschnitt manuell beginnen.
### I3 · Match Warm-up
20 Minuten. Drei frei, vier Scoring, drei Triple Switch, vier Lieblingsdoppel, zwei Bull und vier Checkout 41–80. Zum Abschnittsende visueller Hinweis, kein zusätzlicher Ton.
### I5 · Individuelles Warm-up
Übungen hinzufügen, entfernen und sortieren. Pro Übung Dauer oder Dartanzahl. Beliebig viele benannte Programme speichern, bearbeiten, duplizieren und favorisieren.
### I7 · Schwächenanalyse
30 Tage auswerten, 15/30/60 Minuten oder eigene Dauer. 50 % größte Schwäche, 30 % zweitgrößte, 20 % allgemeines Training. Vorschlag: Abweichung vom persönlichen Ziel je Disziplin vergleichen, ohne Ziel vergleichbare historische Quote heranziehen. Keine Rangfolge aus fachfremden Rohwerten bilden.

Vor Start konkrete Gründe, Stichprobengrößen und Übungsdauer zeigen. Fehlende belastbare Bereiche durch allgemeines Training ersetzen und dies benennen. Beispiel bei 30 Minuten mit zwei messbaren Schwächen: 15, 9 und 6 Minuten.

### Gemeinsame Regeln
Manueller Wechsel. Tatsächlich aufgezeichnete Leistungen fließen vollständig in passende Statistiken ein. Freies Werfen ohne Punkte liefert keinen Average. Vorschlag: Wurfanzahl bei reinem Einwerfen freiwillig nachtragen. Fehlende Dartanzahl offenlassen. Bei zusammengesetzten Plänen nur die einzelnen Übungsdaten summieren, damit die übergeordnete Einheit nichts verdoppelt.
