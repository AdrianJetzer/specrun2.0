# Ticket B: Umbesetzen an einer Stelle

Eine Schicht kann in Shiftboard auf mehreren Wegen die Person wechseln: beim Ändern über die API, beim Ändern über das Formular, bei der Freigabe einer Abgabe und beim Deaktivieren einer Person. Jeder Weg schreibt selbst in die Datenbank. Beim Audit musste deshalb jede Stelle einzeln gefunden und angepasst werden.

Führe das Umbesetzen zusammen. Von aussen darf sich nichts ändern.

## Kriterien

1. **Verhalten bleibt.** Jede Anfrage liefert dieselbe Antwort wie vorher.
2. **Eine Anweisung besetzt um.** In allen `.java`- und `.jsp`-Dateien unter `src/main` gibt es genau eine `UPDATE`-Anweisung auf `shifts`, die `assignee_id` setzt, und zwar in einer `.java`-Datei. Gross- und Kleinschreibung und Leerraum spielen keine Rolle.
3. **Keine Seite kennt die Spalte.** In keiner `.jsp`-Datei kommt `assignee_id` vor.
4. **Ein Test ohne Webserver.** Es gibt mindestens einen Test, der eine Umbesetzung prüft, ohne dass ein Webserver läuft.

## Nicht verlangt

Andere Änderungen an Schichten zusammenführen. Die Oberfläche umbauen.
