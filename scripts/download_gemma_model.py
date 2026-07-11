"""Download a MediaPipe-ready Gemma model (one-time, ~1.3–2.7 GB)."""
from __future__ import annotations

import argparse
import os
import shutil

GEMMA_RAW = os.environ.get("GEMMA_RAW", r"C:\Users\Nick\gemma_raw")
OUTPUT_DIR = os.path.join(GEMMA_RAW, "yaplm_model")

# Smaller Gemma 2B int4 (~1.3 GB) — good for first test
SMALL = {
    "repo_id": "innermost47/gemma-2b-it-int4-mediapipe",
    "filename": "gemma-1.1-2b-it-cpu-int4.bin",
}

# Full Gemma 2 2B Q8 task (~2.7 GB) — best quality
FULL = {
    "repo_id": "litert-community/Gemma2-2B-IT",
    "filename": "gemma2_q8_multi-prefill-seq_ekv1280.task",
}


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument(
        "--size",
        choices=("small", "full"),
        default="small",
        help="small (~1.3 GB) or full (~2.7 GB)",
    )
    args = parser.parse_args()
    spec = SMALL if args.size == "small" else FULL

    try:
        from huggingface_hub import hf_hub_download
    except ImportError:
        print("Install: pip install huggingface_hub")
        raise SystemExit(1)

    os.makedirs(OUTPUT_DIR, exist_ok=True)
    print(f"Downloading {spec['filename']} from {spec['repo_id']}...")
    print("(Accept the Gemma license on huggingface.co if prompted.)")

    path = hf_hub_download(
        repo_id=spec["repo_id"],
        filename=spec["filename"],
        local_dir=OUTPUT_DIR,
    )
    dest = os.path.join(OUTPUT_DIR, spec["filename"])
    if os.path.abspath(path) != os.path.abspath(dest):
        shutil.copy2(path, dest)

    print(f"\nSaved: {dest}")
    print("\nNext: connect phone via USB, then run:")
    print("  .\\scripts\\setup_offline.ps1")


if __name__ == "__main__":
    main()
