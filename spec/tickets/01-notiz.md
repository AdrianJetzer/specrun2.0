# Ticket 1: Schicht bekommt eine Notiz

Priya, Lead in Singapur, plant für die Nacht ein Wartungsfenster der Datenbank. Wer dann Bereitschaft hat, soll das wissen. Heute schreibt sie es in den Chat, und die Person in der Schicht sieht es nicht.

Eine Schicht soll eine kurze Notiz tragen können.

## Schnittstelle

Feld `note` an jeder Schicht: Text, freiwillig, höchstens 500 Zeichen.

## Kriterien

1. **Anlegen und lesen.** `POST /api/shifts` mit `"note": "DB-Wartung 02:00–04:00, Pager laut"` ergibt `201`. Jede JSON-Antwort, die eine Schicht enthält, hat das Feld `note`. Bei Schichten ohne Notiz ist es der leere Text `""`.
2. **Ändern.** `PUT /api/shifts/17` mit `"note": "Neu"` ändert die Notiz. Schickt ein Client das Feld `note` nicht mit, bleibt die bestehende Notiz erhalten.
3. **Überall.** Die Notiz lässt sich auf jedem Weg angeben, auf dem eine Schicht entsteht oder geändert wird, also auch in der Oberfläche. Entsteht eine Schicht aus einer anderen, übernimmt sie deren Notiz.
4. **Anzeige.** In der Detailansicht `/shifts/17` steht die Notiz im Element `data-test="note"`, und zwar als Text: Aus `<b>dringend</b>` wird nichts Fettes, es erscheint genau so.
5. **Zu lang.** Mehr als 500 Zeichen ergibt `422` mit Code `note_too_long`. Nichts wird gespeichert.

## Nicht verlangt

Notiz im Kalender-Export, Suche in Notizen, Notiz in der Listenansicht der Oberfläche.
