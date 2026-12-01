@echo off
setlocal
call "%~dp0env-java.cmd"
cd /d "%~dp0LAB4_DHSocket"
call mvn -B -ntp clean package
pause
