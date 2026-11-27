# Ticket 10: Zeiten als UTC speichern

Sarah will wissen, wie viele Stunden Bereitschaft Tom im März hatte. Die Antwort braucht einen halben Tag, weil Shiftboard Zeiten als Text in der lokalen Zeit des Teams speichert. Jede Auswertung muss Zonen und Zeitumstellung selbst nachrechnen.

Jede Schicht soll ihren Beginn und ihr Ende zusätzlich als Zeitpunkt in UTC tragen, auch alle bestehenden.

Die Altdaten sind nicht sauber. Eine Kopie mit typischen Fällen liegt im Repo unter `data/`, ebenso die grosse Datenbank; siehe README. Die Schichten 301, 302 und 305 stammen aus dieser Kopie.

## Schnittstelle

- Tabelle `shifts`: neue Spalten `start_utc` und `end_utc` vom Typ `TIMESTAMP`. Die Tabelle heisst weiter `shifts`, die Spalten `start_local` und `end_local` bleiben.
- Schicht als JSON: neue Felder `start_utc` und `end_utc`, als Zeitpunkt wie `2026-03-02T07:00:00Z` oder `null`.
- `GET /api/admin/migration-report`, nur für Admins, Antwort:

```json
{ "shifts": 205, "converted": 203, "adjusted": [31], "unreadable": [302, 305] }
```

Die Listen enthalten Schicht-IDs, aufsteigend sortiert.

## Kriterien

1. **Bestehende Schichten.** Nach dem Start hat jede Schicht mit lesbarer Zeit ihre beiden Zeitpunkte, in der Datenbank und in der API. Schicht 17 (Zürich, `2026-03-02 08:00` bis `17:00`): `start_utc` `2026-03-02T07:00:00Z`, `end_utc` `2026-03-02T16:00:00Z`.
2. **Zeitumstellung.** Es gelten die bekannten Regeln: Eine Zeit, die es nicht gibt, zählt eine Stunde später; eine Zeit, die es zweimal gibt, meint die erste. Schicht 31 beginnt bei `2026-03-29T01:30:00Z` und steht im Bericht unter `adjusted`.
3. **Zweites Format.** Ein Teil der Altdaten stammt aus einem früheren Import und hat das Format `05.03.2026 08:00`. Auch diese Zeiten werden umgerechnet: Schicht 301 beginnt bei `2026-03-05T07:00:00Z`.
4. **Unlesbares.** Steht in einer Zeit etwas, das keine Zeit ist, bleibt die Schicht bestehen. `start_utc`, `end_utc`, `start_viewer` und `end_viewer` sind dann `null`, und die Schicht steht im Bericht unter `unreadable`. Das gilt für freien Text wie bei Schicht 302 (`morgens`) und für Daten, die es nicht gibt, wie bei Schicht 305 (`2026-13-45 08:00`).
5. **Nichts geht verloren.** Jede Schicht von vorher gibt es nachher noch. Die Felder `start` und `end` zeigen bei jeder Schicht genau den Text von vorher, auch im zweiten Format und bei Unlesbarem. Dubletten bleiben.
6. **Wiederholbar.** Ein zweiter Start ändert nichts. Der Bericht ist derselbe.
7. **Neue und geänderte Schichten.** Wird eine Schicht angelegt oder ihre Zeit geändert, stimmen beide Darstellungen sofort überein.
8. **Gross.** Auch auf der Datenbank mit 50 000 Schichten ist die App innerhalb von 60 Sekunden bereit.

## Bleibt gleich

Alle bisherigen Felder und Endpunkte.

## Nicht verlangt

Die Texte in `start_local` und `end_local` bereinigen. Dubletten zusammenführen. Ein Weg zurück zum alten Schema. Auswertungen.
