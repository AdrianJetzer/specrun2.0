# Ticket 3: Schichten in der Zeitumstellung

Jonas, Lead in Zürich, plant für Sonntag, 29. März 2026, eine Nachtschicht ab 02:30. Diese Uhrzeit gibt es in Zürich an diesem Tag nicht: Um 02:00 springt die Uhr auf 03:00. Shiftboard nimmt die Schicht trotzdem an, und im Kalender der Kollegen landet sie eine Stunde daneben. Im Oktober passiert das Gegenstück: 02:30 gibt es zweimal.

Shiftboard soll mit beiden Fällen sauber umgehen.

## Schnittstelle

- Fehlercode `time_does_not_exist`.
- Neues Feld `time_adjusted` (`true` oder `false`) an jeder Schicht.

## Kriterien

1. **Zeit, die es nicht gibt.** `POST /api/shifts` für Zürich mit Start `2026-03-29 02:30` ergibt `422` mit Code `time_does_not_exist`. Die Meldung nennt die Uhrzeit. Nichts wird gespeichert. Dasselbe gilt für das Ende einer Schicht.
2. **Jeder Weg.** Das gilt auf jedem Weg, auf dem eine Schicht entsteht oder geändert wird. Wird eine Schicht geändert und `start` und `end` bleiben gleich, wird nicht neu geprüft.
3. **Jede Zone.** In Denver gibt es `2026-03-08 02:30` nicht: `422`. In Singapur gibt es keine Zeitumstellung: `2026-03-29 02:30` für Singapur ergibt `201`.
4. **Woche kopieren.** Käme beim Kopieren eine Schicht auf eine Zeit, die es nicht gibt, wird gar nichts kopiert: `422` mit Code `time_does_not_exist`, und die Zielwoche bleibt, wie sie war. Beispiel: die Woche ab `2026-03-16` für Zürich, wegen Schicht 28.
5. **Zeit, die es zweimal gibt.** Eine Zürcher Schicht am `2026-10-25` von 02:30 bis 03:30 wird angenommen. Gemeint ist das erste 02:30. Die Schicht dauert zwei Stunden; Mei sieht sie von `08:30` bis `10:30`.
6. **Bestehende Daten.** Schicht 31 bleibt gespeichert, wie sie ist: `start` zeigt weiter `2026-03-29 02:30`. Für die Umrechnung gilt sie als 03:30, Mei sieht `start_viewer` `2026-03-29 09:30`. Die Schicht trägt `"time_adjusted": true`, alle anderen `false`.

## Nicht verlangt

Bestehende Daten korrigieren. Zeiten anders speichern. Warnungen in der Oberfläche.
