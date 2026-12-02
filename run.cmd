@echo off
setlocal
cd /d "%~dp0"

set "OMIS_JAVA=java.exe"
set "OMIS_MAVEN=mvn.cmd"
set "OMIS_LOCAL_REPO="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "OMIS_JAVA=%JAVA_HOME%\bin\java.exe"
for /d %%D in (".tools\jdk\jdk-*") do if exist "%%~fD\bin\java.exe" (
    set "JAVA_HOME=%%~fD"
    set "OMIS_JAVA=%%~fD\bin\java.exe"
)
for /d %%D in (".tools\maven\apache-maven-*") do if exist "%%~fD\bin\mvn.cmd" (
    set "OMIS_MAVEN=%%~fD\bin\mvn.cmd"
    set "OMIS_LOCAL_REPO=-Dmaven.repo.local=.tools/repository"
)

set "OMIS_JAR=target\model-marketplace-1.0.0.jar"
if not exist "%OMIS_JAR%" (
    call "%OMIS_MAVEN%" %OMIS_LOCAL_REPO% -B -ntp -DskipTests package
    if errorlevel 1 exit /b 1
)

"%OMIS_JAVA%" -jar "%OMIS_JAR%" %*
exit /b %errorlevel%
