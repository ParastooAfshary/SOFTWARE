@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\main\java\*.java > sources.txt
powershell -NoProfile -Command "(Get-Content sources.txt).Replace('\','/') | ForEach-Object { '""' + $_ + '""' } | Set-Content -Encoding ASCII sources.txt"
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1
java -cp out com.onlinestore.Main