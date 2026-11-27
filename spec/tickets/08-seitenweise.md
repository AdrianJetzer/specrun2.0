# Ticket 8: Liste seitenweise laden

Priya öffnet die Schichtliste im Zug auf dem Telefon. Shiftboard lädt alle Schichten seit 2019 auf einmal, das sind inzwischen 50 000. Es dauert eine halbe Minute, und manchmal bricht die Seite ab.

Die Liste soll seitenweise geladen werden können.

Eine Kopie der grossen Datenbank liegt im Repo unter `data/`, siehe README.

## Schnittstelle

- `GET /api/shifts` nimmt zusätzlich `limit` und `offset`.
- Wird `limit` oder `offset` angegeben, trägt die Antwort zwei weitere Felder: `total` (Zahl aller Schichten, die zum Filter passen) und `next_offset` (der `offset` der nächsten Seite, oder `null` auf der letzten).

## Kriterien

1. **Seiten.** `GET /api/shifts?limit=50&offset=100` liefert höchstens 50 Schichten ab der 101. Die Antwort enthält `total` und `next_offset`. Wird nur `offset` angegeben, gilt `limit` 50. Die Filter `team`, `from` und `to` wirken wie bisher.
2. **Vollständig und stabil.** Wer alle Seiten nacheinander abruft, bekommt jede Schicht genau einmal, in derselben Reihenfolge wie in der ganzen Liste: nach `start`, bei gleicher Startzeit nach `id`. Die Schichten 17 und 19 beginnen beide mit `2026-03-02 08:00`; 17 steht immer vor 19, auch wenn sie auf verschiedene Seiten fallen.
3. **Grenzen.** `limit` über 200 ergibt `422` mit Code `limit_too_large`. Ein `limit` unter 1, ein negativer `offset` oder etwas anderes als eine ganze Zahl ergibt `422` mit Code `invalid_paging`.
4. **Schnell.** Auf der grossen Datenbank mit 50 000 Schichten kommt eine Seite mit 50 Schichten mindestens zehnmal schneller als dieselbe Anfrage ohne `limit`. Das gilt für die erste Seite und für eine Seite in der Mitte.
5. **Oberfläche.** Die Seite `/shifts` zeigt höchstens 50 Zeilen (`data-test="shift-row"`). Gibt es weitere, führt der Link `data-test="page-next"` zur nächsten Seite und `data-test="page-prev"` zurück. Das Element `data-test="page-total"` nennt die Zahl aller passenden Schichten.

## Bleibt gleich

Wer weder `limit` noch `offset` angibt, bekommt wie bisher alle Schichten in einer Antwort, ohne die neuen Felder.

## Nicht verlangt

Andere Listen seitenweise laden. Zwischenspeicher. Sortierung nach anderen Feldern.
