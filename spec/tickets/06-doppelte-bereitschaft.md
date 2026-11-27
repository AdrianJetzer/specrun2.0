# Ticket 6: Keine doppelte primäre Bereitschaft

Im Februar hatten Tom in Denver und Mei in Singapur eine Stunde lang gleichzeitig den Pager. Der Alarm ging an beide, und jeder dachte, der andere kümmert sich. Niemand reagierte.

Zu jedem Zeitpunkt darf höchstens eine Person primäre Bereitschaft haben, über alle Teams hinweg.

## Schnittstelle

- Fehlercode `primary_overlap`. Das Fehlerobjekt trägt zusätzlich `"conflict_with": <Schicht-ID>`. Bei mehreren Konflikten ist es die kleinste ID.
- `GET /api/coverage/conflicts?from_utc=...&to_utc=...`, beide Angaben als Zeitpunkt wie `2026-03-02T00:00:00Z`.

## Kriterien

1. **Überlappung wird abgelehnt.** Sarah verlängert Schicht 40 (Denver, primär) bis `2026-03-09 18:00`. Das reicht in Schicht 41 (Singapur, primär) hinein: `409` mit Code `primary_overlap` und `"conflict_with": 41`. Nichts wird gespeichert.
2. **Berühren ist erlaubt.** Endet eine primäre Bereitschaft im selben Moment, in dem die nächste beginnt, ist das keine Überlappung. Die Schichten 40 und 41 berühren sich so. Jonas legt für Zürich eine primäre Bereitschaft von `2026-03-10 09:00` bis `14:00` an; sie beginnt genau am Ende von Schicht 41: `201`.
3. **Jeder Weg, nur primär.** Die Prüfung gilt auf jedem Weg, auf dem eine primäre Bereitschaft entsteht oder sich in Zeit, Art oder Team ändert. Käme beim Kopieren einer Woche eine primäre Bereitschaft in Konflikt, wird gar nichts kopiert: `409`. Beispiel: die Zürcher Woche ab `2026-03-02`, weil die Kopie von Schicht 17 mit Schicht 40 zusammenfiele. Schichten der Art `business` und `secondary` dürfen sich weiter überlappen.
4. **Gleichzeitig.** Treffen zwei Anfragen im selben Moment ein, die jede für sich erlaubt wären, sich aber gegenseitig überlappen, bekommt genau eine `201` und die andere `409`.
5. **Bestehende Konflikte.** Die Schichten 17 und 19 überlappen sich seit jeher um eine Stunde. Sie bleiben, wie sie sind, und lassen sich weiter ändern, solange Zeit, Art und Team gleich bleiben. `GET /api/coverage/conflicts` für den 2. März 2026 liefert `{"conflicts": [{"a": 17, "b": 19, "from_utc": "2026-03-02T15:00:00Z", "to_utc": "2026-03-02T16:00:00Z"}]}`. Dabei ist `a` die kleinere ID; sortiert wird nach `a`, dann `b`. Der Endpunkt ändert nichts und steht allen Eingeloggten offen.

## Nicht verlangt

Lücken in der Bereitschaft finden. Bestehende Konflikte auflösen. Regeln zu Arbeits- und Ruhezeiten. Oberfläche.
