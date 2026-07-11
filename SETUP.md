# YapLM — offline AI chat on Android

## What you need

- **Android Studio** (for build + emulator/device)
- **Physical phone** recommended (Pixel 8, Samsung S23+, etc.) — 8 GB+ RAM
- **~2 GB free disk** on PC for the chat model (one-time download)
- **USB debugging** enabled on the phone

## Quick start (recommended)

In PowerShell:

```powershell
cd C:\Users\Nick\AndroidStudioProjects\YapLM
pip install huggingface_hub
.\scripts\setup_offline.ps1
```

This will:

1. Download a ready-made Gemma model (~1.3 GB) if you don't have one
2. Build and install the app
3. Push the model to the phone

Open **YapLM** — wait for the green **"Gemma 2 ready"** banner, then chat.

## Manual steps

### Download model only

```powershell
python scripts\download_gemma_model.py --size small   # ~1.3 GB
python scripts\download_gemma_model.py --size full    # ~2.7 GB, better quality
```

Files land in: `C:\Users\Nick\gemma_raw\yaplm_model\`

### Install app from Android Studio

Open the project → Run on your device.

### Put model on phone without script

Copy the `.task` or `.bin` file to the phone → in YapLM tap **folder icon** → select the file.

## Your `gemma_raw` folder

| File | Role |
|------|------|
| `all-MiniLM-L6-v2-quant.tflite` | Document search (bundled in app) |
| `model-*.safetensors` | Raw weights — **cannot** run directly; use download script instead |
| `yaplm_model\*.task` or `*.bin` | **This** is what the app loads |

## Troubleshooting

| Problem | Fix |
|---------|-----|
| Red "Model missing" | Run `setup_offline.ps1` or import model on device |
| App crashes on open | Rebuild after `syncMlAssets` (embedder must be in APK) |
| "Gemma is not ready" | Wait for loading; first load takes 1–3 minutes |
| Emulator | Use a real device — LLM inference often fails on emulators |
| `adb` not found | Install SDK Platform-Tools or run from Android Studio terminal |
