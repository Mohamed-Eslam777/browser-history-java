@echo off
cd /d "%~dp0"
if not exist out\browserhistory\Main.class call .\build.bat
if errorlevel 1 exit /b 1
java -cp out browserhistory.Main
exit /b %errorlevel%
