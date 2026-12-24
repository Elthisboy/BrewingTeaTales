"""Escribe los trueques del tea master y del wandering trader como datos (Minecraft 26.x).

Desde 26.1 los trueques no se registran por codigo: cada uno es un archivo
``villager_trade``, un tag por nivel los agrupa y un ``trade_set`` por nivel dice
cuantos ofrece el aldeano. Los del wandering trader se suman al tag
``minecraft:wandering_trader/uncommon`` (sin reemplazar).

Son los mismos trueques que TeaTrades en 1.21.x.

Uso: ``python scripts/gen_trades.py`` desde la raiz del proyecto.
"""

from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "common" / "src" / "main" / "resources" / "data"
NS = "brewingteatales"
PROFESSION = "tea_master"
REPUTATION_DISCOUNT = 0.05
EMERALD = "minecraft:emerald"


def bag(tea: str) -> str:
    return f"{NS}:bag_{tea}_tea"


# (nivel, lo que pide, cantidad, lo que da, cantidad, usos, experiencia)
TEA_MASTER = [
    (1, f"{NS}:tea_leaves", 16, EMERALD, 1, 16, 2),
    (1, EMERALD, 1, f"{NS}:tea_seed", 4, 16, 1),
    (2, f"{NS}:matcha_powder", 8, EMERALD, 1, 12, 5),
    (2, EMERALD, 1, f"{NS}:bag_empty", 4, 12, 5),
    (2, EMERALD, 1, f"{NS}:coffee_beans", 2, 12, 5),
    (3, f"{NS}:tapioca_pearl", 8, EMERALD, 1, 12, 10),
    (3, EMERALD, 1, f"{NS}:glass_mug", 2, 12, 10),
    (3, EMERALD, 1, f"{NS}:mug", 2, 12, 10),
    (3, EMERALD, 2, bag("mint"), 1, 12, 10),
    (3, EMERALD, 2, bag("yerba_mate"), 1, 12, 10),
    (3, EMERALD, 1, f"{NS}:scone", 3, 12, 10),
    (4, EMERALD, 3, bag("chai"), 1, 8, 15),
    (4, EMERALD, 4, bag("earl_grey"), 1, 8, 15),
    (4, EMERALD, 3, bag("jasmine"), 1, 8, 15),
    (4, EMERALD, 3, bag("rooibos"), 1, 8, 15),
    (4, EMERALD, 4, bag("puerh"), 1, 8, 15),
    (5, EMERALD, 18, bag("galaxy"), 1, 3, 30),
]

# Lo que el wandering trader trae para que el te no dependa de encontrar una aldea.
WANDERING = [
    (EMERALD, 1, f"{NS}:tea_seed", 2, 6, 1),
    (EMERALD, 3, f"{NS}:coffee_beans", 1, 4, 1),
    (EMERALD, 4, bag("jasmine"), 1, 3, 1),
    (EMERALD, 5, bag("puerh"), 1, 3, 1),
    (EMERALD, 2, f"{NS}:macaron", 4, 6, 1),
    (EMERALD, 2, f"{NS}:ground_coffee", 2, 5, 1),
]


def write(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")


def stack(item_id: str, count: int) -> dict:
    result: dict = {"id": item_id}
    if count != 1:
        result["count"] = count
    return result


def trade(path: str, wants: str, wants_count: int, gives: str, gives_count: int, uses: int, xp: int) -> str:
    write(DATA / NS / "villager_trade" / f"{path}.json", {
        "gives": stack(gives, gives_count),
        "max_uses": uses,
        "reputation_discount": REPUTATION_DISCOUNT,
        "wants": {"count": wants_count, "id": wants},
        "xp": xp,
    })
    return f"{NS}:{path}"


def main() -> None:
    by_level: dict[int, list[str]] = {}
    for level, wants, wc, gives, gc, uses, xp in TEA_MASTER:
        name = f"{wants.split(':')[1]}_{gives.split(':')[1]}"
        by_level.setdefault(level, []).append(trade(f"{PROFESSION}/{level}/{name}", wants, wc, gives, gc, uses, xp))
    for level, ids in sorted(by_level.items()):
        write(DATA / NS / "tags" / "villager_trade" / PROFESSION / f"level_{level}.json", {"values": ids})
        write(DATA / NS / "trade_set" / PROFESSION / f"level_{level}.json", {
            "amount": min(2, len(ids)),
            "random_sequence": f"{NS}:trade_set/{PROFESSION}/level_{level}",
            "trades": f"#{NS}:{PROFESSION}/level_{level}",
        })

    wandering = [trade(f"wandering_trader/{gives.split(':')[1]}", wants, wc, gives, gc, uses, xp)
                 for wants, wc, gives, gc, uses, xp in WANDERING]
    write(DATA / "minecraft" / "tags" / "villager_trade" / "wandering_trader" / "uncommon.json",
          {"replace": False, "values": wandering})
    print(f"{len(TEA_MASTER)} trueques del tea master, {len(WANDERING)} del wandering trader")


if __name__ == "__main__":
    main()
