"""
Arte de la 2.1: bolsitas de los tes nuevos, cafeto, cafe molido y facturas.

Las bebidas nuevas no se dibujan aca: se agregan a BASE_SPRITES de
make_cup_textures.py, que ya sabe pintar un liquido sobre una taza vacia.
Orden: este script, :fabric:runDatagen, make_cup_textures.py.
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "common/src/main/resources/assets/brewingteatales/textures"

# Etiqueta de cada bolsita: tono medio; el sombreado sale de la bolsita verde.
BAGS = {
    "jasmine_tea": (232, 205, 95),
    "mint_tea": (110, 205, 160),
    "rooibos_tea": (176, 52, 36),
    "yerba_mate_tea": (122, 150, 44),
    "puerh_tea": (104, 54, 32),
}


def bag(tone):
    src = Image.open(ASSETS / "item/bag_green_tea.png").convert("RGBA")
    out = src.copy()
    px = src.load()
    greens = [(x, y) for y in range(16) for x in range(16)
              if px[x, y][3] > 0 and px[x, y][1] > px[x, y][0] + 6 and px[x, y][1] > px[x, y][2] + 6]
    if not greens:
        raise SystemExit("bag_green_tea sin etiqueta verde")
    lums = [sum(px[p][:3]) / 3 for p in greens]
    avg = sum(lums) / len(lums)
    for p in greens:
        ratio = (sum(px[p][:3]) / 3) / avg
        out.putpixel(p, tuple(min(255, int(c * ratio)) for c in tone) + (255,))
    return out


def ascii_sprite(rows, palette):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), palette[ch] + (255,))
    return img


SCONE = ascii_sprite([
    "................",
    "................",
    ".....OOOOO......",
    "....OaaaaaOO....",
    "...OaasabbbbOO..",
    "..OaabbbbsbbbbO.",
    ".OaabbsbbbbbbbbO",
    ".OabbbbbbbbsbbcO",
    ".OabbsbbbbbbbbcO",
    ".OabbbbbbbbbbccO",
    "..OcbbbbbbbbbcO.",
    "..OcccbbbbbcccO.",
    "...OOcccccccOO..",
    ".....OOOOOOO....",
    "................",
    "................",
], {"O": (110, 66, 34), "a": (235, 190, 110), "b": (214, 152, 76), "c": (170, 108, 52), "s": (250, 240, 220)})

MACARON = ascii_sprite([
    "................",
    "................",
    "....OOOOOOOO....",
    "...OaaaaaaabO...",
    "..OaaaaaaabbbO..",
    "..OabbbbbbbbbO..",
    "..OccccccccccO..",
    "..OwwwwwwwwwwO..",
    "..OOOOOOOOOOOO..",
    "..OabbbbbbbbbO..",
    "..OcbbbbbbbbbO..",
    "..OccccccccccO..",
    "...OOOOOOOOOO...",
    "................",
    "................",
    "................",
], {"O": (130, 60, 90), "a": (255, 200, 215), "b": (240, 150, 180), "c": (200, 100, 140), "w": (255, 245, 235)})

BISCOTTI = ascii_sprite([
    "................",
    "..........OOOO..",
    ".........OaabbO.",
    "........OaabnbbO",
    ".......OaabbbbcO",
    "......OabbnbbccO",
    ".....OabbbbbbcO.",
    "....OabbnbbbccO.",
    "...OabbbbbbccO..",
    "..OabbnbbbccO...",
    "..OaabbbbccO....",
    "..OaabbccO......",
    "...OOcccO.......",
    "................",
    "................",
    "................",
], {"O": (84, 50, 28), "a": (222, 170, 100), "b": (188, 126, 66), "c": (140, 88, 46), "n": (118, 74, 40)})


def ground_coffee():
    src = Image.open(ASSETS / "item/matcha_powder.png").convert("RGBA")
    px = src.load()
    pts = [(x, y) for y in range(16) for x in range(16) if px[x, y][3] > 0]
    avg = sum(sum(px[p][:3]) / 3 for p in pts) / len(pts)
    out = src.copy()
    for p in pts:
        ratio = (sum(px[p][:3]) / 3) / avg
        out.putpixel(p, tuple(min(255, int(c * ratio)) for c in (104, 66, 40)) + (255,))
    return out


def coffee_crop(stage):
    src = Image.open(ASSETS / f"block/tea_crop_stage{stage}.png").convert("RGBA")
    out = src.copy()
    px = src.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            if a:
                # hoja mas oscura y azulada, de cafeto
                out.putpixel((x, y), (int(r * 0.8), int(g * 0.92), int(b * 1.05), a))
    # cerezas: verdes, rosadas y rojas segun la edad
    cherry = {5: (150, 190, 70), 6: (230, 120, 90), 7: (190, 30, 40)}.get(stage)
    if cherry:
        spots = [(3, 7), (9, 9), (12, 5), (6, 11), (11, 12), (2, 12)]
        for x, y in spots[: 3 if stage == 5 else 6]:
            out.putpixel((x, y), cherry + (255,))
            if stage == 7:
                out.putpixel((x, y + 1), (130, 18, 30, 255))
    return out


def main():
    for name, tone in BAGS.items():
        bag(tone).save(ASSETS / f"item/bag_{name}.png")
    for name, img in (("scone", SCONE), ("macaron", MACARON), ("biscotti", BISCOTTI), ("ground_coffee", ground_coffee())):
        img.save(ASSETS / f"item/{name}.png")
    for stage in range(8):
        coffee_crop(stage).save(ASSETS / f"block/coffee_crop_stage{stage}.png")
    print("ok")


if __name__ == "__main__":
    main()
