@echo off
setlocal
cd /d "%~dp0"
echo H2-Datenbank startet auf tcp://localhost:9092 (baseDir data)
echo Beenden mit Ctrl+C.
java -cp "%~dp0shiftboard.jar" org.h2.tools.Server -tcp -tcpPort 9092 -baseDir data -ifNotExists
pause
