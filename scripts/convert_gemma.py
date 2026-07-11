"""Convert local Gemma 2 safetensors to MediaPipe .task (needs full HF checkpoint)."""
from mediapipe.tasks.python.genai import converter
import os

GEMMA_RAW = os.path.abspath(os.environ.get("GEMMA_RAW", r"C:\Users\Nick\gemma_raw"))
OUTPUT_DIR = os.path.join(GEMMA_RAW, "yaplm_model")
OUTPUT_FILE = "gemma_2_2b_int4.task"
OUTPUT_PATH = os.path.join(OUTPUT_DIR, OUTPUT_FILE)

os.makedirs(OUTPUT_DIR, exist_ok=True)

config = converter.ConversionConfig(
    input_ckpt=GEMMA_RAW,
    ckpt_format="safetensors",
    model_type="GEMMA_2",
    backend="cpu",
    output_dir=os.path.abspath(OUTPUT_DIR),
    output_tflite_file=OUTPUT_FILE,
)

print(f"Input:  {GEMMA_RAW}")
print(f"Output: {OUTPUT_PATH}")
print("Converting (10–20 min, needs tokenizer + index in gemma_raw)...")
print("Tip: if this fails, use: python scripts/download_gemma_model.py --size small")

converter.convert_checkpoint(config)
print("Done:", OUTPUT_PATH)
