@echo off
setlocal
set "GRADLE_VERSION=9.6.0"
if not defined GRADLE_USER_HOME set "GRADLE_USER_HOME=%USERPROFILE%\.gradle"
set "INSTALL_ROOT=%GRADLE_USER_HOME%\roomlab-gradle"
set "GRADLE_EXE=%INSTALL_ROOT%\gradle-%GRADLE_VERSION%\bin\gradle.bat"
if not exist "%GRADLE_EXE%" (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $root=Join-Path $env:GRADLE_USER_HOME 'roomlab-gradle'; New-Item -ItemType Directory -Force -Path $root | Out-Null; $archive=Join-Path $root 'gradle-9.6.0-bin.zip'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-9.6.0-bin.zip' -OutFile $archive; Expand-Archive -LiteralPath $archive -DestinationPath $root -Force; Remove-Item $archive"
    if errorlevel 1 exit /b 1
)
call "%GRADLE_EXE%" %*
exit /b %ERRORLEVEL%
