@echo off
setlocal
call "%~dp0env-java.cmd"
cd /d "%~dp0LAB4_DHSocket"
call mvn -B -ntp package
if errorlevel 1 (
 pause
 exit /b 1
)
java -cp "target/classes;target/test-classes" week_04.Lab4SelfTest
pause
