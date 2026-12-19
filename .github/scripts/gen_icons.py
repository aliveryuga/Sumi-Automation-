from pathlib import Path
from PIL import Image

src = Path("app/src/main/res/raw/icon_source.png")
if not src.exists():
    raise SystemExit(f"Missing {src}")

img = Image.open(src).convert("RGBA")
sizes = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

for folder, px in sizes.items():
    out_dir = Path("app/src/main/res") / folder
    out_dir.mkdir(parents=True, exist_ok=True)
    resized = img.resize((px, px), Image.Resampling.LANCZOS)
    resized.save(out_dir / "ic_launcher.png", format="PNG")
    resized.save(out_dir / "ic_launcher_round.png", format="PNG")

