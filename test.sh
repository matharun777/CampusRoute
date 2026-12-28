#!/bin/sh
# compiles and runs the tests
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src:test test/campusroute/CampusRouteTests.java \
    && java -cp out campusroute.CampusRouteTests
