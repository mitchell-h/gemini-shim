@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License.
@rem You may obtain a copy of the License at
@rem
@rem      https://www.apache.org/licenses/LICENSE-2.0
@rem
@rem Unless required by applicable law or agreed to in writing, software
@rem distributed under the License is distributed on an "AS IS" BASIS,
@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@rem See the License for the specific language governing permissions and
@rem limitations under the License.
@rem
@rem SPDX-License-Identifier: Apache-2.0
@rem

@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  gemini-shim startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
@rem This is normally unused
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%..

@rem Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@rem Add default JVM options here. You can also use JAVA_OPTS and GEMINI_SHIM_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS=

@rem Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if %ERRORLEVEL% equ 0 goto execute

echo. 1>&2
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH. 1>&2
echo. 1>&2
echo Please set the JAVA_HOME variable in your environment to match the 1>&2
echo location of your Java installation. 1>&2

goto fail

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%/bin/java.exe

if exist "%JAVA_EXE%" goto execute

echo. 1>&2
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME% 1>&2
echo. 1>&2
echo Please set the JAVA_HOME variable in your environment to match the 1>&2
echo location of your Java installation. 1>&2

goto fail

:execute
@rem Setup the command line

set CLASSPATH=%APP_HOME%\lib\gemini-shim-1.0-SNAPSHOT.jar;%APP_HOME%\lib\littlehorse-client-0.13.2.jar;%APP_HOME%\lib\google-genai-0.1.0.jar;%APP_HOME%\lib\slf4j-simple-2.0.12.jar;%APP_HOME%\lib\json-path-2.9.0.jar;%APP_HOME%\lib\slf4j-api-2.0.12.jar;%APP_HOME%\lib\jackson-annotations-2.17.2.jar;%APP_HOME%\lib\jackson-core-2.17.2.jar;%APP_HOME%\lib\jackson-datatype-jdk8-2.17.2.jar;%APP_HOME%\lib\jackson-databind-2.17.2.jar;%APP_HOME%\lib\commons-lang3-3.12.0.jar;%APP_HOME%\lib\oauth2-oidc-sdk-11.20.1.jar;%APP_HOME%\lib\grpc-services-1.56.1.jar;%APP_HOME%\lib\protobuf-java-util-3.23.4.jar;%APP_HOME%\lib\grpc-netty-shaded-1.56.1.jar;%APP_HOME%\lib\grpc-core-1.56.1.jar;%APP_HOME%\lib\google-auth-library-oauth2-http-1.30.1.jar;%APP_HOME%\lib\google-http-client-gson-1.45.2.jar;%APP_HOME%\lib\gson-2.12.1.jar;%APP_HOME%\lib\grpc-protobuf-1.56.1.jar;%APP_HOME%\lib\grpc-stub-1.56.1.jar;%APP_HOME%\lib\proto-google-common-protos-2.17.0.jar;%APP_HOME%\lib\protobuf-java-3.23.4.jar;%APP_HOME%\lib\annotations-api-6.0.53.jar;%APP_HOME%\lib\google-http-client-1.45.2.jar;%APP_HOME%\lib\httpclient-4.5.14.jar;%APP_HOME%\lib\httpcore-4.4.16.jar;%APP_HOME%\lib\auto-value-1.11.0.jar;%APP_HOME%\lib\mockito-core-3.12.4.jar;%APP_HOME%\lib\jcip-annotations-1.0-1.jar;%APP_HOME%\lib\content-type-2.3.jar;%APP_HOME%\lib\json-smart-2.5.1.jar;%APP_HOME%\lib\lang-tag-1.7.jar;%APP_HOME%\lib\nimbus-jose-jwt-9.40.jar;%APP_HOME%\lib\grpc-protobuf-lite-1.56.1.jar;%APP_HOME%\lib\opencensus-contrib-http-util-0.31.1.jar;%APP_HOME%\lib\opencensus-api-0.31.1.jar;%APP_HOME%\lib\grpc-context-1.68.2.jar;%APP_HOME%\lib\grpc-api-1.68.2.jar;%APP_HOME%\lib\guava-33.3.1-jre.jar;%APP_HOME%\lib\error_prone_annotations-2.36.0.jar;%APP_HOME%\lib\perfmark-api-0.26.0.jar;%APP_HOME%\lib\jsr305-3.0.2.jar;%APP_HOME%\lib\j2objc-annotations-3.0.0.jar;%APP_HOME%\lib\auto-value-annotations-1.11.0.jar;%APP_HOME%\lib\google-auth-library-credentials-1.30.1.jar;%APP_HOME%\lib\commons-logging-1.2.jar;%APP_HOME%\lib\commons-codec-1.11.jar;%APP_HOME%\lib\byte-buddy-1.11.13.jar;%APP_HOME%\lib\byte-buddy-agent-1.11.13.jar;%APP_HOME%\lib\objenesis-3.2.jar;%APP_HOME%\lib\accessors-smart-2.5.1.jar;%APP_HOME%\lib\annotations-4.1.1.4.jar;%APP_HOME%\lib\animal-sniffer-annotations-1.23.jar;%APP_HOME%\lib\failureaccess-1.0.2.jar;%APP_HOME%\lib\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar;%APP_HOME%\lib\checker-qual-3.43.0.jar;%APP_HOME%\lib\asm-9.6.jar


@rem Execute gemini-shim
"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GEMINI_SHIM_OPTS%  -classpath "%CLASSPATH%" io.littlehorse.geminishim.worker.GeminiWorkerMain %*

:end
@rem End local scope for the variables with windows NT shell
if %ERRORLEVEL% equ 0 goto mainEnd

:fail
rem Set variable GEMINI_SHIM_EXIT_CONSOLE if you need the _script_ return code instead of
rem the _cmd.exe /c_ return code!
set EXIT_CODE=%ERRORLEVEL%
if %EXIT_CODE% equ 0 set EXIT_CODE=1
if not ""=="%GEMINI_SHIM_EXIT_CONSOLE%" exit %EXIT_CODE%
exit /b %EXIT_CODE%

:mainEnd
if "%OS%"=="Windows_NT" endlocal

:omega
