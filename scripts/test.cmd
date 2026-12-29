@echo off
setlocal
cd /d "%~dp0.."
call "%~dp0build.cmd"
if errorlevel 1 exit /b %errorlevel%
set "JAVAC=javac"
set "JAVA=java"
if defined JAVA_HOME set "JAVAC=%JAVA_HOME%\bin\javac.exe"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java.exe"
"%JAVAC%" -encoding UTF-8 -cp out -d out tests\DataStructureTests.java tests\GameSmokeTest.java tests\UiRenderTest.java
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" exit /b %RESULT%
"%JAVA%" -Dfile.encoding=UTF-8 -cp out DataStructureTests
if errorlevel 1 exit /b %errorlevel%
"%JAVA%" -Djava.awt.headless=true -Dpacman.noSound=true -Dfile.encoding=UTF-8 -cp out GameSmokeTest
if errorlevel 1 exit /b %errorlevel%
echo All tests passed.
exit /b 0
