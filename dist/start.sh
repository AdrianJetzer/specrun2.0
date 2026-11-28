#!/bin/sh
cd "$(dirname "$0")" || exit 1
: "${SHIFTBOARD_PORT:=8080}"
: "${SHIFTBOARD_DB:=$(pwd)/data/shiftboard}"
: "${SHIFTBOARD_NOW:=2026-02-27T09:00:00Z}"
export SHIFTBOARD_PORT SHIFTBOARD_DB SHIFTBOARD_NOW
echo "Shiftboard: http://localhost:$SHIFTBOARD_PORT"
echo "Datenbank: $SHIFTBOARD_DB"
exec java -jar shiftboard.jar
