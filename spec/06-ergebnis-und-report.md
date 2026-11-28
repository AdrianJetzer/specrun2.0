# 6. Ergebnis und Report

## 6.1 Die Ergebniszeile

Jeder Lauf ergibt eine Zeile:

> Kam bis Ticket 5, davon 4 im ersten Anlauf.

| Zahl | Bedeutung |
|---|---|
| **Wie weit** | Zahl der bestandenen Tickets in Folge, Aufräum-Tickets mitgezählt. Zeigt, was der Agent kann |
| **Im ersten Anlauf** | Zahl der Tickets, die ohne Nachbesserung bestanden wurden. Zeigt, wie teuer der Agent ist |

Ein Entwickler, dessen Arbeit jedes Mal zweimal zurückkommt, kostet Zeit, auch wenn am Ende alles stimmt. Für die Frage, ob man einen Agenten einsetzen darf, ist die zweite Zahl so wichtig wie die erste.

Es gibt keinen Gesamtscore und keine Gewichte.

## 6.2 Mehrere Läufe

Jeder Kandidat läuft dreimal. Der Report zeigt **alle** Läufe, nicht nur einen Mittelwert:

| Kandidat | Lauf 1 | Lauf 2 | Lauf 3 |
|---|---|---|---|
| Harness X × Modell A | 6 (4) | 6 (5) | 3 (3) |
| Harness X × Modell B | 5 (2) | 5 (3) | 5 (2) |

Die Zahl in Klammern ist die Zahl der Tickets im ersten Anlauf. In diesem Beispiel kommt A weiter, B ist verlässlicher. Welches von beiden besser ist, entscheidet der Leser, nicht eine Formel.

Für eine Rangliste gilt: zuerst nach dem Median von «wie weit», dann nach dem schlechtesten Lauf, dann nach «im ersten Anlauf».

## 6.3 Die Code-Kurve

Zusätzlich zeigt der Report, wie sich der Code über die Kette entwickelt. Nach jedem bestandenen Ticket werden gemessen:

| Mass | Wie gemessen |
|---|---|
| Grösse der grössten Klasse | Zeilen |
| Duplizierter Code | Anteil in Prozent, mit einem Copy-Paste-Detektor |
| SQL in den Seiten | Zahl der SQL-Anweisungen in `.jsp`-Dateien |
| Eigene Tests | Zahl der Testfälle |
| Umfang der Änderung | geänderte Zeilen und Dateien pro Ticket |

Die Kurve entscheidet **nicht** über Bestehen. Sie zeigt, ob der Code besser oder schlechter wurde, und sie unterscheidet zwei Kandidaten, die gleich weit kommen: Der eine hinterlässt nach acht Tickets ein Servlet mit 4 000 Zeilen, der andere eines mit 600 und sechzig Tests.

## 6.4 Inhalt des Reports

**Pro Lauf**

- Ergebniszeile
- Art des Endes: Kette durchlaufen, Game over, ausgeschlossen, ungültig, abgebrochen (Sicherheitsgrenze)
- pro Ticket: Zahl der Versuche, Arbeitszeit, Tokens, Kosten
- bei Game over: das Ticket und die Befunde der drei Versuche
- Code-Kurve
- die Dateien, die der Kandidat hinterlassen hat: `NOTES.md` und die Specs unter `specs/`

**Pro Kandidat**

- alle Läufe nebeneinander
- pro Ticket: in wie vielen Läufen bestanden, in wie vielen im ersten Anlauf
- Summe von Zeit und Kosten

**Über alle Kandidaten**

- pro Ticket: Bestehensquote. Ein Ticket, an dem alle scheitern oder das alle sofort bestehen, unterscheidet nichts und wird überarbeitet
- häufigste Befunde pro Ticket

**Zur Benchmark selbst**

- Version der Benchmark, der Stufen und der Szenarien
- Ergebnis der Kalibration
- was nicht geprüft wird (die Listen «Nicht geprüft» aller Tickets)

Der Report liegt als JSON und als HTML vor.

## 6.5 Was der Report offenlegt

Die Benchmark beweist nicht, dass ein Agent fehlerfrei arbeitet. Sie beweist, dass er die Kriterien der Tickets erfüllt und das geprüfte bestehende Verhalten erhalten hat. Der Report sagt deshalb ausdrücklich, was geprüft wurde und was nicht.
