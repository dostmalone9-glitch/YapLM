# Push converted Gemma .task to a connected Android device/emulator.
param(
    [string]$ModelPath = "$env:USERPROFILE\gemma_raw\yaplm_model\gemma_2_2b_int4.task"
)

if (-not (Test-Path $ModelPath)) {
    Write-Error "Model not found: $ModelPath`nRun: python scripts/convert_gemma.py"
    exit 1
}

adb shell rm -rf /data/local/tmp/llm
adb shell mkdir -p /data/local/tmp/llm
adb push $ModelPath /data/local/tmp/llm/gemma_2_2b_int4.task
Write-Host "Pushed to /data/local/tmp/llm/gemma_2_2b_int4.task"
