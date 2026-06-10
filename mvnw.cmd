@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM Begin all REM://www.telegraphy.com/
@echo off

@REM Set the current directory to the location of this script
set MAVEN_PROJECTBASEDIR=%~dp0

@setlocal

set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_PROPERTIES="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties"

@REM Extension to allow automatically downloading the maven-wrapper.jar from Maven-Repo
@REM If the wrapper jar does not exist, try to download it
if not exist %WRAPPER_JAR% (
    echo Downloading Maven Wrapper...
    
    @REM Use PowerShell to download
    powershell -Command "&{"^
        "$webclient = new-object System.Net.WebClient;"^
        "$wrapperUrl = (Get-Content %WRAPPER_PROPERTIES% | Select-String 'wrapperUrl' | ForEach-Object { ($_ -split '=')[1] });"^
        "Write-Host 'Downloading from:' $wrapperUrl;"^
        "$webclient.DownloadFile($wrapperUrl, '%WRAPPER_JAR:"=%');"^
        "}"
    
    if not exist %WRAPPER_JAR% (
        echo ERROR: Could not download Maven Wrapper jar
        echo Attempting alternative download method...
        
        @REM Try using Invoke-WebRequest as fallback
        powershell -Command "Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar' -OutFile '%WRAPPER_JAR:"=%'"
    )
)

@REM Determine Maven home from wrapper properties
for /f "usebackq tokens=1,2 delims==" %%A in (%WRAPPER_PROPERTIES%) do (
    if "%%A"=="distributionUrl" set MVNW_DIST_URL=%%B
)

@REM Setup Maven repo location
if "%MAVEN_USER_HOME%" == "" (
    set MAVEN_USER_HOME=%USERPROFILE%\.m2
)

set MAVEN_HOME=%MAVEN_USER_HOME%\wrapper\dists\apache-maven-3.9.9

@REM Check if Maven is already downloaded
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Downloading Apache Maven 3.9.9...
    
    @REM Create temp directory for download
    set TEMP_DIR=%TEMP%\maven-wrapper-download
    if not exist "%TEMP_DIR%" mkdir "%TEMP_DIR%"
    
    set MAVEN_ZIP=%TEMP_DIR%\apache-maven-3.9.9-bin.zip
    
    @REM Download Maven zip
    powershell -Command "Invoke-WebRequest -Uri '%MVNW_DIST_URL%' -OutFile '%MAVEN_ZIP%'"
    
    if not exist "%MAVEN_ZIP%" (
        echo ERROR: Failed to download Maven
        exit /b 1
    )
    
    @REM Extract Maven
    echo Extracting Maven...
    if not exist "%MAVEN_HOME%" mkdir "%MAVEN_HOME%"
    powershell -Command "Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%MAVEN_USER_HOME%\wrapper\dists' -Force"
    
    @REM The zip extracts to a subdirectory, move contents
    if exist "%MAVEN_USER_HOME%\wrapper\dists\apache-maven-3.9.9" (
        echo Maven extracted successfully
    )
    
    @REM Clean up
    del "%MAVEN_ZIP%" 2>nul
    rmdir "%TEMP_DIR%" 2>nul
)

@REM Set JAVA_HOME if not set
if "%JAVA_HOME%" == "" (
    for /f "delims=" %%i in ('where java 2^>nul') do (
        if not defined JAVA_CMD set JAVA_CMD=%%i
    )
) else (
    set JAVA_CMD=%JAVA_HOME%\bin\java
)

@REM Run Maven
set MAVEN_CMD=%MAVEN_HOME%\bin\mvn.cmd

if exist "%MAVEN_CMD%" (
    "%MAVEN_CMD%" %*
) else (
    echo ERROR: Maven not found at %MAVEN_CMD%
    echo Please check your internet connection and try again
    exit /b 1
)
