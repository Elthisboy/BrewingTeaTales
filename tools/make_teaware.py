"""Models and textures of the porcelain teacups (16 colours) and the tea tray.

    python make_teaware.py <assets_dir> [--items] [--mod <mod folder>]

``<assets_dir>`` is an ``assets/brewingteatales`` folder. ``--items`` adds the item
definitions that Minecraft 1.21.4+ needs. Everything is checked before the first write.

teacup_<colour>.png (16x16, one texel per model pixel; the saucer rim has two across):

    (0,0)-(4,2)    saucer rim, glaze+ring   (8,0)-(12,3)   cup wall, outside
    (0,2)-(4,6)    saucer well              (8,3)-(12,4)   cup foot
    (0,6)-(6,12)   saucer from below        (8,4)-(12,5)   lip
    (0,12)-(6,13)  saucer edge
    (13,0)-(14,3)  handle                   (8,6)-(11,9)   cup wall, inside
                                            (12,6)-(15,9)  cup floor
tea_tray.png:

    (0,0)-(12,9)   cloth from above         (0,10)-(6,11)  handle bar, top
    (0,9)-(12,10)  cloth edge               (0,11)-(6,12)  handle bar, sides
                                            (0,12)-(6,13)  handle bar, below
                                            (7,11)-(8,12)  handle posts
"""

from __future__ import annotations

import argparse
import json
import math
import re
from pathlib import Path

from PIL import Image

NAMESPACE = "brewingteatales"
MOD = Path(__file__).resolve().parent.parent / "brewing_tea_tales"
CATALOG = "common/src/main/java/com/elthisboy/brewingteatales/content/TeaCatalog.java"
DRINK_COUNT = 23

# Dark to light: outline, shade, mid, light, highlight. Shadows lean cold, lights lean warm.
RAMPS = {
    "white": ("9aa6bd", "c3ccdc", "e3e8f0", "f4f6fa", "ffffff"),
    "orange": ("99420f", "cc5f12", "ef7d1c", "fb9a3a", "ffc06b"),
    "magenta": ("702470", "9a3796", "c04fb8", "d873cd", "eea3e2"),
    "light_blue": ("1d6793", "2a8bb8", "3fb0da", "6bcbea", "a5e4f5"),
    "yellow": ("b07a14", "dba520", "f8ce3a", "ffe063", "fff1a0"),
    "lime": ("3f7a1c", "5a9f1d", "7ec424", "a1da48", "c9ee83"),
    "pink": ("b0527c", "d66f93", "f08dab", "f9aebf", "ffd0d6"),
    "gray": ("272c33", "363d44", "495157", "646d71", "8a9392"),
    "light_gray": ("62646b", "7d7f84", "9b9c9b", "b5b5b0", "d0cfc7"),
    "cyan": ("0c4f63", "107180", "189799", "3bb5af", "78d4c6"),
    "purple": ("4a1b75", "672798", "8636b6", "a457cd", "c68ae2"),
    "blue": ("202566", "2d3488", "3d48ac", "5a69c6", "8a9adf"),
    "brown": ("48291c", "643c25", "835332", "a07047", "c39a6c"),
    "green": ("36480f", "4a6312", "617f1b", "7f9d32", "a8bf5e"),
    "red": ("6a1424", "8c1f26", "b1312a", "cc4f3d", "e68067"),
    "black": ("0e0e14", "17181f", "24262e", "3c404a", "666c77"),
}
COLOURS = tuple(RAMPS)
# The porcelain of the mod's mugs (tools/make_cup_textures.py), so it is the same set.
PORCELAIN = {"w": "ffffff", "p": "f1f3f8", "q": "dbe0ec", "r": "b0b8ca"}
# Rough linen dyed matcha green, with a cream stripe, and brass.
CLOTH = {"a": "4d6630", "b": "5f7b39", "c": "718f45", "d": "d9cfa6", "e": "efe8c8"}
BRASS = {"1": "6b4420", "2": "98682a", "3": "c4933c", "4": "e3bb5c", "5": "f8e29a"}

# 0-4 are the tones of the ramp, letters are porcelain, '.' is padding.
CUP_PIXELS = """
4443....wwwq.4..
wwwp....4322.2..
wwwp....3221.1..
wqqp....1110....
wqqp....wwwp....
pppq............
022220..wwp.wwp.
2wqqw2..wpp.wpp.
2qppq2..ppq.ppq.
2qppq2..........
2wqqw2..........
022220..........
211110..........
................
................
................
"""

# Fringe at both short ends, cream stripe along both long ones.
TRAY_PIXELS = """
dbbbbbbbbbbd....
.eeeeeeeeee.....
dccccccccccd....
.ccbccccbcc.....
dcbebccbebcd....
.ccbccccbcc.....
dccccccccccd....
.dddddddddd.....
dbbbbbbbbbbd....
aaaaaaaaaaaa....
454444..........
433332.3........
211111..........
................
................
................
"""

FACES = ("north", "south", "west", "east", "up", "down")
# The four horizontal faces after a quarter turn from +x towards +z.
TURN = {"east": "south", "south": "west", "west": "north", "north": "east", "up": "up", "down": "down"}


# --- textures ---------------------------------------------------------------


def rgba(value: str) -> tuple[int, int, int, int]:
    return int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16), 255


def paint(rows: str, palette: dict[str, str], padding: str | None) -> Image.Image:
    lines = rows.split()
    if len(lines) != 16 or any(len(line) != 16 for line in lines):
        raise ValueError("a texture must be 16x16")
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, line in enumerate(lines):
        for x, key in enumerate(line):
            colour = padding if key == "." else palette[key]
            if colour:
                image.putpixel((x, y), rgba(colour))
    return image


def cup_texture(colour: str) -> Image.Image:
    ramp = RAMPS[colour]
    palette = {str(tone): value for tone, value in enumerate(ramp)} | PORCELAIN
    # Opaque padding, so mipmaps never pull a dark edge into the cup.
    return paint(CUP_PIXELS, palette, ramp[2])


# --- geometry ---------------------------------------------------------------


def number(value: float) -> float | int:
    value = round(value, 4)
    return int(value) if value == int(value) else value


def project(face: str, box: tuple, frame: tuple, region: tuple) -> list:
    """UV of ``box`` when ``region`` is stretched over that face of the bigger ``frame``."""
    (x0, y0, z0, x1, y1, z1), (fx0, fy0, fz0, fx1, fy1, fz1) = box, frame
    sx, sy, sz = fx1 - fx0, fy1 - fy0, fz1 - fz0
    across = {
        "north": ((fx1 - x1) / sx, (fx1 - x0) / sx),
        "south": ((x0 - fx0) / sx, (x1 - fx0) / sx),
        "west": ((z0 - fz0) / sz, (z1 - fz0) / sz),
        "east": ((fz1 - z1) / sz, (fz1 - z0) / sz),
        "up": ((x0 - fx0) / sx, (x1 - fx0) / sx),
        "down": ((x0 - fx0) / sx, (x1 - fx0) / sx),
    }[face]
    if face == "up":
        along = ((z0 - fz0) / sz, (z1 - fz0) / sz)
    elif face == "down":
        along = ((fz1 - z1) / sz, (fz1 - z0) / sz)
    else:
        along = ((fy1 - y1) / sy, (fy1 - y0) / sy)
    u0, v0, u1, v1 = region
    width, height = u1 - u0, v1 - v0
    return [u0 + across[0] * width, v0 + along[0] * height, u0 + across[1] * width, v0 + along[1] * height]


def element(comment: str, box: tuple, texture: str, faces: dict[str, tuple], frame: tuple | None = None) -> dict:
    """``faces`` maps a face to its texture region, seen over ``frame`` (the box itself by default)."""
    result = {}
    for face in FACES:
        if face in faces:
            uv = [number(v) for v in project(face, box, frame or box, faces[face])]
            result[face] = {"uv": uv, "texture": texture}
            if face == "down" and box[1] == 0:
                result[face]["cullface"] = "down"
    return {
        "__comment": comment,
        "from": [number(v) for v in box[:3]],
        "to": [number(v) for v in box[3:]],
        "faces": result,
    }


def sides(region: tuple, *names: str) -> dict[str, tuple]:
    return {name: region for name in names or FACES[:4]}


def cup_elements(cx: float, cz: float, handle_turns: int) -> list[dict]:
    """A cup on its saucer. The handle points to +x, turned ``handle_turns`` quarters to +z."""

    def at(x0, y0, z0, x1, y1, z1):
        return cx + x0, y0, cz + z0, cx + x1, y1, cz + z1

    tex = "#cup"
    well, under, edge = (0, 2, 4, 6), (0, 6, 6, 12), (0, 12, 6, 13)
    wall, foot, lip = (8, 0, 12, 3), (8, 3, 12, 4), (8, 4, 12, 5)
    inside, floor = (8, 6, 11, 9), (12, 6, 15, 9)
    plate = at(-3, 0, -3, 3, 1, 3)
    shell = at(-2, 1.25, -2, 2, 4.25, 2)

    parts = [
        element("saucer: well", at(-2, 0, -2, 2, 0.5, 2), tex,
                {**sides(edge), "down": under}, plate),
        element("saucer: north rim", at(-2, 0.25, -3, 2, 1, -2), tex,
                {**sides(edge, "north", "west", "east"), "south": lip, "down": under}, plate),
        element("saucer: south rim", at(-2, 0.25, 2, 2, 1, 3), tex,
                {**sides(edge, "south", "west", "east"), "north": lip, "down": under}, plate),
        element("saucer: west rim", at(-3, 0.25, -2, -2, 1, 2), tex,
                {**sides(edge, "north", "south", "west"), "east": lip, "down": under}, plate),
        element("saucer: east rim", at(2, 0.25, -2, 3, 1, 2), tex,
                {**sides(edge, "north", "south", "east"), "west": lip, "down": under}, plate),
        element("cup: foot and floor", at(-1.5, 0.5, -1.5, 1.5, 1.25, 1.5), tex,
                {**sides(foot), "up": floor}),
    ]
    # Glaze on the outer half of the rim and the white ring on the inner half, all around.
    tops = (
        {"uv": list(well)},
        {"uv": [0, 0, 4, 2]},
        {"uv": [0, 2, 4, 0]},
        {"uv": [0, 0, 4, 2], "rotation": 270},
        {"uv": [0, 0, 4, 2], "rotation": 90},
    )
    for part, face in zip(parts, tops, strict=False):
        part["faces"]["up"] = face | {"texture": tex}
    walls = (
        ("north", "south", (-2, 1.25, -2, 2, 4.25, -1.5), ("west", "east")),
        ("south", "north", (-2, 1.25, 1.5, 2, 4.25, 2), ("west", "east")),
        ("west", "east", (-2, 1.25, -1.5, -1.5, 4.25, 1.5), ()),
        ("east", "west", (1.5, 1.25, -1.5, 2, 4.25, 1.5), ()),
    )
    for outer, inner, corners, ends in walls:
        part = element(f"cup: {outer} wall", at(*corners), tex,
                       {**sides(wall, outer, *ends), "up": lip, "down": foot}, shell)
        # North and south walls run half a pixel into the side walls at each end.
        uv = (7.5, 6, 11.5, 9) if ends else inside
        part["faces"][inner] = {"uv": list(uv), "texture": tex}
        part["faces"] = {face: part["faces"][face] for face in FACES if face in part["faces"]}
        parts.append(part)

    light, mid, shade = (13, 0, 14, 1), (13, 1, 14, 2), (13, 2, 14, 3)
    bar = (13, 0, 14, 2)
    arms = (
        ("handle: upper arm", (2, 3.25, -0.5, 3, 3.75, 0.5),
         {"north": light, "south": light, "up": light, "down": shade}),
        ("handle: lower arm", (2, 1.75, -0.5, 3, 2.25, 0.5),
         {"north": mid, "south": mid, "up": mid, "down": shade}),
        ("handle: bar", (3, 1.75, -0.5, 3.5, 3.75, 0.5),
         {"north": bar, "south": bar, "west": shade, "east": bar, "up": light, "down": shade}),
    )
    for comment, (x0, y0, z0, x1, y1, z1), faces in arms:
        for _ in range(handle_turns % 4):
            x0, z0, x1, z1 = -z1, x0, -z0, x1
            faces = {TURN[face]: region for face, region in faces.items()}
        parts.append(element(comment, at(x0, y0, z0, x1, y1, z1), tex, faces))
    return parts


# (x, z, quarter turns of the handle)
ARRANGEMENTS = {
    1: ((8, 8, 2),),
    2: ((4.5, 6, 3), (11.5, 10, 1)),
    3: ((4.5, 5, 2), (11.5, 4.5, 3), (8, 11.5, 0)),
    4: ((4.5, 4.5, 3), (11.5, 4.5, 0), (4.5, 11.5, 2), (11.5, 11.5, 1)),
}


def tray_elements() -> list[dict]:
    wood, rail, tex = "#wood", "#rail", "#tray"
    parts = [
        element("base", (1.5, 0, 2.5, 14.5, 1, 13.5), wood,
                {"up": (1.5, 2.5, 14.5, 13.5), "down": (1.5, 2.5, 14.5, 13.5)}),
        element("cloth", (2, 1, 3.5, 14, 1.25, 12.5), tex,
                {**sides((0, 9, 12, 9.25), "north", "south"), "up": (0, 0, 12, 9)}),
    ]
    # The grain is vertical in the log texture: every long face is turned to follow its rail.
    rails = (
        ("north", (1, 0, 2, 15, 2, 2.5), "north", "south", (1, 15)),
        ("south", (1, 0, 13.5, 15, 2, 14), "south", "north", (1, 15)),
        ("west", (1, 0, 2.5, 1.5, 2, 13.5), "west", "east", (2.5, 13.5)),
        ("east", (14.5, 0, 2.5, 15, 2, 13.5), "east", "west", (2.5, 13.5)),
    )
    for name, box, outer, inner, (v0, v1) in rails:
        along_x = name in ("north", "south")
        part = element(f"{name} rail", box, rail, {"west": (4, 1, 4.5, 3), "east": (4, 1, 4.5, 3)} if along_x else {})
        for face in (outer, inner):
            part["faces"][face] = {"uv": [6, v0, 8, v1], "rotation": 90, "texture": rail}
        turn = {"rotation": 90} if along_x else {}
        part["faces"]["up"] = {"uv": [10, v0, 10.5, v1], **turn, "texture": rail}
        part["faces"]["down"] = {"uv": [6, v0, 6.5, v1], **turn, "texture": rail, "cullface": "down"}
        parts.append(part)
    post = (7, 11, 8, 12)
    for name, x0 in (("west", 0.75), ("east", 14.25)):
        x1 = x0 + 1
        for z0 in (5, 10):
            parts.append(element(f"{name} handle: post", (x0, 2, z0, x1, 3, z0 + 1), tex,
                                 {**sides(post), "down": (0, 12, 1, 13)}))
        bar = element(f"{name} handle: bar", (x0, 3, 5, x1, 4, 11), tex,
                      {"west": (0, 11, 6, 12), "east": (0, 11, 6, 12),
                       "north": (0, 11, 1, 12), "south": (5, 11, 6, 12)})
        # The bar lies along z, so its top and bottom strips are turned.
        bar["faces"]["up"] = {"uv": [0, 10, 6, 11], "rotation": 90, "texture": tex}
        bar["faces"]["down"] = {"uv": [0, 12, 6, 13], "rotation": 90, "texture": tex}
        parts.append(bar)
    return parts


def check_elements(name: str, elements: list[dict]) -> None:
    """No cuboid may enter another one or leave the block."""
    for index, a in enumerate(elements):
        if min(a["from"]) < 0 or max(a["to"]) > 16:
            raise SystemExit(f"{name}: '{a['__comment']}' leaves the block")
        for b in elements[index + 1:]:
            overlap = [min(a["to"][i], b["to"][i]) - max(a["from"][i], b["from"][i]) for i in range(3)]
            if min(overlap) > 1e-6:
                raise SystemExit(f"{name}: '{a['__comment']}' overlaps '{b['__comment']}' {overlap}")


# --- models -----------------------------------------------------------------


def shown(rotation: tuple, scale: float, centre: tuple, target: tuple = (0, 0, 0)) -> dict:
    """A display transform that puts the model point ``centre`` at ``target`` (pixels from the middle)."""
    x, y, z = ((c - 8) * scale for c in centre)
    rx, ry, rz = (math.radians(a) for a in rotation)
    # Same order as the game: z first, then y, then x.
    x, y = x * math.cos(rz) - y * math.sin(rz), x * math.sin(rz) + y * math.cos(rz)
    x, z = x * math.cos(ry) + z * math.sin(ry), -x * math.sin(ry) + z * math.cos(ry)
    y, z = y * math.cos(rx) - z * math.sin(rx), y * math.sin(rx) + z * math.cos(rx)
    move = [number(round((t - v) * 4) / 4) for t, v in zip(target, (x, y, z), strict=True)]
    return {"rotation": list(rotation), "translation": move, "scale": [scale] * 3}


def cup_display() -> dict:
    middle = (8, 2.1, 8)
    return {
        "gui": shown((30, 208, 0), 1.9, (7.6, 2.1, 8)),
        "ground": shown((0, 0, 0), 0.75, middle, (0, 2.5, 0)),
        "fixed": shown((0, 0, 0), 1.5, middle),
        "thirdperson_righthand": shown((75, 135, 0), 0.9, middle, (0, 2.5, 0)),
        "thirdperson_lefthand": shown((75, 45, 0), 0.9, middle, (0, 2.5, 0)),
        "firstperson_righthand": shown((0, 135, 0), 1.2, middle, (0, 0, 0)),
        "firstperson_lefthand": shown((0, 45, 0), 1.2, middle, (0, 0, 0)),
    }


def tray_display() -> dict:
    middle = (8, 1.75, 8)
    return {
        "gui": shown((30, 225, 0), 0.82, middle),
        "ground": shown((0, 0, 0), 0.4, middle, (0, 2, 0)),
        "fixed": shown((-90, 0, 0), 0.9, middle, (0, 0, -1)),
        "thirdperson_righthand": shown((75, 45, 0), 0.5, middle, (0, 2.5, 0)),
        "thirdperson_lefthand": shown((75, 45, 0), 0.5, middle, (0, 2.5, 0)),
        "firstperson_righthand": shown((0, 45, 0), 0.6, middle, (0, 0, 0)),
        "firstperson_lefthand": shown((0, 45, 0), 0.6, middle, (0, 0, 0)),
    }


def facing_variant(model: str, turn: int) -> dict:
    return {"model": model} | ({"y": turn} if turn else {})


FACING = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def block_id(name: str) -> str:
    return f"{NAMESPACE}:block/{name}"


def build_models() -> dict[str, dict]:
    files: dict[str, dict] = {}
    for count, places in ARRANGEMENTS.items():
        elements = [part for place in places for part in cup_elements(*place)]
        check_elements(f"teacup_{count}", elements)
        files[f"models/block/teacup_{count}.json"] = {
            "parent": "minecraft:block/block",
            "render_type": "minecraft:cutout",
            "textures": {"particle": "#cup"},
            "elements": elements,
        }
    for colour in COLOURS:
        name = f"{colour}_teacup"
        texture = block_id(f"teacup_{colour}")
        for count in ARRANGEMENTS:
            files[f"models/block/{name}_{count}.json"] = {
                "parent": block_id(f"teacup_{count}"),
                "textures": {"cup": texture, "particle": texture},
            }
        files[f"models/item/{name}.json"] = {"parent": block_id(f"{name}_1"), "display": cup_display()}
        files[f"blockstates/{name}.json"] = {
            "variants": {
                f"cups={count},facing={facing}": facing_variant(block_id(f"{name}_{count}"), turn)
                for count in ARRANGEMENTS
                for facing, turn in FACING
            }
        }

    elements = tray_elements()
    check_elements("tea_tray", elements)
    files["models/block/tea_tray.json"] = {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {
            "wood": "minecraft:block/dark_oak_planks",
            "rail": "minecraft:block/stripped_spruce_log",
            "tray": block_id("tea_tray"),
            "particle": "minecraft:block/dark_oak_planks",
        },
        "elements": elements,
    }
    files["models/item/tea_tray.json"] = {"parent": block_id("tea_tray"), "display": tray_display()}
    files["blockstates/tea_tray.json"] = {
        "variants": {f"facing={facing}": facing_variant(block_id("tea_tray"), turn) for facing, turn in FACING}
    }
    return files


# --- item definitions (1.21.4+) ---------------------------------------------


def read_drinks(mod: Path) -> list[tuple[str, bool]]:
    """(id, goes in the tall glass) for every drink of the catalogue; plain water is not one."""
    source = (mod / CATALOG).read_text(encoding="utf-8")
    pattern = r'DrinkDef\s+(\w+)\s*=\s*(tea|latte|new\s+DrinkDef)\(\s*"(\w+)"([^;]*);'
    drinks = [
        (match[3], "Cup.TALL_GLASS" in match[4])
        for match in re.finditer(pattern, source)
        if match[1] != "WATER_DRINK"
    ]
    if len(drinks) != DRINK_COUNT or len({drink for drink, _ in drinks}) != DRINK_COUNT:
        raise SystemExit(f"expected {DRINK_COUNT} drinks in TeaCatalog.java, found {len(drinks)}")
    return drinks


def definition(model: str) -> dict:
    return {"model": {"type": "minecraft:model", "model": model}}


def build_items(mod: Path, own: set[str]) -> dict[str, dict]:
    files = {f"items/{colour}_teacup.json": definition(f"{NAMESPACE}:item/{colour}_teacup") for colour in COLOURS}
    files["items/tea_tray.json"] = definition(f"{NAMESPACE}:item/tea_tray")

    tray = {}
    for drink, tall in read_drinks(mod):
        for cup in ("tall_glass",) if tall else ("ceramic", "glass"):
            tray[f"{drink}_{cup}"] = f"{drink}_{cup}"
    tray |= {
        "mug": "mug_block",
        "glass_mug": "glass_mug_block",
        "tall_glass": "tall_glass_block",
        "water_mug": "mug_block_water",
        "water_glass_mug": "glass_mug_block_water",
    }
    tray |= {f"{colour}_teacup": f"{colour}_teacup_1" for colour in COLOURS}

    roots = [mod / "common/src" / part / "resources/assets" / NAMESPACE for part in ("main", "generated")]
    missing = []
    for name, model in tray.items():
        path = f"models/block/{model}.json"
        if path not in own and not any((root / path).is_file() for root in roots):
            missing.append(path)
        files[f"items/tray/{name}.json"] = definition(block_id(model))
    if missing:
        raise SystemExit("block models that do not exist:\n  " + "\n  ".join(missing))
    return files


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("assets_dir", type=Path)
    parser.add_argument("--items", action="store_true", help="also write the 1.21.4+ item definitions")
    parser.add_argument("--mod", type=Path, default=MOD, help="mod whose catalogue and models are checked")
    args = parser.parse_args()

    textures = {f"textures/block/teacup_{colour}.png": cup_texture(colour) for colour in COLOURS}
    textures["textures/block/tea_tray.png"] = paint(TRAY_PIXELS, CLOTH | BRASS, None)
    files = build_models()
    if args.items:
        files |= build_items(args.mod, set(files))

    for name, image in textures.items():
        path = args.assets_dir / name
        path.parent.mkdir(parents=True, exist_ok=True)
        image.save(path, optimize=False)
    for name, data in files.items():
        path = args.assets_dir / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes((json.dumps(data, indent=2) + "\n").encode("utf-8"))
    print(f"{len(textures)} textures and {len(files)} JSON files in {args.assets_dir}")


if __name__ == "__main__":
    main()
