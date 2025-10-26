@echo off
REM Change directory to the location of this script
cd /d "%~dp0"

REM Run the Java app using the JAR
java -jar HostelApp.jar
pause
