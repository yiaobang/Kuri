@echo off
setlocal

rem === Configurable values: edit these before running =====================
rem Keystore file name. It will be created next to this .bat file.
set "KEYSTORE_FILE=kuri-release.jks"
rem Alias stored inside the keystore.
set "KEY_ALIAS=kuri"
rem Store password. Example only - replace with your own.
set "STORE_PASSWORD=KuriDemo2026"
rem Key password. Example only - replace with your own.
set "KEY_PASSWORD=KuriDemo2026"
rem Validity in days.
set "KEY_VALIDITY=10000"
rem Certificate distinguished name.
set "DNAME=CN=Kuri, OU=Personal, O=Kuri, L=Unknown, ST=Unknown, C=CN"
rem ========================================================================

set "KEYTOOL=keytool"
if defined JAVA_HOME set "KEYTOOL=%JAVA_HOME%\bin\keytool.exe"

"%KEYTOOL%" -help >nul 2>&1
if errorlevel 1 (
    echo keytool not found. Install JDK 25 and set JAVA_HOME, or add the JDK bin directory to PATH.
    pause
    exit /b 1
)

set "OUT_DIR=%~dp0"
set "KEYSTORE_PATH=%OUT_DIR%%KEYSTORE_FILE%"

if exist "%KEYSTORE_PATH%" (
    echo Keystore already exists:
    echo   "%KEYSTORE_PATH%"
    echo Delete it manually if you really want to regenerate it.
    pause
    exit /b 1
)

echo Generating keystore:
echo   "%KEYSTORE_PATH%"
echo.

"%KEYTOOL%" -genkeypair -v ^
  -keystore "%KEYSTORE_PATH%" ^
  -alias "%KEY_ALIAS%" ^
  -keyalg RSA ^
  -keysize 2048 ^
  -validity %KEY_VALIDITY% ^
  -storepass "%STORE_PASSWORD%" ^
  -keypass "%KEY_PASSWORD%" ^
  -dname "%DNAME%"

if errorlevel 1 (
    echo.
    echo Failed to generate the keystore.
    pause
    exit /b 1
)

set "LOCAL_PROPS=%OUT_DIR%local.properties"
set "TMP_PROPS=%OUT_DIR%local.properties.tmp"

if exist "%TMP_PROPS%" del "%TMP_PROPS%"
if exist "%LOCAL_PROPS%" (
    findstr /v /b "release.storeFile= release.storePassword= release.keyAlias= release.keyPassword=" "%LOCAL_PROPS%" > "%TMP_PROPS%"
    move /y "%TMP_PROPS%" "%LOCAL_PROPS%" >nul
) else (
    type nul > "%LOCAL_PROPS%"
)

findstr /b "sdk.dir=" "%LOCAL_PROPS%" >nul
if errorlevel 1 goto :write_sdk_dir
goto :after_sdk_dir

:write_sdk_dir
set "SDK_DIR="
if defined ANDROID_HOME set "SDK_DIR=%ANDROID_HOME%"
if defined ANDROID_SDK_ROOT set "SDK_DIR=%ANDROID_SDK_ROOT%"
if not defined SDK_DIR goto :after_sdk_dir
set "SDK_DIR=%SDK_DIR:\=/%"
>> "%LOCAL_PROPS%" echo sdk.dir=%SDK_DIR%

:after_sdk_dir
>> "%LOCAL_PROPS%" echo release.storeFile=%KEYSTORE_FILE%
>> "%LOCAL_PROPS%" echo release.storePassword=%STORE_PASSWORD%
>> "%LOCAL_PROPS%" echo release.keyAlias=%KEY_ALIAS%
>> "%LOCAL_PROPS%" echo release.keyPassword=%KEY_PASSWORD%

echo.
echo Done. Wrote signing config to:
echo   "%LOCAL_PROPS%"
echo.
echo release.storeFile=%KEYSTORE_FILE%
echo release.storePassword=%STORE_PASSWORD%
echo release.keyAlias=%KEY_ALIAS%
echo release.keyPassword=%KEY_PASSWORD%
echo.
echo Keystore location:
echo   "%KEYSTORE_PATH%"
echo.
echo Back up the keystore and the passwords. You cannot sign future updates without them.
pause
