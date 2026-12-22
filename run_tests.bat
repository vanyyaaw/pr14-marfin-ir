@echo off
setlocal
cd /d "%~dp0"
if exist "..\.jdk\bin\java.exe" set "JAVA_HOME=%~dp0..\.jdk"
if exist "..\.maven\bin\mvn.cmd" (
  call "..\.maven\bin\mvn.cmd" test %*
) else (
  call mvn test %*
)
exit /b %errorlevel%
