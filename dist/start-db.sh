#!/bin/sh
cd "$(dirname "$0")" || exit 1
exec java -cp shiftboard.jar org.h2.tools.Server -tcp -tcpPort 9092 -baseDir data -ifNotExists
