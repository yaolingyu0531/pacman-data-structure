@echo off
setlocal
cd /d "%~dp0.."
set "JAVAC=javac"
if defined JAVA_HOME set "JAVAC=%JAVA_HOME%\bin\javac.exe"
if exist out rmdir /s /q out
mkdir out
"%JAVAC%" -encoding UTF-8 -d out -sourcepath src src\app\Game.java src\controller\GameController.java
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" exit /b %RESULT%
echo Build succeeded. Classes are in out\
exit /b 0
