# Ticket 2: Zeiten in der eigenen Zeitzone

Mei, Mitglied in Singapur, schaut am Abend nach, wann morgen die Übergabe an Zürich beginnt. Shiftboard zeigt «08:00». Gemeint ist Zürcher Zeit, bei ihr ist das 15:00. Sie hat sich schon zweimal verrechnet.

Jeder soll Schichten in seiner eigenen Zeit sehen.

## Schnittstelle

- Profil: Feld `time_zone` mit einem IANA-Namen wie `Asia/Singapore`.
- `PUT /api/me/timezone` mit `{"time_zone": "..."}`.
- Personen-Seite: Admins setzen die Zone einer Person über `POST /users/{id}/timezone` mit `time_zone`. Ein leerer Wert setzt sie auf die Zone des Teams zurück.
- Schicht: neue Felder `start_viewer` und `end_viewer` im selben Format wie `start`, dazu `viewer_zone`.

## Kriterien

1. **Zeitzone im Profil.** `GET /api/me` liefert `time_zone`. Wer nie etwas eingestellt hat, hat die Zone seines Teams. `PUT /api/me/timezone` ändert sie und ergibt `200`. Ein unbekannter Name ergibt `422` mit Code `unknown_time_zone`, und die Zone bleibt, wie sie war.
2. **Eigene Zeit.** Schicht 17 (Zürich, `2026-03-02 08:00` bis `17:00`): Mei sieht `start_viewer` `2026-03-02 15:00` und `end_viewer` `2026-03-03 00:00`. Tom in Denver sieht `2026-03-02 00:00` bis `2026-03-02 09:00`. `viewer_zone` nennt jeweils die Zone der Person.
3. **Tageswechsel.** Schicht 19 (Denver, `2026-03-02 08:00` bis `17:00`): Mei sieht `2026-03-02 23:00` bis `2026-03-03 08:00`.
4. **Jedes Datum.** Eine Zürcher Schicht am `2026-07-01` um 08:00 beginnt für Mei um 14:00 und für Tom um 00:00. Am `2026-03-16` um 08:00 beginnt sie für Tom um 01:00, weil Denver dann schon Sommerzeit hat und Zürich noch nicht.
5. **Oberfläche.** In der Detailansicht steht die eigene Zeit in `data-test="start-viewer"` und `data-test="end-viewer"`, die Team-Zeit in `data-test="start-team"` und `data-test="end-team"`.
6. **Admin setzt die Zone.** Auf `/users` sieht ein Admin für jede Person die effektive Zone und kann sie in einem Feld mit Vorschlagsliste ändern (`data-test="user-timezone"`, Knopf `data-test="btn-save-timezone"`). Speichern ergibt die neue Betrachter-Zeit; ein leerer Wert setzt die Person auf die Zone ihres Teams zurück. Eine unbekannte Zone zeigt `data-test="form-error"` und ändert nichts. Nicht-Admins sehen die Zone ohne Eingabefeld; ihr eigenes Profil ändern sie weiter über `PUT /api/me/timezone`.
7. **Dashboard.** Die Karte des eigenen Teams trägt `data-test="current-team"` mit dem Text «Dein Team». Die Seite nennt die effektive Zone in `data-test="viewer-zone"` als «Deine Zeitzone». Weicht die Zone vom Team ab, bleiben beide sichtbar; die Karte wird nach Team markiert, nicht nach Zone.

## Bleibt gleich

- Die Felder `start` und `end`: Sie zeigen weiter die Zeit des Teams.
- Der Kalender-Export.
- Die Filter `from` und `to`: Sie meinen weiter Tage in Team-Zeit.

## Nicht verlangt

Zeiten anders speichern. Schichten in der eigenen Zone anlegen. Eine eigene Profilseite für alle. Audit über Zonen-Änderungen. Eine Admin-API. Eine Zeitzone pro Schicht. Die Dashboard-Karte nach Zone statt nach Team markieren.
