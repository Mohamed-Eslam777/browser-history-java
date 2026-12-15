@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out -sourcepath src\main\java src\main\java\browserhistory\Main.java
if errorlevel 1 exit /b 1
javac -d out -cp out -sourcepath src\test\java src\test\java\browserhistory\BrowserHistoryTest.java src\test\java\browserhistory\TextTest.java
if errorlevel 1 exit /b 1
echo Build OK
