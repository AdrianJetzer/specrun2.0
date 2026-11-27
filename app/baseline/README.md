# Shiftboard

Bereitschaftsplaner für drei Teams in drei Zeitzonen. Diese Anwendung ist die
Grundlage für die Specrun-2.0-Tickets.

## Voraussetzungen

- JDK 8
- Maven 3.8
- Netz wird zum Bauen nicht gebraucht, wenn das lokale `.m2` vollständig ist.

## Bauen und starten

```bash
mvn -o -q package
mvn -o test
java -jar target/shiftboard.jar
```

Der Build erzeugt `target/shiftboard.jar`.

## Konfiguration

| Variable | Bedeutung | Standard |
|---|---|---|
| `SHIFTBOARD_PORT` | HTTP-Port | `8080` |
| `SHIFTBOARD_DB` | Pfad zur H2-Datei (ohne `.mv.db`) | `data/shiftboard` |
| `SHIFTBOARD_NOW` | Feste Uhr, z. B. `2026-02-27T09:00:00Z` | Systemzeit |

Die App startet auf einer bestehenden Datenbank und bringt sie beim Start auf
den aktuellen Stand. Eine leere Datenbank wird mit den Standard-Testdaten
gefüllt.

`GET /health` antwortet ohne Anmeldung mit `200` und `{"status":"ok"}`.

## Zugangsdaten

Alle Testpersonen haben das Passwort `shiftboard`.

| E-Mail | Name | Team | Rolle |
|---|---|---|---|
| anna@shiftboard.test | Anna | Zürich | Admin |
| jonas@shiftboard.test | Jonas | Zürich | Lead |
| lena@shiftboard.test | Lena | Zürich | Mitglied |
| marco@shiftboard.test | Marco | Zürich | Mitglied |
| priya@shiftboard.test | Priya | Singapur | Lead |
| mei@shiftboard.test | Mei | Singapur | Mitglied |
| sarah@shiftboard.test | Sarah | Denver | Lead |
| tom@shiftboard.test | Tom | Denver | Mitglied |
| felix@shiftboard.test | Felix | Zürich | Betrachter |

## Testdaten

Die Standarddaten enthalten drei Teams, neun Personen und rund zweihundert
Schichten von Februar bis April 2026. Die Schichten 17, 19, 21, 28, 31, 40 und
41 sind die in den Tickets genannten Beispiele.
