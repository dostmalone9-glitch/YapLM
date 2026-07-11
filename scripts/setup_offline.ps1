# One-time setup: sync embedder, build APK, push Gemma model to device.
$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path $PSScriptRoot -Parent
$GemmaRaw = if ($env:GEMMA_RAW) { $env:GEMMA_RAW } else { "$env:USERPROFILE\gemma_raw" }
$ModelDir = Join-Path $GemmaRaw "yaplm_model"

$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
if (-not (Test-Path $adb)) {
    Write-Error "adb not found at $adb. Install Android SDK Platform-Tools or open Android Studio once."
}

Set-Location $ProjectRoot

# 1) Ensure chat model exists on PC
$model = Get-ChildItem -Path $ModelDir -File | Where-Object { $_.Extension -in '.task', '.bin' } | Select-Object -First 1
if (-not $model) {
    Write-Host "No .task/.bin in $ModelDir - downloading small model (~1.3 GB)..."
    python "$ProjectRoot\scripts\download_gemma_model.py" --size small
    $model = Get-ChildItem -Path $ModelDir -File | Where-Object { $_.Extension -in '.task', '.bin' } | Select-Object -First 1
}
Write-Host "Using model: $($model.FullName)"

# 2) Build & install app
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
cmd /c "gradlew.bat installDebug"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

# 3) Push model for auto-import on first launch
& $adb shell rm -rf /data/local/tmp/llm
& $adb shell mkdir -p /data/local/tmp/llm
$remoteName = $model.Name
& $adb push $model.FullName "/data/local/tmp/llm/$remoteName"

Write-Host ""
Write-Host "Done. Open YapLM on your phone - status should turn green when Gemma loads."
Write-Host "Use a physical device (Pixel 8 / S23 class). Emulators often fail for on-device LLMs."
