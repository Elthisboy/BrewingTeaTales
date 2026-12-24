"""
Genera las texturas de las tazas apoyadas.

Que tazas hay no se escribe aca: se lee de los modelos que dejo el datagen a
partir del catalogo, asi que la lista nunca se desincroniza. Por eso hay que
correr el datagen **antes**:

    ./gradlew :fabric:runDatagen
    python tools/make_cup_textures.py

De cada taza se deduce todo:

- si va vacia o servida, del `parent` del modelo (`cup_empty` / `cup_filled`);
- si es de vidrio o de ceramica, de si el sprite del item tiene el celeste del
  vaso;
- el color del liquido, del propio sprite del item.

Los modelos esperan una textura de 16x16 partida en cuadrantes:

    (0,0)-(6,6)    pared de afuera        (8,0)-(14,6)   pared de adentro
    (0,8)-(6,9)    borde de arriba        (8,8)-(14,14)  liquido
    (0,9)-(6,10)   asa                    (0,10)-(6,16)  base
"""

import json
from collections import Counter
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "common/src/main/resources/assets/brewingteatales"
GENERATED = ROOT / "common/src/generated/resources/assets/brewingteatales"

# El celeste del borde del vaso de vidrio. Si el sprite lo tiene, es de vidrio.
GLASS_MARK = (206, 247, 255)

# Recipientes cuyo material no se puede deducir del sprite.
#
# El del vaso alto lo genera este mismo script recortando el del cafe helado,
# que fue dibujado con otra paleta de celestes y no lleva el GLASS_MARK. Se
# llena despues de definir los materiales, mas abajo.
CUP_MATERIALS = {}


class Material:
    """Los cuatro tonos con los que se pinta una taza."""

    def __init__(self, light, mid, dark, outline, alpha=255):
        self.light = light + (alpha,)
        self.mid = mid + (alpha,)
        self.dark = dark + (alpha,)
        self.outline = outline + (alpha,)


# Porcelana: casi todo blanco, con la sombra apenas azulada en vez de gris.
# El contraste bajo es lo que la hace leer como loza fina y no como piedra.
CERAMIC = Material((255, 255, 255), (241, 243, 248), (219, 224, 236), (176, 184, 202))
# La tetera es de la misma porcelana que las tazas: es el mismo juego de loza.
# Lo que distingue una tetera de otra no es el material sino el agua que se le
# asoma por la tapa.
KETTLE = CERAMIC
GLASS = Material((235, 252, 255), (215, 249, 255), (168, 219, 240), (99, 170, 208), alpha=165)

CUP_MATERIALS["tall_glass_block"] = GLASS


def sprite_colours(name):
    """Los colores opacos del sprite de un item, del mas usado al menos."""
    path = ASSETS / "textures/item" / f"{name}.png"
    if not path.exists():
        return []
    image = Image.open(path).convert("RGBA")
    pixels = image.load()
    counts = Counter(
        pixels[x, y][:3]
        for y in range(image.height)
        for x in range(image.width)
        if pixels[x, y][3] > 200
    )
    return [colour for colour, _ in counts.most_common()]


def liquid_tones(colours):
    """Los dos tonos con mas color, de claro a oscuro. Ignora vidrio y ceramica."""
    coloured = [c for c in colours if max(c) - min(c) > 35 and c != GLASS_MARK]
    if not coloured:
        return None
    light = coloured[0]
    dark = coloured[1] if len(coloured) > 1 else scale(light, 0.65)
    return (light, dark) if sum(light) >= sum(dark) else (dark, light)


def scale(colour, factor):
    return tuple(min(255, int(c * factor)) for c in colour)


def box(image, x0, y0, x1, y1, colour):
    for y in range(y0, y1):
        for x in range(x0, x1):
            image.putpixel((x, y), colour)


def build(material, liquid):
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))

    # pared de afuera: luz desde arriba a la izquierda
    box(image, 0, 0, 6, 6, material.light)
    box(image, 4, 0, 6, 6, material.mid)
    box(image, 5, 1, 6, 5, material.dark)
    box(image, 0, 0, 6, 1, material.light)
    box(image, 0, 5, 6, 6, material.dark)
    box(image, 5, 5, 6, 6, material.outline)

    # pared de adentro: siempre en sombra
    box(image, 8, 0, 14, 6, material.dark)
    box(image, 8, 4, 14, 6, material.outline)
    box(image, 8, 0, 14, 1, material.mid)

    # borde de arriba
    box(image, 0, 8, 6, 9, material.light)
    box(image, 4, 8, 6, 9, material.mid)

    # asa
    box(image, 0, 9, 6, 10, material.mid)
    box(image, 0, 9, 2, 10, material.light)

    # base
    box(image, 0, 10, 6, 16, material.mid)
    box(image, 0, 10, 6, 11, material.dark)

    # liquido
    if liquid is None:
        box(image, 8, 8, 14, 14, material.outline)
    else:
        light, dark = liquid
        box(image, 8, 8, 14, 14, light + (255,))
        box(image, 11, 11, 14, 14, dark + (255,))
        box(image, 9, 9, 11, 10, scale(light, 1.3) + (255,))

    return image


WATER = (87, 106, 233)
STEAM = (255, 255, 255)


def kettle_texture(water=False, steam=False):
    """
    La textura de una tetera.

    Es la misma loza que las tazas; lo que cambia es la juntura de la tapa, que
    se pinta del color del agua cuando tiene, y un parche blanco al costado que
    el modelo usa para el vapor.
    """
    image = build(KETTLE, None)
    if water:
        # La franja (0,8)-(6,9) es la tapa: por ahi se ve que tiene agua
        box(image, 0, 8, 6, 9, WATER + (255,))
    if steam:
        box(image, 14, 0, 16, 2, STEAM + (255,))
    return image


# Bebidas sin arte propio: el sprite se pinta sobre el recipiente vacio usando
# la forma que tiene el liquido en un sprite ya dibujado a mano.
BASE_SPRITES = {
    # El te comun, color caoba de te cargado
    "tea": ("glass", (163, 68, 32)),
    # La taza con agua: el mismo azul que el vaso, sobre ceramica
    "water_mug": ("ceramic", (87, 106, 233)),
    # 2.1
    "jasmine_tea": ("glass", (232, 205, 95)),
    "mint_tea": ("glass", (110, 205, 160)),
    "rooibos_tea": ("glass", (176, 52, 36)),
    "yerba_mate_tea": ("glass", (122, 150, 44)),
    "puerh_tea": ("glass", (96, 44, 28)),
    "coffee": ("ceramic", (70, 42, 26)),
    "mocha": ("ceramic", (112, 68, 46)),
    "pumpkin_spice_latte": ("ceramic", (214, 128, 44)),
}


def base_sprites():
    """Los sprites de bebidas que no tienen arte propio todavia."""
    items = ASSETS / "textures/item"
    empties = {
        "glass": Image.open(items / "glass_mug.png").convert("RGBA"),
        "ceramic": Image.open(items / "mug.png").convert("RGBA"),
    }
    templates = {
        "glass": liquid_pixels(Image.open(items / "green_tea.png").convert("RGBA"), empties["glass"]),
        "ceramic": liquid_pixels(Image.open(items / "matcha_latte.png").convert("RGBA"), empties["ceramic"]),
    }

    for name, (cup, tone) in BASE_SPRITES.items():
        result = empties[cup].copy()
        for (x, y), colour in shaded(templates[cup], tone).items():
            result.putpixel((x, y), colour)
        yield name, result


def alt_cup_sprites():
    """
    El sprite de cada bebida servida en la **otra** taza.

    No se copia el liquido tal cual: en el vaso de vidrio se ve el liquido
    entero y en la taza de ceramica solo asoma por la boca, asi que copiarlo
    queda mal. Lo que se hace es tomar de **plantilla** un sprite ya dibujado a
    mano de ese recipiente — un latte para la taza, un te para el vaso —, y
    repintar esa misma zona con el color de la bebida, respetando el sombreado
    de la plantilla.
    """
    items = ASSETS / "textures/item"
    empties = {
        "glass": Image.open(items / "glass_mug.png").convert("RGBA"),
        "ceramic": Image.open(items / "mug.png").convert("RGBA"),
    }
    # De donde sale la forma que tiene el liquido en cada recipiente
    templates = {
        "glass": liquid_pixels(Image.open(items / "green_tea.png").convert("RGBA"), empties["glass"]),
        "ceramic": liquid_pixels(Image.open(items / "matcha_latte.png").convert("RGBA"), empties["ceramic"]),
    }

    for path in sorted(items.glob("*.png")):
        drink = path.stem
        # Esta etapa escribe en la misma carpeta que lee, asi que hay que
        # saltear su propia salida: sin esto cada corrida toma los _alt de la
        # corrida anterior y genera <bebida>_alt_alt, _alt_alt_alt, y sigue.
        if drink.endswith("_alt"):
            continue
        if drink.startswith(("bag_", "kettle")) or drink in SKIP_ALT:
            continue

        source = Image.open(path).convert("RGBA")
        liquid = {name: liquid_pixels(source, empty) for name, empty in empties.items()}

        # La taza en la que ya esta dibujada es contra la que menos difiere
        base = min(liquid, key=lambda name: len(liquid[name]))
        other = "ceramic" if base == "glass" else "glass"

        tone = dominant(liquid[base])
        if tone is None:
            continue

        # Sin guarda por alfa: en el vaso de vidrio el liquido va justamente
        # donde el sprite vacio es transparente. La zona ya viene acotada por
        # la plantilla, que salio de un sprite real de ese recipiente.
        result = empties[other].copy()
        for (x, y), colour in shaded(templates[other], tone).items():
            result.putpixel((x, y), colour)

        yield f"{drink}_alt", result


def liquid_pixels(source, empty):
    """Los pixeles en los que la bebida difiere del recipiente vacio."""
    a, b = source.load(), empty.load()
    found = {}
    for y in range(source.height):
        for x in range(source.width):
            here, blank = a[x, y], b[x, y]
            if here[3] < 40:
                continue
            if blank[3] >= 40 and sum(abs(p - q) for p, q in zip(here[:3], blank[:3])) <= 60:
                continue
            found[(x, y)] = here
    return found


def dominant(pixels):
    """El color mas usado del liquido de una bebida."""
    counts = Counter(colour[:3] for colour in pixels.values())
    return counts.most_common(1)[0][0] if counts else None


def shaded(template, tone):
    """
    Repinta la zona de la plantilla con un color, conservando su sombreado.

    De cada pixel de la plantilla se toma que tan claro es respecto del promedio
    y se aplica esa misma proporcion al color nuevo.
    """
    lums = [sum(colour[:3]) / 3 for colour in template.values()]
    average = sum(lums) / len(lums) if lums else 1.0

    out = {}
    for (x, y), colour in template.items():
        ratio = (sum(colour[:3]) / 3) / average if average else 1.0
        out[(x, y)] = tuple(min(255, max(0, int(c * ratio))) for c in tone) + (colour[3],)
    return out


# Sprites que no son bebidas servidas en un recipiente.
# El agua no lleva alterna porque ya son dos items dibujados aparte,
# uno por recipiente: water_mug y water_glass_mug.
SKIP_ALT = {
    "glass_mug", "mug", "tall_glass", "water_glass_mug", "water_mug", "tea_seed", "tea_leaves",
    "matcha_powder", "tapioca_pearl", "coffee_beans", "croissant", "donut", "brownie",
    "piece_of_cake", "caffee_seed", "ground_coffee", "scone", "macaron", "biscotti",
    # El cafe helado vive solo en vaso alto: no hay otro recipiente al que
    # pasarlo, asi que su alterna no la mira nadie.
    "iced_coffee",
}


# Lo que puede tener una taza vacia antes de saber que bebida va a ser.
# El nombre es <taza>_<que tiene>, igual que lo pide el datagen.
PLAIN_FILLS = {
    "water": (87, 106, 233),
    "milk": (245, 245, 240),
    "both": (206, 214, 240),
}


def plain_fills():
    """Las tazas vacias con agua, con leche o con las dos cosas."""
    for cup, material in (("mug_block", CERAMIC), ("glass_mug_block", GLASS)):
        for what, tone in PLAIN_FILLS.items():
            yield f"{cup}_{what}", build(material, (tone, scale(tone, 0.75)))

    # El vaso alto solo llega a tener leche: no acepta el agua de la tetera,
    # asi que sus variantes con agua no existen y el datagen las apunta a los
    # modelos que si existen.
    tone = PLAIN_FILLS["milk"]
    yield "tall_glass_block_milk", build(GLASS, (tone, scale(tone, 0.75)))


def tall_glass_sprite():
    """
    El sprite del vaso alto vacio, sacado del del cafe helado.

    No hace falta dibujarlo: en `iced_coffee.png` el vidrio y el cafe ya estan
    en paletas separadas — el vidrio tira a celeste y el cafe a marron — asi que
    quedarse con los pixeles donde el azul le gana al rojo deja el vaso solo.
    """
    source = Image.open(ASSETS / "textures/item/iced_coffee.png").convert("RGBA")
    pixels = source.load()
    result = Image.new("RGBA", source.size, (0, 0, 0, 0))
    for y in range(source.height):
        for x in range(source.width):
            r, g, b, a = pixels[x, y]
            if a > 0 and b >= r:
                result.putpixel((x, y), (r, g, b, a))

    for y in range(result.height):
        for x0, x1 in inner_runs(result, y):
            # Los cubos de hielo tambien son celestes, asi que sobreviven al
            # filtro de color y quedan flotando dentro de un vaso vacio. Los
            # tramos anchos de adentro son eso; los de un pixel son el brillo
            # del vidrio y se quedan.
            if x1 - x0 >= 2:
                for x in range(x0, x1):
                    result.putpixel((x, y), (0, 0, 0, 0))
    return result


def inner_runs(image, y):
    """Los tramos opacos de una fila que no son el contorno, de izquierda a derecha."""
    pixels = image.load()
    runs = []
    x = 0
    while x < image.width:
        if pixels[x, y][3] == 0:
            x += 1
            continue
        start = x
        while x < image.width and pixels[x, y][3] > 0:
            x += 1
        runs.append((start, x))
    # El primero y el ultimo son las dos paredes del vaso
    return runs[1:-1]


# Los sufijos que marcan en que recipiente esta servida una bebida.
#
# El del vaso alto va primero a proposito: `iced_coffee_tall_glass` tambien
# termina en `_glass`, asi que probando al reves se le sacaria solo esa parte y
# quedaria buscando el sprite de una bebida `iced_coffee_tall` que no existe.
CUP_SUFFIXES = ("_tall_glass", "_glass", "_ceramic")


def drink_of(name):
    """De que bebida es esta textura servida, o None si el nombre no encaja."""
    for suffix in CUP_SUFFIXES:
        if name.endswith(suffix):
            return name[: -len(suffix)]
    return None


def cups():
    """
    Las texturas de taza que pide el datagen.

    Se leen de los modelos que el datagen ya escribio, asi que la lista nunca
    se desincroniza del catalogo. Devuelve el nombre de la textura y de que
    bebida saca el color, o None si es una taza vacia.
    """
    folder = GENERATED / "models/block"
    if not folder.exists():
        raise SystemExit("Corre primero: ./gradlew :fabric:runDatagen")

    for path in sorted(folder.glob("*.json")):
        model = json.loads(path.read_text(encoding="utf-8"))
        parent = model.get("parent", "")
        texture = model.get("textures", {}).get("cup", "")
        name = texture.split("/")[-1]
        if not name or name != path.stem:
            # Los modelos con bolsita reusan la textura de la taza vacia
            continue
        # Se mira el sufijo del padre y no su nombre entero, asi la taza comun
        # (`cup_empty`) y el vaso alto (`tall_glass_empty`) entran por el mismo
        # lado sin listar cada familia de modelos aca.
        if parent.endswith("_empty"):
            yield name, None
        elif parent.endswith(("_filled", "_liquid")):
            drink = drink_of(name)
            if drink:
                yield name, drink


def main():
    # Primero los sprites que otras etapas leen, ya escritos en disco
    for name, image in base_sprites():
        path = ASSETS / "textures/item" / f"{name}.png"
        image.save(path)
        print("escrita", path.relative_to(ROOT))

    path = ASSETS / "textures/item/tall_glass.png"
    tall_glass_sprite().save(path)
    print("escrita", path.relative_to(ROOT))

    written = 0
    for name, drink in cups():
        if drink is None:
            # Taza vacia: el material sale de su propio sprite
            colours = sprite_colours(name.removesuffix("_block"))
            material = CUP_MATERIALS.get(name) or (GLASS if GLASS_MARK in colours else CERAMIC)
            liquid = None
        else:
            # Taza servida: el material lo dice el sufijo, el color lo dice la bebida
            material = GLASS if name.endswith("_glass") else CERAMIC
            liquid = liquid_tones(sprite_colours(drink))

        path = ASSETS / "textures/block" / f"{name}.png"
        build(material, liquid).save(path)
        print("escrita", path.relative_to(ROOT))
        written += 1

    # Las tres teteras comparten modelo y se distinguen por la textura
    for name, water, steam in [("kettle", False, False),
                               ("kettle_water", True, False),
                               ("kettle_hot", True, True)]:
        path = ASSETS / "textures/block" / f"{name}.png"
        kettle_texture(water, steam).save(path)
        print("escrita", path.relative_to(ROOT))

    for name, image in plain_fills():
        path = ASSETS / "textures/block" / f"{name}.png"
        image.save(path)
        print("escrita", path.relative_to(ROOT))

    # La misma bebida servida en el otro recipiente
    for name, image in alt_cup_sprites():
        path = ASSETS / "textures/item" / f"{name}.png"
        image.save(path)
        print("escrita", path.relative_to(ROOT))

    if written == 0:
        raise SystemExit("No se encontro ninguna taza; revisa el datagen.")


if __name__ == "__main__":
    main()
