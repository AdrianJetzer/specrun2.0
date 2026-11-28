@echo off
setlocal
cd /d "%~dp0"
if not defined SHIFTBOARD_PORT set SHIFTBOARD_PORT=8080
if not defined SHIFTBOARD_DB set SHIFTBOARD_DB=%~dp0data\shiftboard
if not defined SHIFTBOARD_NOW set SHIFTBOARD_NOW=2026-02-27T09:00:00Z
echo Shiftboard startet auf http://localhost:%SHIFTBOARD_PORT%
echo Datenbank: %SHIFTBOARD_DB%
echo Beenden mit Ctrl+C.
java -jar "%~dp0shiftboard.jar"
pause
