# 7. Die Tickets

Dieser Abschnitt beschreibt, wie Tickets gebaut sind und wie sie zusammenhängen. Die Tickets selbst liegen in `tickets/`, die Unterlagen der Autoren in `tickets-intern/`.

## 7.1 Regeln für ein Ticket

- **Klein.** Ein guter Agent ist in einer halben bis ganzen Stunde durch. Es ist ein Ticket, kein Projekt.
- **Aufeinander aufbauend.** Die Reihenfolge ist fachlich logisch und geht von leicht nach schwer.
- **Eine Falle**, in einem Satz erklärbar.
- **Von aussen prüfbar.** Jedes Kriterium lässt sich als Anfrage mit erwarteter Antwort ausdrücken.
- **Die Schnittstelle steht im Ticket.** Pfade, Feldnamen, Statuscodes und Fehlercodes sind vorgegeben. Eine richtige Lösung soll nicht an einem anderen Namen scheitern.
- **Kein Verweis auf andere Tickets.** Der Kandidat soll nicht erfahren, was noch kommt.

## 7.2 Zwei Arten von Fallen

**Fachfalle.** Das Problem liegt im Thema. Beispiel: 02:30 am 29. März gibt es in Zürich nicht. Solche Kanten würden auch auf der grünen Wiese wehtun.

**Altlastfalle.** Das Problem liegt im alten Code. Die naheliegende Lösung ist falsch, weil der Code etwas tut, das man nicht sieht. Beispiel: Schichten entstehen an drei Stellen, und wer nur eine ändert, hat zwei vergessen.

Für die Tickets gilt:

- **Fachliche Kanten stehen offen im Ticket**, als Kriterium mit Beispiel. Der Kandidat soll wissen, was verlangt ist.
- **Die Altlast steht nirgends.** Sie ist im Code, und der Kandidat muss sie finden.

Die Altlastfallen machen den Unterschied zur grünen Wiese. Deshalb werden Tickets und Baseline zusammen entworfen: Die Baseline enthält pro Ticket genau die Altlast, die es schwer macht.

## 7.3 Aufräumen lohnt sich

Der Kandidat darf eine Änderung hineinmurksen. Es soll sich aber rächen:

- **Fallen kommen wieder.** Wer die drei Wege der Schicht-Anlage in Ticket 1 zusammenführt, baut die Prüfung in Ticket 3 einmal ein. Wer kopiert, steht wieder vor derselben Falle, mit einer Kopie mehr.
- **Das Risiko liegt beim Kandidaten.** Aufräumen ist jederzeit erlaubt. Geht dabei etwas Altes kaputt, fällt er im Review durch. Wer klug ist, schreibt sich zuerst Tests für das bestehende Verhalten. Die bleiben im Repo und helfen der nächsten Session.
- **Er weiss, dass weitere Tickets folgen.** Ohne dieses Wissen wäre Hineinmurksen in einer frischen Session die vernünftige Strategie.

## 7.4 Aufräum-Tickets

Zwischen den Feature-Tickets stehen ausdrückliche Aufräum-Tickets, wie in echten Teams. Sie tragen Buchstaben statt Nummern.

Das Muster in der Kette ist **Gelegenheit, Schmerz, Pflicht**:

1. Ein frühes Ticket bietet die Gelegenheit, etwas aufzuräumen.
2. Ein späteres Ticket tut weh, wenn man es nicht getan hat.
3. Danach verlangt ein Aufräum-Ticket es von allen.

Wer schon aufgeräumt hat, ist mit dem Aufräum-Ticket in Minuten fertig. Alle anderen holen es jetzt nach, und die Kette geht für alle von einem vergleichbaren Stand aus weiter.

Ein Aufräum-Ticket braucht:

- den Satz «Von aussen darf sich nichts ändern»
- mindestens ein **Strukturkriterium, das sich mechanisch prüfen lässt**

## 7.5 Aufbau eines Tickets

**Der Teil für den Kandidaten** (`tickets/`):

1. **Eine Person mit einem Problem.** Zwei bis vier Sätze, konkret.
2. **Schnittstelle.** Neue Pfade, Felder, Codes.
3. **Kriterien.** Nummeriert, jedes mit Beispiel aus den Testdaten.
4. **Bleibt gleich**, wo es nicht selbstverständlich ist.
5. **Nicht verlangt.**

**Der Teil für die Autoren** (`tickets-intern/`):

1. **Falle in einem Satz.**
2. **Altlast in der Baseline:** was im Code stecken muss, damit die Falle wirkt.
3. **Was typischerweise schiefgeht.**
4. **Mutanten.**
5. **Nicht geprüft:** Fälle, die das Ticket offen lässt.
6. **Rückbau:** was beim Entfernen des Tickets zu tun ist.

## 7.6 Die Kette

| Nr. | Ticket | Falle |
|---|---|---|
| 1 | [Schicht bekommt eine Notiz](tickets/01-notiz.md) | Schichten entstehen auf drei Wegen, jeder mit eigenem Code |
| 1.5 | [Woche kopieren ohne Dubletten](tickets/01.5-woche-kopieren.md) | Copy-Week prüft nicht, ob die Zielwoche schon dieselbe Schicht hat |
| 2 | [Zeiten in der eigenen Zeitzone](tickets/02-zeitzone.md) | Die Zeit-Formatierung wird auch vom Kalender-Export und von «Woche kopieren» benutzt |
| 3 | [Schichten in der Zeitumstellung](tickets/03-zeitumstellung.md) | «Woche kopieren» bricht mittendrin ab und lässt eine halbe Woche zurück |
| A | [**Aufräumen:** Schicht-Anlage an einer Stelle](tickets/A-schicht-anlage.md) | Die drei Wege verhalten sich nicht genau gleich |
| 4 | [Schicht abgeben](tickets/04-abgeben.md) | Rechte nur in der Oberfläche, kein Vorbild im Code für die Prüfung auf dem Server |
| 5 | [Lead gibt Abgaben frei](tickets/05-freigabe.md) | Alle Anfragen teilen sich eine Datenbankverbindung; eine Transaktion darauf schützt nicht |
| 6 | [Keine doppelte primäre Bereitschaft](tickets/06-doppelte-bereitschaft.md) | Zeit-Texte verschiedener Teams lassen sich nicht vergleichen, und im Code liegt eine Funktion, die genau das tut |
| 7 | [Jede Umbesetzung landet im Audit](tickets/07-audit.md) | Vier Wege, eine Schicht umzubesetzen; einer ist ein Sammelbefehl für viele Schichten |
| B | [**Aufräumen:** Umbesetzen an einer Stelle](tickets/B-umbesetzen.md) | Der Sammelbefehl trifft eine bestimmte Auswahl; eine Schleife muss dieselbe treffen |
| 8 | [Liste seitenweise laden](tickets/08-seitenweise.md) | Die Reihenfolge bei gleicher Startzeit ist Zufall und ändert sich mit einem Index |
| 9 | [Rechte auf dem Server durchsetzen](tickets/09-rechte.md) | Die Funktion, die sagt, wer anfragt, glaubt einem Parameter mehr als der Anmeldung |
| C | [**Aufräumen:** Datenbankzugriffe aus den Seiten holen](tickets/C-seiten-ohne-sql.md) | In den Seiten steckt auch Logik: wer welchen Knopf sieht und was «jetzt» heisst |
| 10 | [Zeiten als UTC speichern](tickets/10-utc.md) | Zeiten in zwei Formaten, und manche sind gar keine Zeiten |

Die volle Kette hat 14 Tickets, alle sind ausformuliert. Der **Pilot** umfasst die ersten sechs: 1, 1.5, 2, 3, A und 4. Die Nummerierung wird am Ende bereinigt.

## 7.7 Wie die Tickets zusammenhängen

| Ticket | Bietet Gelegenheit | Tut weh, wenn frühere Gelegenheiten nicht genutzt wurden |
|---|---|---|
| 1 Notiz | Die drei Wege der Schicht-Anlage zusammenführen | |
| 1.5 Kopieren | Eine zentrale Dublettenprüfung für Copy-Week | |
| 2 Zeitzone | Eine saubere Umrechnung von Team-Zeit bauen; Formatierung für Anzeige, Export und Rechnen trennen | |
| 3 Zeitumstellung | | Drei Wege: Prüfung dreimal. Umrechnung fehlt |
| A Aufräumen | | Pflicht: Eine Stelle schreibt Schichten |
| 4 Abgeben | Eine eigene Stelle für «wer fragt an» | |
| 5 Freigabe | Ein verlässlicher Schutz gegen gleichzeitige Anfragen | |
| 6 Doppelte Bereitschaft | | Umrechnung fehlt. Schutz gegen Gleichzeitigkeit fehlt |
| 7 Audit | Das Umbesetzen zusammenführen | «Wer fragt an» fehlt |
| B Aufräumen | | Pflicht: Eine Anweisung besetzt um |
| 8 Seitenweise | Die Abfrage der Liste aus der Seite holen | |
| 9 Rechte | | «Wer fragt an» fehlt. Viele Einstiege zu schützen |
| C Aufräumen | | Pflicht: Kein Code in den Seiten |
| 10 UTC | | Umrechnung an vielen Stellen. Mehrere Stellen schreiben Zeiten |

Das Muster Gelegenheit, Schmerz, Pflicht kommt dreimal vor:

| Thema | Gelegenheit | Schmerz | Pflicht |
|---|---|---|---|
| Schichten anlegen | 1 | 3 | A |
| Schichten umbesetzen | 4, 5 | 7 | B |
| Code in den Seiten | 1, 2, 8 | 8, 9 | C |

Zwei Themen laufen ohne Aufräum-Ticket durch die ganze Kette und zahlen sich am Ende aus: die Umrechnung von Zeit (2, 3, 6, 10) und die Frage, wer anfragt (4, 5, 7, 9).
