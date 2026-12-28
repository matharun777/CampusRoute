@echo off
rem compiles and starts CampusRoute (needs JDK 11 or newer)
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\campusroute\Main.java
if errorlevel 1 (
    pause
    exit /b 1
)
java -cp out campusroute.Main %*
