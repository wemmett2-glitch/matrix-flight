@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java 25 or newer is required, but Java was not found.
  echo Install a 64-bit JDK 25, then reopen this window.
  pause
  exit /b 1
)

for /f tokens^=3^ delims^=.^" %%A in ('java -version 2^>^&1 ^| findstr /i "version"') do set JAVA_MAJOR=%%A
if not defined JAVA_MAJOR (
  echo ERROR: Could not detect your Java version.
  pause
  exit /b 1
)
if %JAVA_MAJOR% LSS 25 (
  echo ERROR: This mod targets Minecraft 26.3 and needs Java 25 or newer.
  echo Your detected Java major version is %JAVA_MAJOR%.
  echo Install a 64-bit JDK 25, then reopen this window.
  pause
  exit /b 1
)

set "TOOLS=%LOCALAPPDATA%\MatrixFlightBuildTools"
set "GRADLE_HOME=%TOOLS%\gradle-9.6"
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  echo Downloading Gradle 9.6...
  if not exist "%TOOLS%" mkdir "%TOOLS%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-9.6-bin.zip' -OutFile '%TOOLS%\gradle-9.6-bin.zip'; Expand-Archive -Force '%TOOLS%\gradle-9.6-bin.zip' '%TOOLS%'"
  if errorlevel 1 (
    echo ERROR: Gradle could not be downloaded. Check your internet connection.
    pause
    exit /b 1
  )
)

echo Building Matrix Flight...
call "%GRADLE_HOME%\bin\gradle.bat" --no-daemon clean build
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Read the error above.
  pause
  exit /b 1
)

echo.
echo BUILD SUCCESSFUL!
echo Your mod JAR is in: %CD%\build\libs\
explorer "%CD%\build\libs"
pause
