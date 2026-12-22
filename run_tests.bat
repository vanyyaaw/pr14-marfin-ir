@echo off
setlocal
chcp 65001 >nul
set "MAVEN_OPTS=%MAVEN_OPTS% -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8"
cd /d "%~dp0"
if exist "..\.jdk\bin\java.exe" set "JAVA_HOME=%~dp0..\.jdk"
if exist "..\.maven\bin\mvn.cmd" (
  call "..\.maven\bin\mvn.cmd" test %*
) else (
  call mvn test %*
)
exit /b %errorlevel%
