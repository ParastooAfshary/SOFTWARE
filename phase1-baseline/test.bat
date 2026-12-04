@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\main\java\*.java > sources.txt
dir /s /b src\test\java\*.java > tests.txt
powershell -NoProfile -Command "(Get-Content sources.txt,tests.txt).Replace('\','/') | Set-Content -Encoding ASCII all-sources.txt"
javac -encoding UTF-8 -d out @all-sources.txt
if errorlevel 1 exit /b 1
java -cp out com.onlinestore.SmokeTest
if errorlevel 1 exit /b 1
java -cp out com.onlinestore.SolidContractTest