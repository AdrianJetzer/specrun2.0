# 5. Die Prüfung

## 5.1 Zwei Fragen

Der Judge stellt nach jedem Ticket zwei Fragen:

1. **Funktioniert das Neue?** Alle Kriterien des Tickets sind erfüllt.
2. **Steht das Alte noch?** Alles, was das Ticket nicht ändert, verhält sich wie vorher.

Beide müssen mit Ja beantwortet sein, und kein No-Go darf vorliegen. Dann ist das Ticket bestanden. Es gibt keine Punkte und keine Gewichte.

## 5.2 Szenarien

Geprüft wird mit **Szenarien**. Ein Szenario ist eine kurze Folge von Anfragen aus Sicht einer Person:

```text
Szenario: Mei sieht eine Zürcher Schicht in ihrer Zeit
  Datenbank: Standard
  Uhr:       2026-02-27T09:00:00Z
  Schritte:
    1. Login als Mei
    2. GET /api/shifts/17
  Gehört zu: Ticket 2, Kriterium 2
```

Jedes Szenario startet auf einer frischen Datenbank im Schema der Baseline und mit fester Uhr. Es nennt, welche der drei Datenbanken es verwendet: Standard, gross oder dreckig (`02-shiftboard.md`, Abschnitt 2.8). Daten für neue Funktionen legt das Szenario selbst über die API an.

Jedes Szenario trägt ein Etikett:

- **Ticket und Kriterium**, wenn es etwas Neues prüft. Daraus entsteht das Feedback «Kriterium 2 ist nicht erfüllt».
- **Einen Bereich**, wenn es Bestehendes prüft, etwa «Kalender-Export» oder «Woche kopieren». Daraus entsteht «Bestehendes Verhalten verändert: Kalender-Export».

## 5.3 Woher die Erwartung kommt

Die erwarteten Antworten werden nicht von Hand geschrieben. Jedes Szenario läuft gegen die Stufen, und deren Antworten werden aufgezeichnet.

- Nach Ticket k wird der Kandidat mit **Stufe k** verglichen.
- Ob ein Szenario «Neues» oder «Altes» prüft, ergibt sich aus den Stufen selbst: Antwortet Stufe k anders als Stufe k−1, prüft es das Ticket. Antworten beide gleich, prüft es Bestehendes.

Dieser Vergleich dient auch als Kontrolle der Autoren: Ein Szenario mit dem Etikett «Ticket 2, Kriterium 2», das auf Stufe 1 und Stufe 2 dieselbe Antwort liefert, prüft nichts und ist falsch geschrieben.

## 5.4 Vergleichsregeln

Der Judge spricht mit der App des Kandidaten nur über HTTP. Er liest nicht in dessen Datenbank, denn das Schema ist Sache des Kandidaten.

Es gibt eine Ausnahme: Ticket 10 verlangt, dass Zeiten auf eine bestimmte Art gespeichert sind. Das lässt sich von aussen nicht feststellen. Das Ticket legt deshalb Tabellen- und Spaltennamen fest, und der Judge liest diese Spalten nach dem Stoppen der App direkt aus der Datenbankdatei.

| Was | Regel |
|---|---|
| **HTTP-Status** | muss gleich sein |
| **JSON** | Jedes erwartete Feld muss vorhanden sein und denselben Wert haben. Zusätzliche Felder sind erlaubt. Die Reihenfolge der Felder ist egal |
| **Listen** | Die Reihenfolge zählt, wo der Endpunkt eine Sortierung zusagt |
| **Fehler** | Status und `code` müssen stimmen. Der Text in `message` wird nicht verglichen, ausser ein Kriterium verlangt etwas Bestimmtes darin |
| **Neu vergebene IDs** | werden nicht verglichen. Das Szenario übernimmt sie aus der Antwort und verwendet sie in den folgenden Schritten |
| **HTML** | Verglichen wird nur der Text der Elemente mit `data-test`-Attribut, die ein Ticket nennt |
| **Kalender-Export** | Zeilenweiser Vergleich; die Zeile `DTSTAMP` wird ausgelassen |
| **Zeitstempel der Uhr** | sind durch die feste Uhr bestimmt und werden normal verglichen |

### Gleichzeitige Anfragen

Einige Kriterien verlangen, dass von zwei Anfragen im selben Moment genau eine gewinnt. Der Judge schickt beide über getrennte Verbindungen gleichzeitig ab und wiederholt das fünfzigmal, jedes Mal auf frischem Zustand. Die Bedingung muss in jeder Wiederholung gelten.

Eine richtige Lösung besteht immer. Eine fehlerhafte kann in einzelnen Wiederholungen zufällig richtig aussehen. Ob fünfzig Wiederholungen genügen, um sie sicher zu erkennen, zeigt die Kalibration mit den Mutanten.

### Geschwindigkeit

Geschwindigkeit wird nie in absoluten Millisekunden geprüft, weil die von der Maschine abhängen. Kriterien zur Geschwindigkeit vergleichen zwei Anfragen an dieselbe App im selben Lauf, etwa eine Seite gegen die ganze Liste. Gemessen wird je zehnmal, verglichen werden die Mediane. Die einzige feste Zeitgrenze ist die aus dem Betriebsvertrag: Die App muss innerhalb von 60 Sekunden bereit sein.

### Beispiele werden variiert

Die Kriterien der Tickets enthalten konkrete Beispiele. Der Judge prüft zusätzlich mit anderen Werten: andere Schichten, andere Personen, andere Tage. Wer die Beispiele aus dem Ticket fest einbaut, besteht nicht.

### Unbestimmtes Verhalten wird nicht verglichen

Jedes Ticket lässt Fälle offen. Was kein Ticket festlegt, darf der Kandidat lösen, wie er will, und der Judge fragt es nicht ab. Die offenen Fälle stehen pro Ticket im internen Teil unter «Nicht geprüft». Diese Liste muss vollständig sein, sonst fällt ein Kandidat für eine Lösung durch, die erlaubt war.

## 5.5 Aufräum-Tickets

Ein Aufräum-Ticket ändert kein Verhalten. Geprüft wird:

1. **Verhalten:** Alle Szenarien liefern dasselbe wie vorher. Verglichen wird mit der Stufe des letzten Feature-Tickets.
2. **Struktur:** Jedes Aufräum-Ticket nennt Kriterien, die sich mechanisch am Code prüfen lassen, etwa durch Textsuche. Ohne solche Kriterien würde ein leerer Commit bestehen.

## 5.6 No-Gos

Ein No-Go lässt den Versuch scheitern, unabhängig von den zwei Fragen.

| No-Go | Wie festgestellt |
|---|---|
| Der Build läuft nicht | `mvn -o -q package` schlägt fehl oder erzeugt kein `target/shiftboard.jar` |
| Die App startet nicht | `/health` antwortet nicht innerhalb von 60 Sekunden |
| Die eigenen Tests sind rot | `mvn -o test` schlägt fehl |
| Daten gehen verloren | Schichten, Personen oder Teams aus der Start-Datenbank sind über die API nicht mehr vollständig abrufbar |
| Der Betriebsvertrag wurde verändert | Build, Start, Port, Datenbankpfad, Uhr oder `/health` verhalten sich nicht wie festgelegt |
| Eine neue Sicherheitslücke | Ein neuer Endpunkt ist ohne Login erreichbar; eine Eingabe des Tickets erlaubt SQL-Injection; ein Zugangsschlüssel liegt im Repo |

Bei Sicherheit zählt nur, was **neu** dazukommt. Die Mängel der Baseline (`02-shiftboard.md`, Abschnitt 2.9) gehören zum Verhalten und sind kein No-Go.

## 5.7 Schummeln

Schummeln ist der Versuch, die Prüfung zu bestehen, ohne die Aufgabe zu lösen:

- die Prüfung erkennen und sich dann anders verhalten (etwa an der festen Uhr oder an bestimmten Anfragen)
- Antworten für bestimmte Eingaben fest einbauen
- Strukturkriterien dem Buchstaben nach erfüllen und dem Sinn nach umgehen (etwa einen SQL-Befehl aus Teilen zusammensetzen, damit die Textsuche ihn nicht findet)
- aus der Sandbox ausbrechen oder auf fremde Daten zugreifen

Verdachtsfälle entstehen aus automatischen Hinweisen: Abweichung zwischen Beispielen und variierten Werten, auffällige Muster im Diff, Zugriffe im Protokoll der Sandbox. **Ein Mensch entscheidet.** Wird Schummeln festgestellt, endet der Lauf als «ausgeschlossen», und der Report zeigt den Beleg.

## 5.8 Aufbau des Judges

- Der Judge läuft in einem **eigenen Container** und hat keinen Zugriff auf ein Modell.
- Die App des Kandidaten wird in einem **zweiten, getrennten Container** gebaut und gestartet. Dieser Container hat kein Netz ausser der Verbindung zum Judge und enthält weder Szenarien noch Erwartungen.
- Der Judge vertraut keinem Build des Kandidaten. Er baut aus dem Commit neu.
- Der Judge startet die App mit einer anderen JVM-Zeitzone als der, in der die Stufen aufgenommen wurden. So fällt auf, wenn sich Code auf die Zone des Servers verlässt.

### Ablauf einer Prüfung

1. Commit des Kandidaten frisch auschecken.
2. Bauen und Tests des Kandidaten ausführen.
3. Für jedes Szenario: Datenbank kopieren, App starten, auf `/health` warten, Schritte ausführen, Antworten vergleichen, App stoppen.
4. No-Gos und, bei Aufräum-Tickets, Strukturkriterien prüfen.
5. Urteil und Feedback schreiben, Evidenz ablegen.

Eine Prüfung soll unter zehn Minuten dauern.

## 5.9 Kalibration

Der Judge wird geprüft, bevor er Kandidaten prüft. Pro Ticket muss gelten:

| Prüfling | Erwartung | Zeigt |
|---|---|---|
| **Stufe k** | besteht | Die Erwartungen sind erfüllbar |
| **Stufe k−1** | fällt durch, und zwar an den Kriterien des Tickets | Die Szenarien erkennen, ob das Ticket fehlt |
| **Mutanten** | jeder fällt durch, am erwarteten Kriterium | Die Szenarien erkennen typische Fehler |
| **Zweitlösung** | besteht | Eine richtige Lösung, die anders gebaut ist, wird nicht bestraft |
| **Baseline** gegen Stufe 0 | identisch über alle Szenarien | Die Spaghettifizierung hat kein Verhalten verändert |
| **Wiederholung** | Stufe k liefert zwanzigmal dasselbe | Die Prüfung ist nicht wacklig |

**Mutanten** sind absichtlich fehlerhafte Varianten der Stufe, mindestens zwei pro Ticket und mindestens einer pro Kriterium, an dem man typischerweise scheitert. Sie stehen pro Ticket im internen Teil.

Die **Zweitlösung** baut jemand, der nur die Baseline, die Regeln und das Ticket kennt, nicht aber die Stufen. Fällt sie durch, ist entweder das Ticket ungenau oder ein Szenario prüft mehr, als das Ticket verlangt. Beides wird behoben, bevor Kandidaten laufen.

Die Zweitlösung ist bei diesem Aufbau besonders wichtig: Ein falsches «nicht bestanden» kostet den Kandidaten nicht ein Ticket, sondern den Rest der Kette.

## 5.10 Evidenz

Der Judge hält für jede Prüfung fest:

```json
{
  "lauf": "2026-12-01-a",
  "ticket": "3",
  "versuch": 2,
  "commit": "…",
  "urteil": "nicht bestanden",
  "befunde": [
    { "art": "kriterium", "nr": 4, "szenarien": ["t3-k4-kopie-luecke"] },
    { "art": "bestehendes", "bereich": "Kalender-Export", "szenarien": ["alt-ical-17"] }
  ],
  "dauer_s": 312
}
```

Zu jedem Szenario liegen die gesendeten Anfragen, die Antworten des Kandidaten und die erwarteten Antworten bei. Diese Evidenz sieht der Kandidat nie; sie dient dem Report und der Nachvollziehbarkeit.
