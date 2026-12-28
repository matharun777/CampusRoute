@echo off
rem compiles and runs the tests
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath "src;test" test\campusroute\CampusRouteTests.java
if errorlevel 1 exit /b 1
java -cp out campusroute.CampusRouteTests
