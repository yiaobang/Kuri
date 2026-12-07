@echo off
setlocal
cd /d "%~dp0"

if not exist "local.properties" (
    echo local.properties not found.
    echo Run create-keystore.bat first, then try again.
    pause
    exit /b 1
)

findstr /b "release.storeFile=" local.properties >nul
if errorlevel 1 (
    echo Signing config is missing from local.properties.
    echo Run create-keystore.bat first, then try again.
    pause
    exit /b 1
)

for /f "tokens=1,* delims==" %%A in ('findstr /b "release.storeFile=" local.properties') do set "STORE_FILE=%%B"
if not defined STORE_FILE (
    echo Could not read release.storeFile from local.properties.
    echo Run create-keystore.bat first, then try again.
    pause
    exit /b 1
)
if not exist "%STORE_FILE%" (
    echo Keystore not found: "%STORE_FILE%"
    echo Run create-keystore.bat first, then try again.
    pause
    exit /b 1
)

echo Building signed release APK...
echo.

call gradlew.bat assembleRelease
if errorlevel 1 (
    echo.
    echo Build failed. Check the Gradle output above.
    pause
    exit /b 1
)

set "APK=app\build\outputs\apk\release\app-release.apk"
if not exist "%APK%" (
    echo.
    echo APK was not found at:
    echo   "%~dp0%APK%"
    pause
    exit /b 1
)

set "OUT=Kuri-release.apk"
copy /y "%APK%" "%OUT%" >nul

echo.
echo Done. Release APK copied to:
echo   "%~dp0%OUT%"
echo.
pause
