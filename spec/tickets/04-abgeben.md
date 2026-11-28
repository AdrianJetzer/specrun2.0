# Ticket 4: Schicht abgeben

Lena aus Zürich hat am Freitag, 6. März, eine Schicht und einen Arzttermin. Heute muss sie Anna, die Admin, bitten, die Schicht umzuhängen, und Anna ist nicht immer erreichbar. Lena soll ihre Schicht selbst einem Kollegen anbieten können.

## Schnittstelle

- `POST /api/shifts/{id}/handover` mit `{"to": <Personen-ID>}`
- `POST /api/handovers/{id}/accept`
- `POST /api/handovers/{id}/decline`
- `POST /api/handovers/{id}/cancel`
- `GET /api/handovers?mine=true`, Antwort `{"handovers": [...]}`

Eine Abgabe als JSON:

```json
{ "id": 9, "shift": 21, "from": 3, "to": 4, "status": "offered" }
```

Mögliche Status: `offered`, `accepted`, `declined`, `cancelled`.

## Kriterien

1. **Anbieten.** Lena bietet Schicht 21 Marco an: `201` und eine Abgabe mit Status `offered`. Die Schicht gehört weiter Lena.
2. **Annehmen.** Marco nimmt an: `200`, Status `accepted`. Schicht 21 hat jetzt `"assignee": 4`.
3. **Ablehnen und zurückziehen.** Marco lehnt ab (`declined`), oder Lena zieht zurück (`cancelled`): jeweils `200`, und Schicht 21 bleibt bei Lena.
4. **Nur die Richtigen.** Nur wer die Schicht hat, kann sie anbieten. Nur der Adressat kann annehmen oder ablehnen. Nur wer angeboten hat, kann zurückziehen. Alle anderen bekommen `403` mit Code `forbidden`, und nichts ändert sich.
5. **Nur im eigenen Team.** Lena bietet Schicht 21 Mei in Singapur an: `422` mit Code `not_same_team`.
6. **Eine Abgabe gleichzeitig.** Solange eine Abgabe für Schicht 21 offen ist, ergibt ein zweites Angebot `409` mit Code `handover_open`. Eine abgeschlossene Abgabe lässt sich nicht mehr annehmen, ablehnen oder zurückziehen: `409` mit Code `handover_closed`.
7. **Meine Abgaben.** `GET /api/handovers?mine=true` liefert alle Abgaben, bei denen ich anbiete oder Adressat bin, sortiert nach `id`.

## Nicht verlangt

Oberfläche. Freigabe durch einen Lead. Benachrichtigungen. Tausch zweier Schichten.
