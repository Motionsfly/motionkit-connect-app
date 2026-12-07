@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

echo ================================================================
echo   Building MotionKit Connect  (Android APK)
echo ================================================================
echo.

REM --- Try to locate the Android SDK if ANDROID_HOME is not set ---
if "%ANDROID_HOME%"=="" (
  if exist "%LOCALAPPDATA%\Android\Sdk" set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
)
if "%ANDROID_HOME%"=="" (
  if exist "%USERPROFILE%\android-tools" set "ANDROID_HOME=%USERPROFILE%\android-tools"
)
if not "%ANDROID_HOME%"=="" (
  echo Using Android SDK: %ANDROID_HOME%
  > local.properties echo sdk.dir=%ANDROID_HOME:\=\\%
)

echo.
echo Compiling release APK ...
call gradlew.bat assembleRelease --no-daemon
if errorlevel 1 (
  echo.
  echo ------------------------------------------------------------
  echo  Build failed from the command line.
  echo  Easiest fix: open THIS folder in Android Studio
  echo  ^(File ^> Open ^> pick this folder^) and press the green Run
  echo  button, or Build ^> Build Bundle(s)/APK(s) ^> Build APK(s).
  echo ------------------------------------------------------------
  pause
  exit /b 1
)

set "OUT=app\build\outputs\apk\release"
echo.
echo ================================================================
echo   DONE
echo ================================================================
if exist "%OUT%\app-release.apk" (
  copy /y "%OUT%\app-release.apk" "MotionKit-Connect.apk" >nul
  echo   APK ready:  %cd%\MotionKit-Connect.apk
) else (
  echo   APK folder: %cd%\%OUT%
)
echo.
echo   Copy the .apk to your phone and tap it to install.
echo.
pause
