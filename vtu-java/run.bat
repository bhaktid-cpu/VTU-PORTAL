@echo off
cd /d "%~dp0"
javac -d out -sourcepath src src/portal/Main.java
if errorlevel 1 exit /b 1
java -cp out portal.Main
