@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements. See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership. The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License. You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied. See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script (only-script, simplified)
@REM
@REM Le .mvn/wrapper/maven-wrapper.properties para descobrir qual Maven baixar.
@REM Baixa em %USERPROFILE%\.m2\wrapper\dists e executa o mvn.cmd com os argumentos.
@REM ----------------------------------------------------------------------------

@echo off
setlocal EnableExtensions EnableDelayedExpansion

set "MVNW_DIR=%~dp0"
set "PROPS_FILE=%MVNW_DIR%.mvn\wrapper\maven-wrapper.properties"

if not exist "%PROPS_FILE%" (
    echo [ERRO] Nao encontrado: %PROPS_FILE%
    exit /b 1
)

set "DIST_URL="
for /f "usebackq tokens=1,* delims==" %%A in ("%PROPS_FILE%") do (
    if /i "%%A"=="distributionUrl" set "DIST_URL=%%B"
)

if "%DIST_URL%"=="" (
    echo [ERRO] distributionUrl nao encontrado em %PROPS_FILE%
    exit /b 1
)

REM Extrai o nome do arquivo (ex: apache-maven-3.9.9-bin.zip)
for %%F in ("%DIST_URL%") do set "DIST_FILE=%%~nxF"
REM Nome do diretorio dentro do zip (ex: apache-maven-3.9.9)
set "DIST_NAME=%DIST_FILE:-bin.zip=%"

set "WRAPPER_HOME=%USERPROFILE%\.m2\wrapper\dists\%DIST_NAME%"
set "MVN_EXEC=%WRAPPER_HOME%\%DIST_NAME%\bin\mvn.cmd"

if exist "%MVN_EXEC%" goto runMaven

echo Baixando Apache Maven a partir de %DIST_URL% ...
if not exist "%WRAPPER_HOME%" mkdir "%WRAPPER_HOME%"

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12;" ^
    "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%WRAPPER_HOME%\%DIST_FILE%' -UseBasicParsing"

if errorlevel 1 (
    echo [ERRO] Falha ao baixar Maven
    exit /b 1
)

echo Extraindo Maven ...
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "Expand-Archive -LiteralPath '%WRAPPER_HOME%\%DIST_FILE%' -DestinationPath '%WRAPPER_HOME%' -Force"

if errorlevel 1 (
    echo [ERRO] Falha ao extrair Maven
    exit /b 1
)

del /q "%WRAPPER_HOME%\%DIST_FILE%" >nul 2>&1

if not exist "%MVN_EXEC%" (
    echo [ERRO] Maven nao foi instalado corretamente em %WRAPPER_HOME%
    exit /b 1
)

:runMaven
call "%MVN_EXEC%" %*
exit /b %ERRORLEVEL%
