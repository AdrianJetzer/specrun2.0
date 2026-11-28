#!/bin/sh
cd "$(dirname "$0")" || exit 1
: "${SHIFTBOARD_PORT:=8080}"
export SHIFTBOARD_PORT
export SHIFTBOARD_DB="tcp://localhost:9092/./shiftboard"
export SHIFTBOARD_NOW="${SHIFTBOARD_NOW:-2026-02-27T09:00:00Z}"
echo "Shiftboard gegen H2 auf tcp://localhost:9092"
exec java -jar shiftboard.jar
