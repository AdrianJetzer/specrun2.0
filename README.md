# Specrun 2.0

Ein Benchmark für KI-Agenten auf einer **gewachsenen** Java-Web-App — nicht auf
einem Greenfield-Projekt.

Ein Agent bekommt eine alte Anwendung und arbeitet eine Kette von Tickets ab,
eines nach dem anderen, auf seinem eigenen Code. Nach jedem Ticket prüft ein
unabhängiger Judge zwei Dinge:

1. **Funktioniert das Neue?** Alle Kriterien des Tickets sind erfüllt.
2. **Steht das Alte noch?** Alles, was das Ticket nicht ändert, verhält sich
   wie vorher.

Wer ein Ticket nach drei Versuchen nicht schafft, ist draussen. Das Ergebnis
ist eine Zeile, zum Beispiel:

> Kam bis Ticket 6, davon 4 im ersten Anlauf.

**Leitsatz:** Greenfield ist die Demo. Brownfield ist der Job.

---

## Was in diesem Repository liegt

| Pfad | Inhalt |
|---|---|
| [`spec/`](spec/) | Die Spezifikation: Idee, App, Stufen, Lauf, Prüfung, Report, Tickets, Technik, Glossar |
| [`spec/tickets/`](spec/tickets/) | Die Tickets, so wie der Kandidat sie bekommt |
| [`spec/bilder/`](spec/bilder/) | Drei Bilder zum Ablauf, zu Stufen und zur Kette |
| [`app/baseline/`](app/baseline/) | Die Shiftboard-Baseline: die App, auf der die Tickets aufsetzen |

Die App ist ein Bereitschaftsplaner für drei Teams in drei Zeitzonen
(Zürich, Singapur, Denver) mit Java 8, Maven und einer H2-Datenbank.

## Was hier bewusst nicht liegt

- `spec/tickets-intern/` — pro Ticket die Falle, die Altlast, typische Fehler,
  Mutanten und der Rückbau.
- `judge/` — Szenarien, Erwartungen und Kalibration.
- `runner/` — Sandbox, Harness und Artefakte.
- Golden Copies, Läufe, Reports und Benchmark-Ergebnisse.

Diese Teile gehören zum Autorenstand. Ein Kandidat soll die Erwartungen nicht
sehen.

---

## Wie man die Spezifikation liest

Wer fünf Minuten hat, beginnt mit [`spec/01-idee.md`](spec/01-idee.md).

| Wenn du … | dann lies … |
|---|---|
| verstehen willst, worum es geht | [`spec/01-idee.md`](spec/01-idee.md) |
| die App und ihre API kennenlernen willst | [`spec/02-shiftboard.md`](spec/02-shiftboard.md) |
| ein Ticket schreiben willst | [`spec/07-tickets.md`](spec/07-tickets.md) und ein Beispiel aus [`spec/tickets/`](spec/tickets/) |
| den Judge verstehen willst | [`spec/05-die-pruefung.md`](spec/05-die-pruefung.md) |
| den technischen Aufbau willst | [`spec/08-technik.md`](spec/08-technik.md) |

Die vollständige Übersicht steht in [`spec/README.md`](spec/README.md).

---

## Baseline starten

Voraussetzungen: JDK 8 und Maven 3.8.

```bash
cd app/baseline
mvn -o -q package
java -jar target/shiftboard.jar
```

Die App läuft standardmässig auf <http://localhost:8080>. Konfiguration über
`SHIFTBOARD_PORT`, `SHIFTBOARD_DB` und `SHIFTBOARD_NOW`; Details stehen in
[`app/baseline/README.md`](app/baseline/README.md).

Alle Testpersonen haben das Passwort `shiftboard`. Admin ist
`anna@shiftboard.test`; weitere Personen sind Jonas, Lena, Marco, Priya, Mei,
Sarah, Tom und Felix.

---

## Stand

- **Version:** 2.0.0-draft
- **Pilot-Kette:** Ticket 1 → 1.5 → 2 → 3 → A
- **Status:** Die Spezifikation ist ein Entwurf. Die Baseline und die
  öffentlichen Tickets sind vorhanden; Judge, Runner und Golden Copies sind
  Teil des Autorenstands und nicht öffentlich.
- Ein interner Dry Run hat die Mechanik geprüft. Ergebnisse und Erwartungen
  sind nicht Teil dieses Repositories.

## Lizenz

Noch nicht festgelegt.
