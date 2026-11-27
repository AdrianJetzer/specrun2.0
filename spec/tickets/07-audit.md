# Ticket 7: Jede Umbesetzung landet im Audit

Am Montag fragt Sarah, Lead in Denver, warum Tom am Wochenende Bereitschaft hatte. Im Plan vom Freitag stand jemand anderes. Niemand kann sagen, wer die Schicht wann umgehängt hat.

Jedes Mal, wenn eine Schicht die Person wechselt, soll das festgehalten werden.

## Schnittstelle

`GET /api/audit?shift=<Schicht-ID>`, Antwort:

```json
{
  "entries": [
    { "id": 1, "shift": 17, "actor": 1, "from": 4, "to": 3,
      "via": "edit", "at": "2026-02-27T09:00:00Z" }
  ]
}
```

- `actor` ist die Person, deren Anfrage die Umbesetzung ausgelöst hat.
- `via` ist `edit`, `handover` oder `deactivation`.
- `at` ist die Uhr der App in UTC.
- Sortiert nach `at`, dann `id`.

## Kriterien

1. **Umbesetzung wird festgehalten.** Anna ändert bei Schicht 17 die Person von Marco auf Lena: Danach gibt es genau einen Eintrag mit `"actor": 1`, `"from": 4`, `"to": 3`, `"via": "edit"`.
2. **Jeder Weg.** Das gilt auf jedem Weg, auf dem eine Schicht die Person wechselt. Wird eine Abgabe freigegeben, ist `via` `handover` und `actor`, wer freigegeben hat. Wird eine Person deaktiviert, entsteht für jede Schicht, die dabei wechselt, ein eigener Eintrag mit `via` `deactivation`.
3. **Nur echte Umbesetzungen.** Kein Eintrag entsteht, wenn eine Schicht geändert wird und die Person gleich bleibt, wenn eine Schicht neu angelegt oder kopiert wird, oder wenn eine Anfrage abgelehnt wird.
4. **Wer lesen darf.** Der Lead des Teams, zu dem die Schicht gehört, und Admins. Alle anderen bekommen `403` mit Code `forbidden`. Für eine unbekannte Schicht: `404`.

## Nicht verlangt

Andere Änderungen festhalten (Zeit, Art, Notiz). Einträge ändern oder löschen. Oberfläche. Rückwirkende Einträge für frühere Umbesetzungen.
