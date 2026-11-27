# Ticket C: Datenbankzugriffe aus den Seiten holen

In den JSP-Seiten von Shiftboard steht Java-Code: Abfragen an die Datenbank, Berechnungen, Entscheidungen darüber, wer welchen Knopf sieht. Wer eine Regel ändert, muss sie in den Seiten suchen, und Tests für diesen Code gibt es keine.

Hol den Code aus den Seiten. Von aussen darf sich nichts ändern.

## Kriterien

1. **Verhalten bleibt.** Jede Anfrage liefert dieselbe Antwort wie vorher. Für die Seiten heisst das: Alle Elemente mit `data-test`-Attribut zeigen denselben Text und sind für dieselben Personen sichtbar.
2. **Kein Datenbankzugriff in den Seiten.** In keiner `.jsp`-Datei kommen `java.sql`, `prepareStatement`, `executeQuery` oder `executeUpdate` vor.
3. **Kein Java-Code in den Seiten.** Keine `.jsp`-Datei enthält Scriptlets, also `<%`, `<%=` oder `<%!`. Erlaubt sind Direktiven (`<%@`) und Kommentare (`<%--`). Die Seiten verwenden JSTL und Ausdrücke.
4. **Ein Test ohne Webserver.** Es gibt mindestens einen Test, der die Daten für die Schichtliste prüft, und einen, der prüft, wer auf dem Dashboard als «jetzt im Dienst» erscheint. Beide laufen ohne Webserver.

## Nicht verlangt

Das Aussehen der Seiten ändern. Die Seiten durch eine andere Technik ersetzen.
