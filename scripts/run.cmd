@echo off
setlocal
cd /d "%~dp0.."
set "JAVA=java"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java.exe"
if not exist out\app\Game.class call "%~dp0build.cmd"
if errorlevel 1 exit /b %errorlevel%
"%JAVA%" -Dfile.encoding=UTF-8 -cp out app.Game
