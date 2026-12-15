@echo off
cd /d "%~dp0"
call .\build.bat
if errorlevel 1 exit /b 1
set FAILED=0
java -cp out browserhistory.BrowserHistoryTest
if errorlevel 1 set FAILED=1
java -cp out browserhistory.TextTest
if errorlevel 1 set FAILED=1
exit /b %FAILED%
