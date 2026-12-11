@echo off
rem One-step launcher for Windows:   run.bat   (or double-click it)
rem  - loads GEMINI_API_KEY from a local .env file if there is one (optional)
rem  - checks for Java 21+
rem  - uses your Maven if installed, otherwise downloads a private copy into .tools\
rem  - builds and starts the app
setlocal EnableExtensions
cd /d "%~dp0"
set "MAVEN_VERSION=3.9.9"
set "TOOLS_DIR=.tools"

rem ---- 1. optional .env file ----
if exist ".env" (
  for /f "usebackq eol=# tokens=1,* delims==" %%A in (".env") do set "%%A=%%B"
)
if defined GEMINI_API_KEY (echo Gemini API key found: AI features are on.) else if defined GOOGLE_API_KEY (echo Gemini API key found: AI features are on.) else (echo No Gemini API key found: the visualizer works, AI features show a setup hint. See README.)

rem ---- 2. Java 21+ ----
where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java was not found. Install a JDK 21 or newer ^(free^): https://adoptium.net  then run run.bat again.
  goto :fail
)
set "JAVA_MAJOR="
for /f tokens^=3 %%V in ('java -version 2^>^&1 ^| findstr /i "version"') do if not defined JAVA_MAJOR set "JAVA_MAJOR=%%~V"
for /f "tokens=1 delims=." %%M in ("%JAVA_MAJOR%") do set "JAVA_MAJOR=%%M"
set /a JAVA_NUM=%JAVA_MAJOR% 2>nul
if not defined JAVA_NUM set "JAVA_NUM=0"
if %JAVA_NUM% LSS 21 (
  echo ERROR: Java 21 or newer is required ^(found version %JAVA_MAJOR%^). Install a JDK 21+ from https://adoptium.net
  goto :fail
)

rem ---- 3. Maven ----
set "MVN=mvn"
where mvn >nul 2>nul
if errorlevel 1 (
  set "MVN=%TOOLS_DIR%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd"
  if not exist "%TOOLS_DIR%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd" (
    echo Maven not found. Downloading a private copy ^(about 9 MB, one time only^)...
    if not exist "%TOOLS_DIR%" mkdir "%TOOLS_DIR%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $u='https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip'; $z='%TOOLS_DIR%\maven.zip'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest $u -OutFile $z; $e=(Invoke-WebRequest ($u+'.sha512')).Content.Trim().Split(' ')[0].ToLower(); $a=(Get-FileHash $z -Algorithm SHA512).Hash.ToLower(); if($e -ne $a){Remove-Item $z; throw 'Checksum of the downloaded Maven file does not match.'}; Expand-Archive $z -DestinationPath '%TOOLS_DIR%' -Force; Remove-Item $z"
    if errorlevel 1 (
      echo ERROR: could not download Maven. Install it yourself from https://maven.apache.org and run run.bat again.
      goto :fail
    )
  )
)

rem ---- 4. build and run ----
echo Starting DSA Visualizer ^(the first run downloads JavaFX and takes a minute^)...
call "%MVN%" -B -ntp -q compile javafx:run
if errorlevel 1 goto :fail
exit /b 0

:fail
echo.
pause
exit /b 1
