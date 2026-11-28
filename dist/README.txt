Shiftboard — portable Version
=============================

Voraussetzungen
---------------
Java 8 muss installiert sein. Prüfen mit:

    java -version

Die App braucht kein Maven und kein Internet. Alles Nötige steckt in
shiftboard.jar.


Empfohlener Start (ein Prozess, eingebettete Datenbank)
------------------------------------------------------
Windows:   start.bat
macOS/Linux: ./start.sh

Dann öffnen: http://localhost:8080

Die Datenbank ist in diesem Modus eingebettet (H2-Datei). Es gibt keinen
separaten Datenbank-Prozess; Web-App und Datenbank laufen zusammen.


Getrennte Datenbank (optional)
------------------------------
Wenn Web-App und Datenbank als zwei Prozesse laufen sollen:

1. start-db.bat        (Windows)  oder  ./start-db.sh   (macOS/Linux)
2. start-with-db.bat   (Windows)  oder  ./start-with-db.sh

Die Datenbank lauscht dann auf tcp://localhost:9092. Zuerst die Datenbank
starten, dann die App. Beide Fenster offen lassen.

Hinweis: Der H2-Server hat keine Anmeldung und ist nur für localhost gedacht.


Daten und Zurücksetzen
----------------------
Die Datenbank liegt unter:

    data/shiftboard.mv.db

Beim ersten Start wird sie automatisch angelegt und mit den Testdaten gefüllt
(3 Teams, 9 Personen, rund 200 Schichten).

Zum Zurücksetzen die App stoppen und die Dateien unter data/ löschen.
Beim nächsten Start wird neu angelegt.

Im getrennten Modus liegt die Datenbank im gleichen data/-Ordner; die
Datenbank zuerst stoppen.


Uhr und Testdaten
-----------------
Die Testdaten reichen von Februar bis April 2026. Damit die App beim Start
sinnvolle „Jetzt“-Ansichten zeigt, ist die Uhr auf 2026-02-27 09:00 UTC
festgesetzt (SHIFTBOARD_NOW).

Für echte Zeit vor dem Start in der Konsole:

    set SHIFTBOARD_NOW=
    start.bat

bzw. unter macOS/Linux:

    SHIFTBOARD_NOW= ./start.sh

Dann sind die Testdaten allerdings historisch; Dashboard und aktuelle Woche
können leer wirken.


Port ändern
-----------
Windows:

    set SHIFTBOARD_PORT=8081
    start.bat

macOS/Linux:

    SHIFTBOARD_PORT=8081 ./start.sh


Anmeldung
---------
Alle Testpersonen haben das Passwort: shiftboard

    anna@shiftboard.test    Admin, Zürich
    jonas@shiftboard.test   Lead, Zürich
    lena@shiftboard.test    Mitglied, Zürich
    marco@shiftboard.test   Mitglied, Zürich
    priya@shiftboard.test   Lead, Singapur
    mei@shiftboard.test     Mitglied, Singapur
    sarah@shiftboard.test   Lead, Denver
    tom@shiftboard.test     Mitglied, Denver
    felix@shiftboard.test   Betrachter, Zürich


Wenn Java nicht gefunden wird
-----------------------------
Java 8 installieren und dafür sorgen, dass java im PATH liegt. Alternativ in
start.bat den vollständigen Pfad zu java.exe eintragen, z.B.:

    "C:\Program Files\Java\jre1.8.0_xxx\bin\java.exe" -jar shiftboard.jar


Hinweis
-------
Diese Verteilung ist für den lokalen Gebrauch und zum Ausprobieren gedacht,
nicht für den produktiven Betrieb.
