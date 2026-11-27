# Ticket 9: Rechte auf dem Server durchsetzen

Felix ist Werkstudent und hat in Shiftboard die Rolle Betrachter. Beim Ausprobieren der API hat er versehentlich Marcos Schicht auf sich umgehängt. Die Oberfläche hätte ihm den Knopf nicht gezeigt. Der Server hat die Anfrage trotzdem angenommen.

Die Rechte sollen auf dem Server gelten, nicht nur in der Oberfläche.

## Wer was darf

| Aktion | Admin | Lead | Mitglied | Betrachter |
|---|---|---|---|---|
| Schichten, Teams, Konflikte lesen; Kalender-Export | ja | ja | ja | ja |
| Eigenes Profil lesen, eigene Zeitzone ändern | ja | ja | ja | ja |
| Schicht anlegen, ändern, bestätigen | alle Teams | eigenes Team | nein | nein |
| Woche kopieren | alle Teams | eigenes Team | nein | nein |
| Schicht in ein anderes Team verschieben | ja | nein | nein | nein |
| Person deaktivieren | ja | nein | nein | nein |
| Abgaben anbieten, annehmen, ablehnen, zurückziehen, freigeben | wie bisher | wie bisher | wie bisher | wie bisher |
| Audit lesen | wie bisher | wie bisher | wie bisher | wie bisher |

«Eigenes Team» meint das Team, zu dem die Schicht gehört.

## Kriterien

1. **Verboten heisst verboten.** Jede Aktion, die die Tabelle nicht erlaubt, ergibt `403` mit Code `forbidden`, und nichts ändert sich. Felix schickt `PUT /api/shifts/17`: `403`, Schicht 17 bleibt, wie sie war.
2. **Eigenes Team.** Priya, Lead in Singapur, ändert Schicht 17 aus Zürich: `403`. Sie kopiert eine Woche für Zürich: `403`. Jonas, Lead in Zürich, darf beides. Jonas verschiebt Schicht 17 nach Denver: `403`; Anna darf es.
3. **Allein die Anmeldung zählt.** Wer anfragt, bestimmt die eingeloggte Person. Nichts, was im Request mitgeschickt wird, ändert daran etwas.
4. **Auch die Oberfläche.** Die Formulare und Knöpfe der Oberfläche (`POST /shifts/new`, `POST /shifts/{id}/edit`, `POST /shifts/copy-week`, `POST /users/{id}/deactivate`) antworten Unberechtigten mit Status `403`.
5. **Erlaubtes bleibt erlaubt.** Felix kann weiter Schichten lesen und seine Zeitzone ändern. Lena kann weiter ihre Schicht abgeben. Jonas kann im eigenen Team weiter alles, was er bisher konnte.

## Nicht verlangt

Neue Rollen. Rechte für einzelne Personen. Schutz vor gefälschten Formular-Anfragen von fremden Seiten. Passwortregeln.
