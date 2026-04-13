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
@REM

@if "%DEBUG%" == "" @echo off
@setlocal

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@REM Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@REM Download maven if not present
if not exist "%APP_HOME%\.mvn\wrapper\maven-wrapper.jar" (
    echo Downloading Maven 3.9.0...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "& {Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.1.1/maven-wrapper-3.1.1.jar' -OutFile '%APP_HOME%\.mvn\wrapper\maven-wrapper.jar'; if ($LASTEXITCODE -ne 0) {exit 1}}"
    if errorlevel 1 (
        echo Failed to download Maven wrapper
        exit /b 1
    )
)

@REM Execute Maven
"%JAVA_HOME%\bin\java.exe" -classpath "%APP_HOME%\.mvn\wrapper\maven-wrapper.jar" "-Dmaven.home=%APP_HOME%\.mvn" "-Dmaven.multiModuleProjectDirectory=%APP_HOME%" org.apache.maven.wrapper.MavenWrapperMain %*

:end
endlocal & exit /b %ERRORLEVEL%
