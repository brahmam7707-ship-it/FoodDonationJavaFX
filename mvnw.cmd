@echo off
setlocal
set "MAVEN_VERSION=3.9.16"
set "MAVEN_HOME=%~dp0.tools\apache-maven-%MAVEN_VERSION%"
set "MAVEN_ZIP=%~dp0.tools\apache-maven-%MAVEN_VERSION%-bin.zip"
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
  echo Downloading Apache Maven %MAVEN_VERSION% for this project...
  if not exist "%~dp0.tools" mkdir "%~dp0.tools"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://dlcdn.apache.org/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile '%MAVEN_ZIP%'"
  if errorlevel 1 exit /b 1
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%MAVEN_ZIP%' -DestinationPath '%~dp0.tools' -Force"
  if errorlevel 1 exit /b 1
)
call "%MAVEN_HOME%\bin\mvn.cmd" -Dmaven.repo.local="%~dp0.tools\repository" %*
exit /b %errorlevel%
