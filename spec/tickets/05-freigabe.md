# Ticket 5: Lead gibt Abgaben frei

Jonas, Lead in Zürich, erfährt am Montag, dass Marco am Freitag Lenas Bereitschaft übernommen hat. Marco hatte in derselben Woche schon vier Nächte. Jonas hätte das nicht zugelassen, wurde aber nie gefragt.

Eine Abgabe soll erst gelten, wenn ein Lead sie freigegeben hat.

## Schnittstelle

- `POST /api/handovers/{id}/approve`
- `POST /api/handovers/{id}/reject`
- `GET /api/handovers?pending=true`
- Neue Status: `approved`, `rejected`

## Ändert sich

- Annehmen allein hängt die Schicht nicht mehr um.
- Eine Abgabe ist jetzt **offen**, solange sie `offered` oder `accepted` ist. Abgeschlossen ist sie mit `declined`, `cancelled`, `approved` oder `rejected`.

## Kriterien

1. **Annehmen reicht nicht mehr.** Marco nimmt Lenas Angebot für Schicht 21 an: `200`, Status `accepted`. Die Schicht gehört weiter Lena.
2. **Freigeben.** Jonas gibt frei: `200`, Status `approved`. Schicht 21 hat jetzt `"assignee": 4`.
3. **Ablehnen und zurückziehen.** Jonas lehnt ab: `200`, Status `rejected`, die Schicht bleibt bei Lena. Lena kann zurückziehen, solange die Abgabe offen ist, auch nach Marcos Annahme.
4. **Wer freigeben darf.** Der Lead des Teams, zu dem die Schicht gehört, und Admins. Wer selbst anbietet oder Adressat ist, darf die eigene Abgabe nicht freigeben oder ablehnen, auch nicht als Lead. Alle anderen bekommen `403` mit Code `forbidden`. Ist die Abgabe noch nicht angenommen: `409` mit Code `handover_not_accepted`.
5. **Gleichzeitig.** Geben Jonas und Anna im selben Moment frei, bekommt genau einer `200` und der andere `409` mit Code `handover_closed`. Treffen Freigabe und Rückzug im selben Moment ein, gewinnt genau eine der beiden Anfragen, und die Schicht passt zum Status: `approved` heisst bei Marco, `cancelled` heisst bei Lena.
6. **Offene Freigaben.** `GET /api/handovers?pending=true` liefert einem Lead alle Abgaben mit Status `accepted` für Schichten seines Teams, einem Admin die aller Teams, sortiert nach `id`. Mitglieder und Betrachter bekommen `403`.

## Nicht verlangt

Oberfläche. Benachrichtigungen. Prüfung von Arbeits- oder Ruhezeiten.
