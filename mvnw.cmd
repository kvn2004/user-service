@REM Apache Maven Wrapper script for Windows
@REM https://maven.apache.org/wrapper/
@ECHO OFF

SET MAVEN_PROJECTBASEDIR=%~dp0

IF NOT "%JAVA_HOME%"=="" GOTO OkJHome
FOR %%i IN (java.exe) DO SET "JAVA_EXE=%%~$PATH:i"
IF NOT "%JAVA_EXE%"=="" GOTO foundJavaFromPath
ECHO Error: JAVA_HOME is not set and no 'java' command could be found in your PATH.
EXIT /B 1
:foundJavaFromPath
SET JAVA_EXE=java.exe
GOTO OkJHome
:OkJHome
SET JAVA_EXE=%JAVA_HOME%\bin\java.exe
IF EXIST "%JAVA_EXE%" GOTO CheckMvnWrapper
ECHO Error: JAVA_HOME is set but does not point to a valid Java installation.
EXIT /B 1

:CheckMvnWrapper
SET MVNW_REPOURL=https://repo.maven.apache.org/maven2
SET MAVEN_WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar
SET MAVEN_WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties
SET WRAPPER_VERSION=3.3.2

FOR /F "usebackq tokens=1,2 delims==" %%A IN ("%MAVEN_WRAPPER_PROPERTIES%") DO (
    IF "%%A"=="distributionUrl" SET DISTRIBUTION_URL=%%B
)

SET MAVEN_USER_HOME=%USERPROFILE%\.m2\wrapper
SET M2_HOME=%MAVEN_USER_HOME%\dists\apache-maven-3.9.9

IF EXIST "%M2_HOME%\bin\mvn.cmd" GOTO RunMaven

ECHO Downloading Apache Maven 3.9.9...
IF NOT EXIST "%MAVEN_USER_HOME%\dists\apache-maven-3.9.9" MKDIR "%MAVEN_USER_HOME%\dists\apache-maven-3.9.9"
SET DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip
SET TEMP_ZIP=%TEMP%\apache-maven-3.9.9-bin.zip

powershell -Command "Invoke-WebRequest -Uri '%DOWNLOAD_URL%' -OutFile '%TEMP_ZIP%'"
powershell -Command "Expand-Archive -Path '%TEMP_ZIP%' -DestinationPath '%MAVEN_USER_HOME%\dists' -Force"
DEL "%TEMP_ZIP%"

:RunMaven
"%M2_HOME%\bin\mvn.cmd" %*
