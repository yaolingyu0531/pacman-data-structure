@echo off
setlocal
cd /d "%~dp0"
rem Locate the portable JDK kept beside the project if JAVA_HOME is not set.
if not defined JAVA_HOME (
  if exist "..\_tools\jdk\jdk-21.0.13.1+2\bin\java.exe" (
    for %%I in ("..\_tools\jdk\jdk-21.0.13.1+2") do set "JAVA_HOME=%%~fI"
  )
)
call "scripts\build.cmd"
if errorlevel 1 (
  echo Build failed.
  pause
  exit /b 1
)
if defined JAVA_HOME (
  "%JAVA_HOME%\bin\java.exe" -Dfile.encoding=UTF-8 -cp out app.Game
) else (
  java -Dfile.encoding=UTF-8 -cp out app.Game
)
