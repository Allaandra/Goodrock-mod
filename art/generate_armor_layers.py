#!/usr/bin/env python3
"""Generate 64x32 Goodrock armor layer textures from vanilla iron armor silhouettes."""

from __future__ import annotations

import hashlib
import io
import zipfile
from pathlib import Path
from PIL import Image


BEDROCK_SHADES = [
    (22, 22, 22),
    (40, 40, 40),
    (62, 62, 62),
    (88, 88, 88),
    (118, 118, 118),
    (154, 154, 154),
]


def find_mc_jar(project_dir: Path) -> Path:
    candidates = sorted(
        (project_dir / ".gradle" / "loom-cache" / "minecraftMaven").rglob("minecraft-merged-*.jar")
    )
    jars = [p for p in candidates if not p.name.endswith("-sources.jar")]
    if not jars:
        raise FileNotFoundError("Could not find remapped minecraft-merged JAR under .gradle/loom-cache")
    return jars[0]


def deterministic_noise(layer: int, x: int, y: int) -> int:
    digest = hashlib.md5(f"goodrock-armor-{layer}-{x}-{y}".encode("ascii")).digest()
    return digest[0]


def convert_layer(src: Image.Image, layer_num: int) -> Image.Image:
    rgba = src.convert("RGBA")
    w, h = rgba.size
    out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    src_px = rgba.load()
    dst_px = out.load()

    for y in range(h):
        for x in range(w):
            r, g, b, a = src_px[x, y]
            if a == 0:
                continue
            lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            noise = deterministic_noise(layer_num, x, y)
            # Combine vanilla shading contrast with mottled Bedrock noise
            if lum < 0.25:
                idx = 0 if noise < 180 else 1
            elif lum < 0.45:
                idx = 1 if noise < 160 else 2
            elif lum < 0.65:
                idx = 2 if noise < 110 else (3 if noise < 220 else 4)
            elif lum < 0.82:
                idx = 3 if noise < 95 else (4 if noise < 210 else 5)
            else:
                idx = 4 if noise < 135 else 5
            cr, cg, cb = BEDROCK_SHADES[idx]
            dst_px[x, y] = (cr, cg, cb, a)
    return out


def main() -> int:
    project_dir = Path(__file__).resolve().parent.parent
    mc_jar = find_mc_jar(project_dir)
    out_dir = project_dir / "src" / "main" / "resources" / "assets" / "goodrock" / "textures" / "models" / "armor"
    out_dir.mkdir(parents=True, exist_ok=True)

    with zipfile.ZipFile(mc_jar, "r") as zf:
        for layer_num in (1, 2):
            vanilla_path = f"assets/minecraft/textures/models/armor/iron_layer_{layer_num}.png"
            with Image.open(io.BytesIO(zf.read(vanilla_path))) as vanilla_img:
                out_img = convert_layer(vanilla_img, layer_num)
                out_path = out_dir / f"goodrock_layer_{layer_num}.png"
                out_img.save(out_path, format="PNG")
                print(f"Saved {out_path} ({out_img.width}x{out_img.height}, mode={out_img.mode})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
