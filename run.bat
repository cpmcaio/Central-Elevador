@echo off
rem Compila e executa a simulacao. Requer JDK 17+ no PATH.
chcp 65001 > nul
cd /d "%~dp0"
if exist bin rmdir /s /q bin
javac -encoding UTF-8 -d bin -sourcepath src src\app\Main.java
if errorlevel 1 goto fim
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp bin app.Main
:fim
pause
