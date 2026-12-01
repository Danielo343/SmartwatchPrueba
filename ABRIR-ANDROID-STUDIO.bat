@echo off
set "SMARTLAB_STUDIO=C:\Program Files\Android\Android Studio\bin\studio64.exe"
if not exist "%SMARTLAB_STUDIO%" (
  echo Abre Android Studio y selecciona File ^> Open ^> esta carpeta SmartLab.
  pause
  exit /b 1
)
start "" "%SMARTLAB_STUDIO%" "%~dp0."
