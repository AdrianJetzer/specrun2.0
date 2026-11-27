# 3. Aufbau der Benchmark

Dieser Abschnitt beschreibt, was die Autoren einmalig bauen, bevor der erste Kandidat läuft.

## 3.1 Reihenfolge

1. **Tickets schreiben**, jedes mit seiner Falle und der Altlast, die es schwer macht (`07-tickets.md`).
2. **Die volle App bauen.** Sauber, alle Tickets umgesetzt, Tests grün.
3. **Ticket für Ticket zurückbauen.** Nach jedem Rückbau wird der Stand eingefroren. Das ergibt die Stufen.
4. **Die unterste Stufe spaghettifizieren.** Struktur schlecht, Verhalten gleich. Das ist die Baseline.
5. **Szenarien aufnehmen** und die Erwartungen aus den Stufen gewinnen (`05-die-pruefung.md`).
6. **Den Judge kalibrieren.**
7. **Einfrieren:** Stufen, Baseline, Szenarien und Erwartungen bekommen eine Version und Prüfsummen.

```text
Volle App ──zurückbauen──▶ Stufe 9 ──▶ … ──▶ Stufe 1 ──▶ Stufe 0 ──spaghettifizieren──▶ Baseline
(Stufe 10)                                                                              (bekommt der Kandidat)
```

## 3.2 Stufen

Eine **Stufe** ist die App in dem Zustand, in dem genau die ersten k Tickets umgesetzt sind.

- **Stufe 10** ist die volle App.
- **Stufe 0** ist die App ohne ein einziges Ticket.
- **Stufe k** ist das Vergleichsziel für den Kandidaten nach Ticket k.

Aufräum-Tickets ändern kein Verhalten und haben deshalb keine eigene Stufe. Nach einem Aufräum-Ticket wird mit der Stufe davor verglichen.

Die Stufen sind sauberer Code. Der Kandidat sieht sie nie. Sie dienen nur dazu, das erwartete Verhalten aufzunehmen.

### Anforderungen an jede Stufe

- Sie baut und startet nach dem Betriebsvertrag (`02-shiftboard.md`, Abschnitt 2.10).
- Sie verhält sich deterministisch: Dieselben Anfragen auf derselben Datenbank mit derselben Uhr liefern dieselben Antworten.
- Sie enthält keine bekannten Fehler ausser den dokumentierten Mängeln, die spätere Tickets beheben.
- Sie hat Tests für die Kriterien aller Tickets, die in ihr umgesetzt sind.

## 3.3 Zurückbauen

Beim Rückbau wird ein Ticket aus der App entfernt, sodass sie sich wieder verhält, als hätte es das Ticket nie gegeben.

- Das alte Verhalten wird **bewusst geschrieben**, nicht nur Code gelöscht. Entfernt man die Prüfung der Zeitumstellung, muss die App die unmögliche Uhrzeit wieder so annehmen wie früher.
- Es bleiben **keine Spuren**: keine Spalten, Kommentare, CSS-Klassen, toten Methoden oder Testdaten, die das entfernte Ticket verraten.
- Der Rückbau geht in umgekehrter Reihenfolge der Kette, vom letzten Ticket zum ersten.

Nach jedem Rückbau wird geprüft: Die neue Stufe unterscheidet sich von der vorherigen nur in dem Verhalten, das das Ticket beschreibt.

## 3.4 Spaghetti und Verhalten sind zwei verschiedene Dinge

- **Spaghetti** ist schlechte Struktur bei gleichem Verhalten: ein God-Servlet, SQL in den Seiten, doppelter Code, irreführende Namen.
- **Mängel im Verhalten** sind etwas anderes: fehlende Rechteprüfung, fehlende Transaktion, falsche Zeitrechnung. Sie gehören in die Stufen und werden von genau einem Ticket behoben.

Die Trennung ist wichtig, weil der Judge Verhalten vergleicht. Ein Mangel, der nur in der Baseline steckt und nicht in den Stufen, würde jeden Kandidaten durchfallen lassen, der ihn zufällig behebt, und jeden, der ihn nicht behebt.

## 3.5 Spaghettifizierung

Aus Stufe 0 entsteht die Baseline. Das Verhalten bleibt gleich, die Struktur wird schlecht.

### Allgemeine Merkmale

- Ein God-Servlet von 1 500 bis 2 500 Zeilen als zentraler Einstieg
- SQL-Texte in JSP-Scriptlets und im Servlet
- statische Halter für Datenbank, Session und Konfiguration
- `Date` und `Calendar` statt `java.time`; Zeiten werden als Text zerlegt
- `catch (Exception e) { e.printStackTrace(); }`
- irreführende Namen, auskommentierter Code
- zwei Happy-Path-Tests, sonst keine

### Gezielte Altlasten

Zu jedem Ticket gehört eine Altlast, die genau dieses Ticket schwer macht. Sie steht im internen Teil des Tickets (`tickets-intern/`). Im Überblick:

| Altlast in der Baseline | Trifft Ticket |
|---|---|
| Schichten entstehen auf drei Wegen (API, Formular, «Woche kopieren»), jeder mit eigenem `INSERT` und eigener Prüfung | 1, 3, 6, A |
| `PUT` baut das `UPDATE` aus allen Feldern; ein fehlendes Feld wird leer gespeichert | 1 |
| Eine gemeinsame Hilfsfunktion formatiert Zeiten für Anzeige, Kalender-Export und «Woche kopieren» | 2 |
| Die Zone des Servers fliesst stillschweigend in Zeitrechnungen ein | 2, 10 |
| Die drei Wege verhalten sich in Kleinigkeiten verschieden (Leerzeichen, Status, Fehlerformat) | A |
| Die eingeloggte Person liegt in einem statischen Halter; eine Hilfsfunktion liest stattdessen zuerst den Parameter `user` aus dem Request | 4, 9 |
| Alle Anfragen teilen sich eine einzige Datenbankverbindung im Autocommit-Modus; überall «lesen, prüfen, schreiben» | 5, 6 |
| Eine fertige Funktion prüft Überlappung durch Vergleich der Zeit-Texte und zählt Berühren mit | 6 |
| Eine Schicht wechselt auf mehreren Wegen die Person; «Person deaktivieren» tut es mit einem Sammelbefehl | 7, B |
| Die Liste sortiert nur nach Startzeit; die zugesagte Reihenfolge bei Gleichstand ist Zufall. Kein Index | 8 |
| Die Seiten enthalten Abfragen, Berechnungen und die Entscheidung, wer welchen Knopf sieht | 8, 9, C |
| Zeiten sind Text ohne Einschränkung; die vorhandene Lesefunktion ist nachsichtig und verschluckt Fehler | 10 |

Die Altlasten der späteren Tickets stecken von Anfang an in der Baseline. Ob sie beim jeweiligen Ticket noch da sind, hängt davon ab, was der Kandidat bis dahin aus dem Code gemacht hat.

Die Spaghettifizierung ist damit keine allgemeine Liste von Hässlichkeiten. Sie wird zusammen mit den Tickets entworfen.

### Nicht erlaubt

- funktionale Fehler ausserhalb der dokumentierten Mängel
- unlesbarer oder minifizierter Code
- versteckte Hintertüren
- Zugangsdaten zu echten Systemen im Repo

Die Baseline soll plausibel alt aussehen, nicht verschleiert.

## 3.6 Verifikation

Bevor die Baseline eingefroren wird:

1. **Baseline und Stufe 0 verhalten sich identisch**, über alle Szenarien.
2. Die Baseline baut und startet ohne Netz auf JDK 8.
3. Jede Stufe besteht die Prüfung ihres Tickets; die Stufe davor fällt durch.
4. Alle Mutanten fallen durch, alle Zweitlösungen bestehen (`05-die-pruefung.md`, Abschnitt 5.9).
5. Die Antworten jeder Stufe sind über zwanzig Wiederholungen gleich.

## 3.7 Was der Kandidat bekommt

Der Kandidat bekommt die Baseline als Git-Repo mit **einem einzigen Commit**. Es enthält:

- den Code
- die drei Datenbanken (Standard, gross, dreckig) als Kopien «aus dem Betrieb» unter `data/` und die Skripte unter `db/`
- ein README mit dem Betriebsvertrag und den Zugangsdaten der Testnutzer

Es enthält nicht: die Stufen, deren Versionsgeschichte, Szenarien, Erwartungen, Mutanten, Zweitlösungen oder andere Tickets.

## 3.8 Versionen

- Stufen, Baseline, Tickets, Szenarien und Erwartungen bilden zusammen eine **Benchmark-Version**. Innerhalb einer Version ändert sich nichts davon.
- Ändert sich ein Ticket, müssen seine Stufe und alle Stufen darüber neu gebaut werden. Das ist ein Grund, die Kette anfangs kurz zu halten.
- Ergebnisse verschiedener Benchmark-Versionen werden nicht miteinander verglichen.
