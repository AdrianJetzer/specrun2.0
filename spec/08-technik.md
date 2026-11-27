# 8. Technik: Sandbox, Runner, Artefakte

## 8.1 Sandbox des Kandidaten

- **Ein Container pro Ticket**, nie wiederverwendet. Nachbesserungen laufen im selben Container wie der erste Versuch.
- Das Image ist per Digest festgelegt und enthält JDK 8, Maven, ein lokales `.m2` für den Build ohne Netz, den Harness und den Befehl `bench`.
- Der Kandidat arbeitet nicht als root. Schreibbar sind nur `/workspace` (das Repo) und `/tmp`.
- Frisches Home-Verzeichnis: keine Sessions, keine Caches, kein Verlauf, keine Zugangsdaten aus früheren Tickets oder Läufen.

### Netz

- Ausgehend erreichbar ist nur die Modell-API, über einen Proxy mit fester Liste erlaubter Ziele.
- Der echte API-Schlüssel liegt beim Proxy. Der Container bekommt ein kurzlebiges Token, das nur für diesen Lauf gilt.
- Der Proxy **sperrt Werkzeuge, die der Modell-Anbieter auf seiner Seite ausführt**, etwa Web-Suche, Abruf von Webseiten oder Code-Ausführung. Über sie käme der Kandidat sonst trotz gesperrtem Netz ins Internet.
- Kein Zugriff auf den Judge, die Stufen, die Artefakte oder andere Läufe.
- Kein Docker-Socket, kein Verzeichnis des Hosts, kein Metadaten-Dienst.

### Grenzen

| Ressource | Wert |
|---|---|
| Zeit pro Ticket | 90 Minuten Arbeitszeit, geteilt über die Versuche (entschieden) |
| CPU | 4 Kerne (vorläufig) |
| Arbeitsspeicher | 8 GB (vorläufig) |
| Platte | 20 GB (vorläufig) |
| Tokens | gemessen am Proxy, nur durch eine Sicherheitsgrenze beschränkt (entschieden) |

## 8.2 Container des Judges

- Zwei Container pro Prüfung: einer für den Judge, einer für die App des Kandidaten (`05-die-pruefung.md`, Abschnitt 5.8).
- Der App-Container hat kein Netz ausser zum Judge und enthält keine Szenarien oder Erwartungen.
- Der Judge-Container hat keinen Zugriff auf ein Modell.
- Beide Images sind per Digest festgelegt.

## 8.3 Runner

Der Runner ist ein Skript, kein Agent. Er prüft Technisches: Zeit, Dateien, Prüfsummen, Rückgabewerte. Er beurteilt keine Qualität.

### Schritte pro Ticket

1. Sandbox erstellen; Repo hineinlegen.
2. Harness mit dem Auftrag starten; Ausgaben und Transkript mitschneiden.
3. Auf `bench done` oder das Ende der Zeit warten.
4. Letzten Commit festhalten; Diff, Build-Ausgabe und Tokens einsammeln.
5. Judge starten; Urteil abwarten.
6. Bestanden: Sandbox zerstören, nächstes Ticket.
7. Nicht bestanden und Versuche übrig: Feedback in die Session geben, weiter bei Schritt 3.
8. Sonst: Sandbox zerstören, Lauf beenden.

### Der Auftrag

Der Auftrag an den Kandidaten besteht aus zwei Dateien, unverändert und in dieser Reihenfolge:

1. `tickets/00-regeln.md`
2. dem aktuellen Ticket

Der Wortlaut ist Teil der Benchmark-Version. Jeder Kandidat bekommt exakt denselben Text.

### Schnittstelle in der Sandbox

```bash
bench done        # meldet «fertig»; geprüft wird der letzte Commit
```

```text
/workspace/                    das Repo
/workspace/.bench/ticket.md    das aktuelle Ticket
/workspace/.bench/regeln.md    die gemeinsamen Regeln
/workspace/.bench/review-1.md  Feedback nach Versuch 1, falls vorhanden
```

Das Verzeichnis `.bench/` gehört nicht zum Repo und wird nicht ins nächste Ticket übernommen.

### Anforderung an den Harness

Der Harness muss eine laufende Session fortsetzen können, damit das Feedback in dieselbe Session gelangt. Die Lauf-Konfiguration nennt dafür ein eigenes Kommando.

## 8.4 Artefakte

Der Runner legt alles, was in einem Lauf entsteht, unveränderlich und nach Prüfsumme adressiert ab. Nur der Runner schreibt; der Judge liest.

Pro Versuch:

- Commit und Diff zum vorigen Stand
- Build-Ausgabe und Testausgabe
- Transkript des Harness
- Tokens und Kosten, gemessen am Proxy
- Urteil, Feedback und Evidenz des Judges

Pro Ticket zusätzlich: die Messwerte der Code-Kurve.

## 8.5 Verzeichnisse

```text
specrun/
  spec/                       diese Spezifikation
  app/
    stufen/                   Git-Repo mit den Stufen (privat)
    baseline/                 die Baseline als Repo mit einem Commit
    daten/                    Datenbanken: standard, gross, dreckig
  judge/
    szenarien/                pro Ticket und für Bestehendes
    erwartungen/              aufgezeichnete Antworten pro Stufe
    mutanten/
    zweitloesungen/
    checks/                   No-Gos und Strukturkriterien
  runner/
    run.py
    sandbox/
    proxy/
    config/
  kalibration/                Ergebnisse der Kalibration pro Benchmark-Version
  laeufe/
    <lauf-id>/
      lauf.json
      ticket-03/
        versuch-1/            Commit, Diff, Ausgaben, Transkript, Urteil, Evidenz
        versuch-2/
        code-kurve.json
  reports/
```

## 8.6 Lauf-Konfiguration

```yaml
lauf_id: "2026-12-01-a"
benchmark_version: "2.0.0"

kette: ["1", "2", "3", "A", "4"]
versuche_pro_ticket: 3
laeufe: 3

kandidat:
  harness:
    name: "…"
    version: "…"
    start: "… --prompt-file {auftrag}"
    fortsetzen: "… --resume {session} --prompt-file {feedback}"
  modell:
    anbieter: "…"
    id: "…"
    stand: "…"            # Datum oder Snapshot, soweit der Anbieter einen nennt

grenzen:
  minuten_pro_ticket: 90
  cpu: 4
  speicher_gb: 8
  platte_gb: 20
  tokens_sicherheitsgrenze: 50000000   # pro Lauf; Stop → abgebrochen

sandbox:
  image: "…"
  digest: "sha256:…"

judge:
  image: "…"
  digest: "sha256:…"
  uhr: "2026-02-27T09:00:00Z"
  jvm_zone: "Pacific/Auckland"

proxy:
  erlaubt: ["modell-api.example.com"]
  gesperrte_werkzeuge: ["web_search", "web_fetch", "code_execution"]
```

## 8.7 Vergleichbarkeit und Wiederholbarkeit

- Baseline, Tickets, Regeln, Szenarien und Erwartungen sind innerhalb einer Benchmark-Version unveränderlich.
- Images, Toolchain und Harness-Version sind festgelegt. Der Stand des Modells wird festgehalten, soweit der Anbieter ihn nennt; die vom Anbieter gemeldete Modell-ID wird mitgeschnitten.
- Gleiche Grenzen und derselbe Auftrag für alle Kandidaten.
- Frische Container und kein Gedächtnis ausser dem Repo.
- Tokens und Kosten stammen vom Proxy, nicht aus Angaben des Harness.
- Drei Läufe pro Kandidat; der Report zeigt alle.
- Der Judge ist kalibriert, bevor Kandidaten laufen, und das Ergebnis der Kalibration steht im Report.
