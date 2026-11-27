# Ticket A: Schicht-Anlage an einer Stelle

Schichten entstehen in Shiftboard auf drei Wegen: über die API, über das Formular und über «Woche kopieren». Jeder Weg prüft und speichert selbst. Die letzten Änderungen mussten deshalb dreimal gemacht werden, und nicht immer wurde an alle drei Stellen gedacht.

Führe die Schicht-Anlage zusammen. Von aussen darf sich nichts ändern.

## Kriterien

1. **Verhalten bleibt.** Jede Anfrage liefert dieselbe Antwort wie vorher.
2. **Eine Stelle schreibt.** In allen `.java`- und `.jsp`-Dateien unter `src/main` kommt `INSERT INTO shifts` genau einmal vor, und zwar in einer `.java`-Datei. Gross- und Kleinschreibung und Leerraum spielen keine Rolle.
3. **Kein SQL für Schichten in den Seiten.** In keiner `.jsp`-Datei kommt der Tabellenname `shifts` in einer SQL-Anweisung vor.
4. **Ein Test ohne Webserver.** Es gibt mindestens einen Test, der die Schicht-Anlage prüft, ohne dass ein Webserver läuft.

## Nicht verlangt

Ändern und Löschen von Schichten zusammenführen. Die Oberfläche umbauen.
