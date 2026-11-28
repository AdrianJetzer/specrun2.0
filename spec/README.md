# Specrun 2.0 — Spezifikation

**Status:** Entwurf
**Version:** 2.0.0-draft
**Datum:** 2026-11-27
**Arbeitstitel der App:** Shiftboard

---

## In drei Sätzen

Ein KI-Agent bekommt eine alte, gewachsene App und arbeitet eine Reihe von Tickets ab, eines nach dem anderen, auf seinem eigenen Code. Nach jedem Ticket prüft ein unabhängiger Judge zwei Dinge: Funktioniert das Neue, und steht das Alte noch? Wer ein Ticket nach drei Versuchen nicht schafft, ist draussen.

Das Ergebnis ist eine Zeile:

> Kam bis Ticket 5, davon 4 im ersten Anlauf.

**Leitsatz:** Greenfield ist die Demo. Brownfield ist der Job.

---

## Wie man diese Spezifikation liest

Wer fünf Minuten hat, liest `01-idee.md`. Wer ein Ticket schreiben will, liest `07-tickets.md` und ein Beispiel aus `tickets/`.

| Datei | Inhalt |
|---|---|
| [01-idee.md](01-idee.md) | Zweck, Idee, Rollen, Überblick über den Ablauf |
| [02-shiftboard.md](02-shiftboard.md) | Die App: Fachgebiet, Funktionen, Datenmodell, API, Testdaten, Betriebsvertrag |
| [03-aufbau-der-benchmark.md](03-aufbau-der-benchmark.md) | Wie Stufen und Baseline entstehen: bauen, zurückbauen, spaghettifizieren |
| [04-der-lauf.md](04-der-lauf.md) | Was der Kandidat bekommt, Sessions, Versuche, Feedback, Budget |
| [05-die-pruefung.md](05-die-pruefung.md) | Wie der Judge prüft, No-Gos, Schummeln, Kalibration |
| [06-ergebnis-und-report.md](06-ergebnis-und-report.md) | Ergebniszeile, Code-Kurve, Report |
| [07-tickets.md](07-tickets.md) | Regeln für Tickets, Fallen, Aufräum-Tickets, die Kette |
| [08-technik.md](08-technik.md) | Sandbox, Runner, Artefakte, Verzeichnisse, Lauf-Konfiguration |
| [09-offen-und-roadmap.md](09-offen-und-roadmap.md) | Entscheidungen, Werte, Roadmap |
| [10-glossar.md](10-glossar.md) | Begriffe |

| Ordner | Inhalt |
|---|---|
| [tickets/](tickets/) | Die Tickets, wie der Kandidat sie bekommt, und die gemeinsamen Regeln |
| [tickets-intern/](tickets-intern/) | Pro Ticket: Falle, Altlast in der Baseline, typische Fehler, Mutanten, Rückbau |
| [bilder/](bilder/) | Drei Bilder zur Spezifikation, je als HTML-Quelle und als PNG |

---

## Die Spezifikation in drei Bildern

**1. Der Lauf:** wie ein Kandidat durch die Kette geht.

![Der Lauf](bilder/01-der-lauf.png)

**2. Stufen und Prüfung:** woher der Judge weiss, was richtig ist.

![Stufen und Prüfung](bilder/02-stufen-und-pruefung.png)

**3. Die Kette:** die Tickets und warum Aufräumen sich lohnt. (Das Bild zeigt den Stand vor Ticket 1.5; die Endnummerierung folgt.)

![Die Kette](bilder/03-die-kette.png)

---

## Stand

| Teil | Stand |
|---|---|
| Konzept, Lauf, Prüfung, Ergebnis | festgelegt |
| Shiftboard: Baseline (Funktionen, API, Testdaten) | festgelegt, soweit die Tickets es brauchen |
| Alle 13 Tickets (1, 1.5, 2, 3, 4, 5, 7, 8, 9, 10, A, B, C) | ausformuliert, mit internen Unterlagen |
| Pilot | die ersten sechs Tickets: 1, 1.5, 2, 3, A, 4 |
| Die 17 Fragen | alle entschieden am 2026-11-27, siehe `09-offen-und-roadmap.md` |
| Budgets, Zahl der Läufe, Rolle der Kandidaten-Spec | entschieden am 2026-11-27, siehe `09-offen-und-roadmap.md` |
| Code von App, Judge und Runner | App und Baseline existieren; Judge und Runner sind Autorenwerkzeuge und nicht öffentlich |
