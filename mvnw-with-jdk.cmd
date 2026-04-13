@echo off
setlocal EnableDelayedExpansion
REM Usa el JDK de IntelliJ/Cursor en .jdks si JAVA_HOME no está bien definido.
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" goto :run

if exist "%USERPROFILE%\.jdks\openjdk-26\bin\java.exe" (
  set "JAVA_HOME=%USERPROFILE%\.jdks\openjdk-26"
  goto :run
)
if exist "%USERPROFILE%\.jdks\openjdk-21\bin\java.exe" (
  set "JAVA_HOME=%USERPROFILE%\.jdks\openjdk-21"
  goto :run
)

echo ERROR: No se encontro java.exe en .jdks ni JAVA_HOME valido.
echo Instala un JDK o define JAVA_HOME a la carpeta del JDK (la que contiene \bin).
exit /b 1

:run
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo Using JAVA_HOME=%JAVA_HOME%
call "%~dp0mvnw.cmd" %*
exit /b %ERRORLEVEL%
