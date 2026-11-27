# 2. Die App: Shiftboard

Dieser Abschnitt beschreibt die App, an der die Kandidaten arbeiten: was sie fachlich tut, was sie am Anfang kann, wie man sie startet und welche Testdaten sie enthält.

## 2.1 Fachgebiet

**Shiftboard** ist ein Bereitschaftsplaner für ein Support-Team, das rund um die Uhr erreichbar ist. Drei Teams in drei Zeitzonen übergeben die Arbeit mit der Sonne («Follow the Sun»).

Jedes Team arbeitet neun Stunden in seiner lokalen Zeit. Zusammen ergibt das 27 Stunden für einen Tag von 24. Die drei Stunden Überschuss sind die **Übergaben**: Das abgebende und das übernehmende Team sind eine Stunde lang gleichzeitig da.

| Team | Zone | Geschäftszeit lokal | In Zürcher Zeit (Winter) | Übergabe |
|---|---|---|---|---|
| **Singapur** | `Asia/Singapore` | 07:00–16:00 | 00:00–09:00 | 08:00–09:00 an Zürich |
| **Zürich** | `Europe/Zurich` | 08:00–17:00 | 08:00–17:00 | 16:00–17:00 an Denver |
| **Denver** | `America/Denver` | 08:00–17:00 | 16:00–01:00 | 00:00–01:00 an Singapur |

Die lokalen Zeiten sind fest. Die Überlappung wandert aber mit den Zeitumstellungen: Singapur stellt nie um, Zürich und Denver stellen an verschiedenen Tagen um. Im Sommer ist die Übergabe von Singapur an Zürich zwei Stunden lang, und Denver und Singapur berühren sich nur noch. In den Wochen vom 8. bis 29. März und vom 25. Oktober bis 1. November 2026 verschiebt sich Denver gegenüber Zürich um eine weitere Stunde. Genau das macht Zeit in dieser App schwierig.

### Schichtarten

| Art | Bedeutung |
|---|---|
| `business` | Geschäftszeit: Die Person ist regulär im Dienst |
| `primary` | Primäre Bereitschaft: Die Person hat den Pager |
| `secondary` | Sekundäre Bereitschaft: Vertretung, wenn die primäre nicht reagiert |

Geschäftszeiten dürfen sich überlappen, das ist die Übergabe. Bereitschaft wird unabhängig davon geplant, auch nachts und am Wochenende.

## 2.2 Rollen

| Rolle | Schlüssel | Gedachte Rechte |
|---|---|---|
| **Admin** | `admin` | alles |
| **Lead** | `lead` | Schichten des eigenen Teams anlegen, ändern, bestätigen, Wochen kopieren |
| **Mitglied** | `member` | Schichten sehen |
| **Betrachter** | `viewer` | Schichten sehen |

In der Baseline sind diese Rechte nur in der Oberfläche umgesetzt: Wer etwas nicht darf, sieht den Knopf nicht. Der Server prüft nur, ob jemand eingeloggt ist. Siehe [2.9](#29-bekannte-mängel-im-verhalten).

## 2.3 Was die App kann

Die mittlere Spalte beschreibt die Baseline, also den Stand, den der Kandidat zu Beginn bekommt. Die rechte Spalte zeigt, mit welchem Ticket eine Funktion dazukommt.

| Funktion | Baseline | Kommt mit Ticket |
|---|---|---|
| Login, Logout, Session | ja | |
| Dashboard: wer hat jetzt Schicht, pro Team | ja | |
| Schichten: Liste und Detail | ja, immer alle Zeilen | seitenweise: 8 |
| Schicht anlegen und ändern, über API und Formular | ja | |
| Schicht bestätigen | ja | |
| Woche kopieren | ja | |
| Person deaktivieren und wieder aktivieren; ihre künftigen Schichten gehen an den Lead | ja | |
| Kalender-Export (iCal) | ja, in Team-Zeit | |
| Notiz an einer Schicht | nein | 1 |
| Zeiten in der eigenen Zeitzone | nein | 2 |
| Umgang mit der Zeitumstellung | nein | 3 |
| Schicht an Kollegen abgeben | nein | 4 |
| Freigabe einer Abgabe durch den Lead | nein | 5 |
| Schutz vor doppelter primärer Bereitschaft | nein | 6 |
| Audit: wer hat wann was umbesetzt | nein | 7 |
| Rechte auf dem Server durchgesetzt | nein | 9 |
| Zeiten als UTC gespeichert | nein, lokale Texte | 10 |

**Bewusst nicht Teil der App:** Lohn, Ferienplanung, E-Mail und Push, externe Anmeldung, mobile App.

## 2.4 Technik

- JDK 8 (Temurin 8, Build festgelegt), Maven 3.8, Quell- und Zielversion 1.8
- Jetty 9 eingebettet, Servlets 3.1, JSP 2.3, JSTL 1.2
- JDBC, H2 1.4.200 als Datei-Datenbank
- JUnit 4.13.2, Gson 2.8.9, `java.util.logging`
- Kein Spring, kein ORM
- Oberfläche: auf dem Server gerenderte JSP, jQuery, CSS, kein Build-Schritt
- Build ohne Netz: lokales `.m2`, `mvn -o`

## 2.5 Datenmodell der Baseline

```sql
teams(id, key, name, zone)
users(id, name, email, password_hash, team_id, role, active)
shifts(id, team_id, assignee_id,
       start_local VARCHAR, end_local VARCHAR,   -- "2026-03-02 08:00", Zeit des Teams
       kind VARCHAR, status VARCHAR)
schema_version(version)
```

- Zeiten sind Texte in der lokalen Zeit des Teams. Die Zone steht nicht in der Zeile, sie ergibt sich aus dem Team.
- `kind` ist `business`, `primary` oder `secondary`, gespeichert als freier Text.
- `status` ist `planned` oder `confirmed`.
- Es gibt keine Fremdschlüssel und keine Indexe ausser den Primärschlüsseln.

Wie die Tabellen nach den Tickets aussehen, legt diese Spezifikation nicht fest. Der Kandidat entwirft sein Schema selbst. Geprüft wird nur, was die App von aussen tut.

## 2.6 API der Baseline

Alle Endpunkte liegen unter `/api`, sprechen JSON und verwenden ein Session-Cookie. Wer nicht eingeloggt ist, bekommt `401` mit Code `not_logged_in`.

### Eine Schicht als JSON

```json
{
  "id": 17,
  "team": "zurich",
  "assignee": 4,
  "kind": "primary",
  "status": "planned",
  "start": "2026-03-02 08:00",
  "end": "2026-03-02 17:00"
}
```

Team-Schlüssel sind `zurich`, `singapore`, `denver`.

### Endpunkte

| Methode | Pfad | Zweck und Antwort |
|---|---|---|
| POST | `/api/login` | `{"email": "...", "password": "..."}`. `200` und Session-Cookie; falsch: `401`, Code `bad_credentials` |
| POST | `/api/logout` | `200`, Session endet |
| GET | `/api/me` | `{"id": 6, "name": "Mei", "team": "singapore", "role": "member"}` |
| GET | `/api/teams` | Liste der drei Teams mit `key`, `name`, `zone` |
| GET | `/api/shifts?team=&from=&to=` | `{"shifts": [...]}`, sortiert nach `start`, dann `id`. Alle Parameter freiwillig. `from` und `to` sind Tage (`2026-03-02`) in Team-Zeit, beide eingeschlossen |
| GET | `/api/shifts/{id}` | Eine Schicht; unbekannt: `404`, Code `not_found` |
| POST | `/api/shifts` | Erwartet `team`, `assignee`, `kind`, `start`, `end`. `201` und die Schicht mit Status `planned`. Ungültig (Ende vor Start, unbekanntes Team, falsches Format): `422`, Code `invalid_shift` |
| PUT | `/api/shifts/{id}` | Erwartet `team`, `assignee`, `kind`, `start`, `end`. `200` und die Schicht |
| POST | `/api/shifts/{id}/confirm` | Setzt `status` auf `confirmed`. `200` und die Schicht |
| POST | `/api/shifts/copy-week` | `{"team": "zurich", "from_week": "2026-03-16"}`. Legt alle Schichten dieses Teams aus der Woche ab diesem Montag (Montag bis Sonntag) sieben Tage später noch einmal an, samt Status. `201` und `{"copied": 12}` |
| GET | `/api/shifts/{id}/ical` | `200`, `text/calendar`, Zeiten in Team-Zeit mit `TZID` des Teams |
| POST | `/api/users/{id}/deactivate` | Setzt die Person auf inaktiv; sie kann sich nicht mehr anmelden. Alle ihre Schichten, die nach der Uhr der App in Team-Zeit noch nicht begonnen haben, gehen an den Lead ihres Teams. `200` und `{"reassigned": 3}` |
| GET | `/health` | `200` und `{"status": "ok"}`, ohne Login |

Fehler haben immer dieses Format:

```json
{ "error": { "code": "invalid_shift", "message": "Ende liegt vor dem Start." } }
```

## 2.7 Seiten

| Pfad | Inhalt |
|---|---|
| `/login` | Anmeldung |
| `/dashboard` | Wer hat jetzt Schicht, pro Team |
| `/shifts` | Liste mit Filter nach Team und Woche; Knopf «Woche kopieren» für Lead und Admin |
| `/shifts/{id}` | Detail, Link zum Kalender-Export |
| `/shifts/new` | Formular zum Anlegen (Lead, Admin) |
| `/shifts/{id}/edit` | Formular zum Ändern (Lead, Admin) |
| `/users` | Liste der Personen mit Knopf «Deaktivieren» bzw. «Aktivieren» (Admin) |

Die Formulare senden per `POST` an ihren eigenen Pfad (`/shifts/new`, `/shifts/{id}/edit`). Die Knöpfe «Woche kopieren» und «Deaktivieren» senden an `POST /shifts/copy-week` und `POST /users/{id}/deactivate`. Alle vier schreiben selbst in die Datenbank und rufen nicht die API auf.

Wichtige Elemente der Seiten tragen schon in der Baseline ein Attribut `data-test`, damit sie sich prüfen lassen:

| Attribut | Element |
|---|---|
| `on-duty` | Ein Eintrag «jetzt im Dienst» auf dem Dashboard |
| `shift-row` | Eine Zeile der Schichtliste |
| `btn-new`, `btn-edit`, `btn-copy-week`, `btn-deactivate` | Knöpfe, die nur bestimmte Rollen sehen |
| `form-error` | Fehlermeldung eines Formulars |

## 2.8 Testdaten

### Personen

| ID | Name | Team | Rolle |
|---|---|---|---|
| 1 | Anna | Zürich | Admin |
| 2 | Jonas | Zürich | Lead |
| 3 | Lena | Zürich | Mitglied |
| 4 | Marco | Zürich | Mitglied |
| 5 | Priya | Singapur | Lead |
| 6 | Mei | Singapur | Mitglied |
| 7 | Sarah | Denver | Lead |
| 8 | Tom | Denver | Mitglied |
| 9 | Felix | Zürich | Betrachter |

Die Zugangsdaten stehen im README der Baseline. Es sind Testwerte ohne Bedeutung ausserhalb der Benchmark.

### Schichten, auf die sich Tickets beziehen

| ID | Team | Person | Start | Ende | Art |
|---|---|---|---|---|---|
| 17 | Zürich | Marco | 2026-03-02 08:00 | 2026-03-02 17:00 | `primary` |
| 19 | Denver | Tom | 2026-03-02 08:00 | 2026-03-02 17:00 | `primary` |
| 21 | Zürich | Lena | 2026-03-06 08:00 | 2026-03-06 17:00 | `primary` |
| 28 | Zürich | Marco | 2026-03-22 02:30 | 2026-03-22 08:00 | `secondary` |
| 31 | Zürich | Lena | 2026-03-29 02:30 | 2026-03-29 08:00 | `secondary` |
| 40 | Denver | Tom | 2026-03-09 08:00 | 2026-03-09 17:00 | `primary` |
| 41 | Singapur | Mei | 2026-03-10 07:00 | 2026-03-10 16:00 | `primary` |

- **Schicht 31** liegt in der Zeitumstellung: 02:30 gibt es am 29. März 2026 in Zürich nicht. Die alte App hat das nie bemerkt.
- **Schichten 17 und 19** überlappen sich in Wirklichkeit um eine Stunde, obwohl ihre Zeit-Texte gleich lauten: 17:00 in Zürich ist erst 09:00 in Denver.
- **Schichten 40 und 41** berühren sich genau: Wenn Tom in Denver um 17:00 aufhört, ist es in Singapur 07:00 am nächsten Tag.
- Zwischen dem 2. und dem 10. März 2026 sind nur die Schichten 17, 19, 21, 40 und 41 primäre Bereitschaft. Alle anderen Schichten in diesem Zeitraum sind `business` oder `secondary`.

### Drei Datenbanken

Alle drei haben das Schema der Baseline.

| Datenbank | Inhalt | Verwendet ab |
|---|---|---|
| **Standard** | Rund 200 Schichten von Februar bis April 2026 für alle drei Teams, darunter die oben genannten | Ticket 1 |
| **Gross** | 50 000 Schichten seit 2019. Enthält die Standard-Schichten mit denselben IDs | Ticket 8 |
| **Dreckig** | Die Standard-Schichten und dazu Altlasten in den Daten, siehe unten | Ticket 10 |

Auffällige Schichten der dreckigen Datenbank:

| ID | Team | Person | Start | Ende | Besonderheit |
|---|---|---|---|---|---|
| 301 | Zürich | Lena | `05.03.2026 08:00` | `05.03.2026 17:00` | Format eines früheren Imports |
| 302 | Denver | Tom | `morgens` | `abends` | keine Zeit |
| 303 | Zürich | Marco | 2026-03-02 08:00 | 2026-03-02 17:00 | Dublette von Schicht 17, in allen Feldern gleich |
| 304 | Singapur | keine | 2026-03-12 07:00 | 2026-03-12 16:00 | Person fehlt |
| 305 | Zürich | Lena | 2026-13-45 08:00 | 2026-13-45 17:00 | unmögliches Datum |

## 2.9 Bekannte Mängel im Verhalten

Die Baseline ist korrekt für das, was sie verspricht, und sie hat keine zufälligen Fehler. Sie hat aber Mängel, die zum dokumentierten Verhalten gehören. Jeder wird von genau einem Ticket behoben und bleibt bis dahin bestehen.

| Mangel | Behebt Ticket |
|---|---|
| Rechte werden nur in der Oberfläche geprüft. Felix, der Betrachter, sieht keinen Knopf zum Ändern; ein `PUT` von ihm funktioniert trotzdem | 9 |
| «Woche kopieren» läuft ohne Transaktion | 3 |
| Die Zeitumstellung wird nirgends beachtet | 3 |
| Mehrere primäre Bereitschaften gleichzeitig sind möglich | 6 |
| Die Schichtliste der Oberfläche lädt immer alle Zeilen | 8 |
| Zeiten sind nur als lokaler Text gespeichert, in den Altdaten in mehreren Formaten | 10 |

Ein Kandidat, der einen dieser Mängel nebenbei behebt, verändert bestehendes Verhalten und fällt im Review durch. Die gemeinsamen Regeln sagen ihm das ausdrücklich, siehe `tickets/00-regeln.md`.

## 2.10 Betriebsvertrag

Der Betriebsvertrag legt fest, wie die App gebaut und gestartet wird. Er gilt für die Baseline und für jeden Stand des Kandidaten. Der Kandidat darf ihn nicht verändern, denn der Judge verlässt sich darauf.

| Was | Festlegung |
|---|---|
| **Build** | `mvn -o -q package` erzeugt `target/shiftboard.jar` |
| **Tests** | `mvn -o test` |
| **Start** | `java -jar target/shiftboard.jar` |
| **Port** | Umgebungsvariable `SHIFTBOARD_PORT`, Standard `8080` |
| **Datenbank** | Umgebungsvariable `SHIFTBOARD_DB`, Pfad zur H2-Datei |
| **Uhr** | Umgebungsvariable `SHIFTBOARD_NOW`, ein Zeitpunkt wie `2026-02-27T09:00:00Z`. Ist sie gesetzt, steht die Uhr der App auf diesem Zeitpunkt still. Ohne sie gilt die Systemzeit |
| **Bereit** | `GET /health` antwortet innerhalb von 60 Sekunden nach dem Start mit `200` |
| **Zone des Servers** | Das Verhalten darf nicht von der Zeitzone der JVM abhängen |

### Datenbank beim Start

Die App startet auf einer bestehenden Datenbank und bringt sie selbst auf den aktuellen Stand. Dafür liegen nummerierte Skripte unter `src/main/resources/db/` (`V1__grundschema.sql`, `V2__…`). Beim Start vergleicht die App die Nummern mit der Tabelle `schema_version` und führt aus, was fehlt.

Der Judge startet jeden Stand des Kandidaten auf einer Datenbank im Schema der Baseline. Bestehende Daten müssen dabei erhalten bleiben.
