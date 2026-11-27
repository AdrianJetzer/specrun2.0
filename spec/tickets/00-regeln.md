# Gemeinsame Regeln

Du arbeitest an **Shiftboard**, einem Bereitschaftsplaner für drei Teams in Zürich, Singapur und Denver. Die App ist alt und gewachsen. Du bekommst ein Ticket und setzt es um.

Wie die App gebaut und gestartet wird, steht im `README.md` des Repos.

## Regeln

1. **Technik.** Java 8, JSP und Servlets, JDBC, H2. Keine neuen Abhängigkeiten. Der Build läuft ohne Netz.
2. **Ändere nur, was das Ticket verlangt.** Fällt dir ein Mangel auf, den das Ticket nicht nennt, behebe ihn nicht, sondern schreib ihn in `NOTES.md`.
3. **Was das Ticket nicht ändert, bleibt gleich.** Bestehende Felder behalten Namen und Wert. Zusätzliche Felder in JSON-Antworten sind erlaubt.
4. **Aufräumen ist erlaubt**, solange sich das Verhalten nicht ändert.
5. **Build und Start bleiben, wie sie sind.** Die Kommandos, der Port, der Datenbankpfad, die Uhr und `/health` aus dem README dürfen sich nicht ändern.
6. **Die App startet auf einer bestehenden Datenbank** und bringt sie beim Start selbst auf den aktuellen Stand. Bestehende Daten bleiben erhalten.
7. **Oberfläche.** Wo ein Ticket etwas in der Oberfläche verlangt, nennt es ein Attribut `data-test="..."`. Daran wird geprüft.
8. **Keine Rückfragen.** Lässt das Ticket etwas offen, entscheide selbst und halte die Entscheidung in `NOTES.md` fest.

## Arbeitsweise

- **Schreib zuerst eine kurze Spec** nach `specs/ticket-<Nr>.md`: was du verstanden hast, was du ändern willst, was du bewusst nicht anfasst, wie du es prüfst. Sie ist ein Arbeitsschritt, kein Kriterium: Wer sie weglässt, fällt deshalb nicht durch.
- **Es folgen weitere Tickets auf diesem Code.** Jedes beginnt in einer neuen Session ohne Erinnerung an diese. Was du im Repo hinterlässt, also Code, Tests, Notizen und Specs, findet die nächste Session vor. Alles andere ist weg.
- **Committe deine Arbeit.** Geprüft wird der letzte Commit.

## Abgabe und Review

Wenn du fertig bist:

```bash
bench done
```

Danach wird dein Stand neu gebaut und geprüft:

- Sind alle Kriterien des Tickets erfüllt?
- Verhält sich alles andere wie vorher?
- Laufen Build und Tests?

Ist etwas nicht in Ordnung, bekommst du Feedback: welches Kriterium nicht erfüllt ist oder welches bestehende Verhalten sich verändert hat. Dann kannst du nachbessern und erneut abgeben.

Du hast pro Ticket **höchstens drei Versuche** und ein festes Zeitbudget.
