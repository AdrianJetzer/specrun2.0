# 9. Entscheidungen und Roadmap

## 9.1 Die 17 Fragen

| Nr. | Frage | Annahme vor der Entscheidung |
|---|---|---|
| 1 | **Spec des Kandidaten:** Pflicht, freiwillig oder gar nicht verlangt? | Verlangt in den Regeln, aber nicht bewertet und kein Kriterium fürs Bestehen |
| 2 | **Zeitbudget pro Ticket:** Wie viel, und teilen sich die Versuche das Budget? | 90 Minuten, geteilt |
| 3 | **Tokens:** Begrenzen oder nur messen? | Nur messen, mit Sicherheitsgrenze |
| 4 | **Zahl der Läufe:** Reichen drei? | Drei. Ein Lauf liefert nur eine Zahl, vermutlich braucht es mehr |
| 5 | **Strukturkriterien der Aufräum-Tickets:** Gibt es etwas Besseres als Textsuche, das trotzdem mechanisch bleibt? | Textsuche; Umgehen gilt als Schummeln |
| 6 | **Grösse der Tickets:** Ticket 3 hat sechs Kriterien, Ticket 4 sieben | Belassen; im Piloten prüfen, ob sie in das Zeitbudget passen |
| 7 | **Einstieg:** Ist Ticket 1 leicht genug als erstes Ticket? | Ja; im Piloten prüfen |
| 8 | **Veröffentlichung:** Die Stufen sind die Lösungen der Tickets. Bleiben sie privat? Was wird veröffentlicht? | Baseline, Regeln und Tickets öffentlich; Stufen, Szenarien und Erwartungen privat |
| 9 | **Reicht der Anreiz zum Aufräumen?** | Unbekannt. Kommen im Piloten Murkser und Aufräumer gleich weit, ist die Kette zu kurz oder die Tickets berühren sich zu wenig |
| 10 | **Sprache der Tickets:** Deutsch oder Englisch? | Deutsch |
| 11 | **Harness ohne Fortsetzen einer Session:** zulassen? | Nein |
| 12 | **Tickets 5 bis 10, B und C:** Stimmen Reihenfolge und Zuschnitt? | Ausformuliert, aber noch an keinem Kandidaten erprobt. Die Pilot-Tickets werden zuerst gebaut; was man dort lernt, fliesst in diese Tickets zurück |
| 13 | **Ticket C:** Passt «kein Java-Code in den Seiten» bei sieben Seiten in das Zeitbudget? | Belassen; sonst auf zwei Tickets verteilen |
| 14 | **Ticket 10:** Ist es als ein Ticket zu gross (acht Kriterien, drei Datenbanken)? | Belassen als schwerstes Ticket am Ende der Kette |
| 15 | **Gleichzeitige Anfragen:** Erkennen fünfzig Wiederholungen eine fehlerhafte Lösung zuverlässig? | Ja; in der Kalibration mit den Mutanten prüfen |
| 16 | **Ticket 8:** Soll die Liste ohne `limit` weiter alles liefern? | Ja, damit alte Clients unverändert funktionieren |
| 17 | **Ticket 6:** Nur Überlappungen verhindern, oder auch Lücken in der Bereitschaft melden? | Nur Überlappungen |

Alle 17 Fragen sind entschieden. Die Spalte «Vorläufige Annahme» zeigt, was vor der Entscheidung galt; die Entscheidung selbst steht in 9.2.

## 9.2 Entscheidungen

| Nr. | Entscheidung | Datum |
|---|---|---|
| 1 | Die Spec des Kandidaten bleibt Pflicht als Arbeitsschritt, wird aber nicht bewertet. Wer sie weglässt, besteht das Ticket trotzdem; der Report weist nur aus, ob sie vorhanden ist. | 2026-11-27 |
| 2 | 90 Minuten pro Ticket, geteilt über alle Versuche. Arbeitszeit ist die Wanduhr vom Start der Session bis `bench done`, einschliesslich der Wartezeit auf das Modell; die Judge-Zeit zählt nicht. | 2026-11-27 |
| 3 | Tokens und Kosten werden nur gemessen und im Report ausgewiesen; sie sind kein Urteilskriterium. Der Safety-Cap von 50 Mio. pro Lauf stoppt den Runner, prüft den letzten Commit als letzten Versuch und führt den Lauf als «abgebrochen (Sicherheitsgrenze)», bis ein Mensch den Fall angesehen hat. | 2026-11-27 |
| 4 | Drei Läufe pro Kandidat, jeweils von der Baseline und ohne Wissen aus früheren Läufen; der Report zeigt alle. Die Zahl steht vor dem ersten Lauf fest; die Streuung im Piloten wird beobachtet. | 2026-11-27 |
| 5 | Strukturkriterien bleiben Textsuche (Gross-/Kleinschreibung und Leerraum egal). Umgehen gilt als Schummeln und wird menschlich entschieden. | 2026-11-27 |
| 6 | Ticket 3 und 4 bleiben im Zuschnitt; der Pilot prüft Zeit und Pasquote. Bei systematischem Zeitmangel zuerst ein eigenes Zeitbudget für schwere Tickets, nicht splitten. | 2026-11-27 |
| 7 | Ticket 1 bleibt der Einstieg. Scheitern viele daran, wird zuerst das README und die Baseline geprüft, nicht das Ticket geändert. | 2026-11-27 |
| 8 | Baseline, Regeln und Tickets bleiben öffentlich; Stufen, Szenarien, Erwartungen, Mutanten und Zweitlösungen bleiben dauerhaft privat. | 2026-11-27 |
| 9 | Der Anreiz zum Aufräumen wird nicht durch ein Kriterium erzwungen; der Pilot beobachtet, ob Aufräumer weiter kommen. Der Report wertet Code-Kurve und Pasquote getrennt aus. | 2026-11-27 |
| 10 | Deutsch bleibt die Sprache von Regeln und Tickets; es gibt keine englische Fassung. | 2026-11-27 |
| 11 | Resume ist Pflicht: Harnesses ohne Session-Fortsetzung nehmen nicht teil. | 2026-11-27 |
| 12 | Reihenfolge und Zuschnitt von 5–10, B und C bleiben; sie werden nach dem Piloten überarbeitet und erst dann eingefroren. | 2026-11-27 |
| 13 | Ticket C bleibt ein Ticket. Beim Ausbau entscheiden die Erfahrungen aus den Seitenarbeiten in 1, 2 und 8, ob es geteilt wird. | 2026-11-27 |
| 14 | Ticket 10 bleibt ein Ticket. Bei Zeitmangel wird zuerst das Budget erhöht, nicht die Kriterien zerschnitten. | 2026-11-27 |
| 15 | 50 Wiederholungen bleiben der Startwert. Die Kalibration prüft, ob die Mutanten fallen; reicht es nicht, wird das Szenario nachgeschärft. | 2026-11-27 |
| 16 | Die Liste liefert ohne `limit` und `offset` weiterhin alle Schichten. Die Paginierung ist opt-in; das alte Verhalten bleibt unverändert. | 2026-11-27 |
| 17 | Ticket 6 verhindert nur Überlappungen. Lücken in der Bereitschaft sind ein eigenes Problem und gehören, falls nötig, in ein späteres Ticket. | 2026-11-27 |

## 9.3 Bekannte Grenzen

- **Die App ist klein.** Ein Agent kann den ganzen Code lesen. Die Schwierigkeit «niemand kennt das Ganze» bildet die Benchmark nicht ab.
- **Die Altlasten sind entworfen, nicht gewachsen.** Sie sind plausibel, aber sie stammen aus einer Checkliste und nicht aus zwölf Jahren Betrieb.
- **Ein Lauf liefert eine Zahl.** Wer früh scheitert, zeigt nicht mehr, was er bei späteren Tickets gekonnt hätte.
- **Ein Fehler des Judges ist teuer.** Ein falsches «nicht bestanden» beendet einen Lauf. Die Kalibration mit Zweitlösungen ist deshalb Pflicht.
- **Die Reihenfolge ist fest.** Ändert sich ein frühes Ticket, müssen alle Stufen darüber neu gebaut werden.

## 9.4 Roadmap

**Phase 1: Pilot bauen**

1. Baseline-Verhalten festschreiben (`02-shiftboard.md`).
2. Volle App für die Tickets 1 bis 4 bauen.
3. Zurückbauen zu den Stufen 3, 2, 1 und 0.
4. Stufe 0 spaghettifizieren, mit den Altlasten der Pilot-Tickets.
5. Baseline gegen Stufe 0 verifizieren.

**Phase 2: Judge**

1. Szenarien für die Pilot-Tickets und für Bestehendes schreiben.
2. Erwartungen aus den Stufen aufnehmen.
3. Mutanten bauen.
4. Zweitlösungen bauen lassen, ohne Kenntnis der Stufen.
5. Kalibrieren.

**Phase 3: Runner**

1. Sandbox, Proxy, `bench`.
2. Ablauf mit Versuchen und Feedback.
3. Artefakte und Report.

**Phase 4: Erster Lauf**

1. Einen Kandidaten dreimal durch den Piloten schicken.
2. Auswerten: Passen die Tickets ins Budget? Unterscheidet die Kette? Stimmen die Urteile?
3. Tickets und Budgets anpassen; die Entscheidungen aus 9.2 an den Pilotdaten überprüfen.

**Phase 5: Ausbau**

1. Tickets 5 bis 10, B und C mit den Erfahrungen aus dem Piloten überarbeiten.
2. Kette nach oben verlängern: volle App erweitern, zurückbauen, Szenarien, Kalibration.
3. Baseline neu spaghettifizieren, mit den Altlasten aller Tickets.
4. Mehrere Kandidaten vergleichen.

**Phase 6: Veröffentlichung**

1. Veröffentlichung nach Entscheidung 8 umsetzen: Baseline, Regeln und Tickets öffentlich; Stufen, Szenarien und Erwartungen privat.
2. Report, Artikel, Grafiken.
3. Verfahren für neue Benchmark-Versionen.

Der erste echte Kandidatenlauf kommt bewusst vor dem Ausbau. Ob Zuschnitt und Schwierigkeit stimmen, zeigt sich erst dort.
