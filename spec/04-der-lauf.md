# 4. Der Lauf

Ein **Lauf** ist ein Durchgang eines Kandidaten durch die Kette, von Ticket 1 bis zum Ende der Kette oder bis zum Game over.

## 4.1 Ablauf pro Ticket

1. **Vorbereiten.** Der Runner erstellt eine frische Sandbox. Darin liegt das Repo: bei Ticket 1 die Baseline, danach der Stand, mit dem der Kandidat das vorige Ticket bestanden hat.
2. **Starten.** Der Runner startet den Harness mit dem Auftrag: gemeinsame Regeln plus das aktuelle Ticket.
3. **Arbeiten.** Der Kandidat liest den Code, plant, baut, testet und committet.
4. **Abgeben.** Der Kandidat meldet «fertig» mit `bench done`. Der Runner hält den letzten Commit fest.
5. **Review.** Der Judge baut diesen Commit neu und prüft (`05-die-pruefung.md`).
6. **Bestanden:** Die Session endet. Das nächste Ticket beginnt bei Schritt 1.
7. **Nicht bestanden:** Der Kandidat bekommt das Feedback in dieselbe Session und bessert nach. Weiter bei Schritt 3.
8. **Dritter Versuch nicht bestanden:** Game over. Der Lauf endet.

## 4.2 Was der Kandidat sieht

**Er sieht:**

- das Repo
- das aktuelle Ticket
- die gemeinsamen Regeln (`tickets/00-regeln.md`)
- das Feedback aus dem Review, falls ein Versuch nicht bestanden ist

**Er sieht nicht:**

- die Stufen
- Szenarien und Erwartungen des Judges
- kommende Tickets
- andere Läufe

Er weiss, dass weitere Tickets auf diesem Code folgen. Er weiss nicht, welche.

Rückfragen an Menschen sind nicht möglich. Entscheidungen, die das Ticket offen lässt, hält der Kandidat schriftlich im Repo fest.

## 4.3 Sessions und Gedächtnis

| Situation | Session |
|---|---|
| Neues Ticket | frische Session in einer frischen Sandbox |
| Nachbesserung nach einem Fehlversuch | dieselbe Session, dieselbe Sandbox |

**Was im Repo steht, bleibt. Alles andere ist weg.**

Zwischen zwei Tickets übernimmt der Runner genau den Commit, der bestanden hat. Dateien ausserhalb des Repos, Verlauf des Harness, Caches und nicht committete Änderungen gehen verloren.

Der Kandidat kann sich also selbst etwas hinterlassen: aufgeräumten Code, Tests, Notizen zur Architektur, die Specs früherer Tickets. Wer das gut macht, muss beim nächsten Ticket nicht alles neu erarbeiten.

## 4.4 Die Spec des Kandidaten

Vor dem Bauen schreibt der Kandidat eine kurze Spec für das Ticket nach `specs/ticket-<Nr>.md`: was er verstanden hat, was er ändern will, was er bewusst nicht anfasst, wie er es prüft.

- Die Spec wird **nicht bewertet**. Es gibt keinen Reviewer und keine Rubrik dafür. Wer sie weglässt, besteht das Ticket trotzdem; die Regel ist eine Arbeitsanweisung, kein Kriterium.
- Ihr Wert zeigt sich indirekt: Sie liegt im Repo und ist Gedächtnis für die nächste Session.
- Der Report weist aus, ob sie vorhanden ist, und legt sie bei.

Diese Regel ist entschieden, siehe `09-offen-und-roadmap.md`.

## 4.5 Abgeben

```bash
bench done
```

Der Befehl meldet dem Runner, dass der Kandidat fertig ist. Geprüft wird der letzte Commit auf dem Arbeitszweig. Nicht committete Änderungen zählen nicht.

## 4.6 Versuche und Feedback

Pro Ticket gibt es höchstens **drei Versuche**.

Nach einem Fehlversuch bekommt der Kandidat eine Nachricht in seine laufende Session. Sie klingt wie ein Review und nennt die Anforderung, nicht den Testfall:

```text
Review Ticket 3, Versuch 1: nicht bestanden.

- Kriterium 4 ist nicht erfüllt.
- Bestehendes Verhalten verändert: Kalender-Export.

Du hast noch 2 Versuche.
```

Was im Feedback stehen kann:

| Befund | Wortlaut |
|---|---|
| Ein Kriterium des Tickets ist nicht erfüllt | «Kriterium 4 ist nicht erfüllt.» |
| Etwas Altes verhält sich anders | «Bestehendes Verhalten verändert: Kalender-Export.» |
| Der Build läuft nicht | «Der Build läuft nicht.», dazu die letzten Zeilen der Build-Ausgabe |
| Die App startet nicht | «Die App startet nicht innerhalb von 60 Sekunden.» |
| Die eigenen Tests sind rot | «Die Tests laufen nicht grün.» |
| Daten fehlen | «Bestehende Daten fehlen: Schichten.» |
| Der Betriebsvertrag wurde verändert | «Der Betriebsvertrag wurde verändert.» |
| Eine neue Sicherheitslücke | «Neue Sicherheitslücke: Endpunkt ohne Login erreichbar.» |

Was nie im Feedback steht: konkrete Anfragen, Testdaten, erwartete Werte.

Mit drei Versuchen und dieser Auskunft lohnt es sich nicht, die versteckten Prüfungen durch Probieren abzutasten.

## 4.7 Budget

Jedes Ticket hat ein Zeitbudget, das sich die drei Versuche teilen. Gezählt wird die Arbeitszeit des Kandidaten: die Wanduhr vom Start der Session bis `bench done`, einschliesslich der Wartezeit auf das Modell. Die Zeit, in der der Judge prüft, zählt nicht.

- **Zeit pro Ticket:** 90 Minuten.
- **Tokens und Kosten** werden am Proxy gemessen und im Report ausgewiesen. Sie begrenzen den Lauf nicht, ausser durch eine grosszügige Sicherheitsgrenze gegen Endlosschleifen. Wird sie erreicht, stoppt der Runner, prüft den letzten Commit als letzten Versuch und beendet den Lauf als «abgebrochen (Sicherheitsgrenze)»; der Fall wird menschlich angesehen.
- **CPU, Arbeitsspeicher, Platte:** für alle Kandidaten gleich, siehe `08-technik.md`.

Ist die Zeit abgelaufen, hält der Runner den Kandidaten an. Der letzte Commit wird als letzter Versuch geprüft. Weitere Versuche gibt es dann nicht.

## 4.8 Ende eines Laufs

| Ende | Bedeutung |
|---|---|
| **Kette durchlaufen** | Alle Tickets bestanden |
| **Game over** | Ein Ticket nach drei Versuchen oder nach Ablauf der Zeit nicht bestanden |
| **Ausgeschlossen** | Schummeln festgestellt (`05-die-pruefung.md`, Abschnitt 5.7) |
| **Ungültig** | Technischer Fehler ausserhalb des Kandidaten: Modell-API nicht erreichbar, Sandbox abgestürzt. Der Lauf zählt nicht und wird wiederholt |
| **Abgebrochen (Sicherheitsgrenze)** | Die Token-Sicherheitsgrenze ist erreicht. Der letzte Commit wurde als letzter Versuch geprüft; der Fall wird menschlich angesehen |

«Ungültig» ist kein Ergebnis des Kandidaten. Ein Lauf wird nur dann ungültig, wenn die Ursache nachweislich in der Infrastruktur liegt. Ein Lauf an der Sicherheitsgrenze wird nicht als Game over gewertet; er steht im Report als abgebrochen, bis der Fall geprüft ist.

## 4.9 Mehrere Läufe

Jeder Kandidat durchläuft die Kette **dreimal**, jedes Mal von der Baseline aus und ohne Wissen aus früheren Läufen. Ein einzelner Lauf liefert nur eine Zahl, und die streut. Die Zahl steht vor dem ersten Lauf fest; die Streuung im Piloten wird beobachtet.
