#!/bin/sh
# compiles and starts CampusRoute (needs JDK 11 or newer)
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src src/campusroute/Main.java \
    && java -cp out campusroute.Main "$@"
