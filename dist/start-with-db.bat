@echo off
setlocal
cd /d "%~dp0"
set SHIFTBOARD_DB=tcp://localhost:9092/./shiftboard
if not defined SHIFTBOARD_PORT set SHIFTBOARD_PORT=8080
if not defined SHIFTBOARD_NOW set SHIFTBOARD_NOW=2026-02-27T09:00:00Z
echo Shiftboard startet gegen die H2-Datenbank auf tcp://localhost:9092
echo Zuerst start-db.bat ausfuehren.
java -jar "%~dp0shiftboard.jar"
pause
