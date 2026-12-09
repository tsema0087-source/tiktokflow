"""Build Android density and adaptive-icon images from the supplied fixed icon."""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "icons" / "tiktokflow" / "source.png"
ICON_OUT = ROOT / "icon_out"
ART = ROOT / "icons" / "tiktokflow"


def scaled(image: Image.Image, size: int) -> Image.Image:
    return image.resize((size, size), Image.LANCZOS)


def main() -> None:
    with Image.open(SOURCE) as opened:
        icon = scaled(opened.convert("RGBA"), 1024)
    icon.save(ART / "full.png", optimize=True)
    # The provided artwork is already a finished, dark square icon. Keep it as
    # the adaptive background so Android applies its normal launcher mask.
    icon.save(ART / "background.png", optimize=True)
    Image.new("RGBA", (1024, 1024), (0, 0, 0, 0)).save(ART / "foreground.png", optimize=True)

    for folder, size in (("mipmap-mdpi", 48), ("mipmap-hdpi", 72),
                         ("mipmap-xhdpi", 96), ("mipmap-xxhdpi", 144),
                         ("mipmap-xxxhdpi", 192)):
        image = scaled(icon, size)
        for name in ("ic_launcher.png", "ic_launcher_round.png", "ic_launcher_background.png"):
            image.save(ICON_OUT / folder / name, optimize=True)
        Image.new("RGBA", (size, size), (0, 0, 0, 0)).save(
            ICON_OUT / folder / "ic_launcher_foreground.png", optimize=True)

    for name in ("ic_launcher-512.png", "ic_launcher-512-round.png"):
        scaled(icon, 512).save(ICON_OUT / "play" / name, optimize=True)
    icon.save(ICON_OUT / "margyt-1024.png", optimize=True)
    icon.save(ICON_OUT / "margyt-1024-glyph.png", optimize=True)


if __name__ == "__main__":
    main()
