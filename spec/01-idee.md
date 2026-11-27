# 1. Die Idee

## 1.1 Zweck

Specrun 2.0 ist ein Benchmark für KI-Agenten auf bestehendem Code (Brownfield). Er misst nicht, ob ein Agent eine neue App bauen kann. Er misst, ob ein Agent eine alte, gewachsene Anwendung **sicher ändern** kann, Ticket für Ticket, ohne dabei kaputt zu machen, was schon läuft.

Das Produkt ist nicht der aufgeräumte Code. Das Produkt ist die **Erlaubnis**, den Agenten einzusetzen.

## 1.2 Die Idee in drei Sätzen

Ein KI-Agent bekommt eine alte App und arbeitet eine Reihe von Tickets ab, eines nach dem anderen, auf seinem eigenen Code. Nach jedem Ticket prüft ein unabhängiger Judge zwei Dinge: Funktioniert das Neue, und steht das Alte noch? Wer ein Ticket nach drei Versuchen nicht schafft, ist draussen.

Das Ergebnis ist eine Zeile:

> Kam bis Ticket 6, davon 4 im ersten Anlauf.

## 1.3 Die Teile

| Teil | Was es ist |
|---|---|
| **Shiftboard** | Eine absichtlich alte Java-8-Anwendung: ein Bereitschaftsplaner für drei Teams in drei Zeitzonen |
| **Die Kette** | Eine feste Folge von Tickets, von leicht nach schwer, dazwischen Aufräum-Tickets |
| **Der Kandidat** | Ein KI-Agent (Harness × Modell), der die Kette abarbeitet |
| **Der Judge** | Eine unabhängige Prüfinstanz, die nach jedem Ticket den Stand des Kandidaten neu baut und prüft |
| **Der Runner** | Ein Skript, das den Lauf steuert: starten, stoppen, einsammeln. Er urteilt nicht |

## 1.4 Der Ablauf im Überblick

```text
Baseline ──▶ Ticket 1 ──▶ Review ──bestanden──▶ Ticket 2 ──▶ Review ──▶ …
                            │
                            └─ nicht bestanden ──▶ Feedback ──▶ nachbessern (höchstens 3 Versuche)
                                                                     │
                                                                     └─ dritter Fehlversuch ──▶ Game over
```

1. Der Kandidat startet auf der Baseline mit Ticket 1.
2. Er arbeitet, committet und meldet «fertig».
3. Der Judge baut den Stand neu und prüft.
4. Bestanden: Das nächste Ticket beginnt, in einer frischen Session, auf dem eigenen Code.
5. Nicht bestanden: Der Kandidat bekommt Feedback wie aus einem Review und bessert nach.
6. Nach dem dritten Fehlversuch endet der Lauf.

## 1.5 Warum es so gebaut ist

**Der Kandidat lebt mit seinem eigenen Code.** Wer eine Änderung nur hineinmurkst, bekommt die Rechnung zwei Tickets später. Wer aufräumt, hat es danach leichter. Das ist der Kern von Brownfield, und ein einzelnes Ticket kann ihn nicht zeigen.

**Review nach jedem Ticket, wie im echten Leben.** Ein Entwickler gibt seine Arbeit ab, sie geht ins Review, und erst wenn sie in Ordnung ist, kommt das nächste Ticket. Kommt sie zurück, bessert er nach.

**Game over statt Teilpunkte.** Eine Erlaubnis ist ja oder nein. Wer an einem Ticket scheitert, bekommt das nächste nicht.

**Jedes Ticket in einer frischen Session.** So werden Agenten heute eingesetzt. Das Gedächtnis ist das, was im Repo liegt: Code, Tests, Notizen, Specs. Wer nichts hinterlässt, fängt jedes Mal bei null an.

**Bestanden oder nicht, keine Punkte.** Zwei Fragen pro Ticket, beide müssen stimmen. Es gibt keine Gewichte, die man verstehen oder verteidigen müsste.

**Aufräum-Tickets zwischen den Feature-Tickets.** In echten Teams gibt es Tickets, die nichts Neues bringen, sondern Ordnung schaffen. Sie stehen hier ausdrücklich in der Kette.

## 1.6 Rollen

| Rolle | Wer | Aufgabe | Sieht |
|---|---|---|---|
| **Autor** | Mensch mit Assistent | Tickets, App, Stufen, Baseline, Judge, Kalibration | alles |
| **Kandidat** | KI-Agent (Harness × Modell) | Tickets bearbeiten: lesen, planen, bauen, testen, abgeben | Repo, aktuelles Ticket, gemeinsame Regeln, Review-Feedback |
| **Runner** | Skript, kein Agent | Lauf steuern, Sandbox, Budget, Artefakte einsammeln | alles Technische, fällt kein Urteil |
| **Judge** | Skripte in eigenem Container, ohne Modell | Stand neu bauen, prüfen, Feedback formulieren | Repo des Kandidaten, Szenarien, Erwartungen |
| **Mensch** | Betreiber | Stichproben, Entscheid bei Verdacht auf Schummeln | alles |

Der Kandidat ist ein Harness mit einem Modell, nicht ein einzelner Modellaufruf. Intern darf er Subagenten, Planer und eigene Reviewer einsetzen.

## 1.7 Was Specrun nicht misst

- Ob ein Agent eine neue App von null bauen kann.
- Gestaltung und Bedienbarkeit der Oberfläche.
- Arbeit in sehr grossen Codebasen. Shiftboard ist klein genug, dass ein Agent alles lesen kann.
- Zusammenarbeit mit Menschen. Der Kandidat kann keine Rückfragen stellen; Entscheidungen hält er schriftlich fest.
