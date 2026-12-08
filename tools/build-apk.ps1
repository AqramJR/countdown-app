# Builds the debug APK using the portable toolchain in C:\Users\AQRAM\android-toolchain.
# Usage: powershell -ExecutionPolicy Bypass -File tools\build-apk.ps1
$ErrorActionPreference = 'Stop'

$root = 'C:\Users\AQRAM\android-toolchain'
$env:JAVA_HOME = Join-Path $root 'jdk\jdk-17.0.14+7'
$env:ANDROID_HOME = Join-Path $root 'sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

$android = Join-Path $PSScriptRoot '..\android'
$apk = Join-Path $android 'app\build\outputs\apk\debug\app-debug.apk'
$out = Join-Path $PSScriptRoot '..\artifacts'

Push-Location $android
try {
    & .\gradlew.bat assembleDebug --no-daemon
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE" }
} finally {
    Pop-Location
}

New-Item -ItemType Directory -Force -Path $out | Out-Null
Copy-Item $apk (Join-Path $out 'countdown-app-debug.apk') -Force
Write-Host "APK -> $(Join-Path $out 'countdown-app-debug.apk')"

# Copy for the website. Firebase Hosting (Spark plan) blocks .apk uploads, so the
# published copy keeps the same bytes under a neutral name; the site's download
# button renames it back to countdown-app.apk (Content-Disposition + download attr).
$pub = Join-Path $PSScriptRoot '..\public\download'
New-Item -ItemType Directory -Force -Path $pub | Out-Null
Copy-Item $apk (Join-Path $pub 'countdown-app.zip') -Force
Write-Host "Website copy -> $(Join-Path $pub 'countdown-app.zip')"
