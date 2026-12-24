# Arquitectura

Monorepo multiloader basado en el
[MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template) de Jared,
igual que NightLights.

```
common/     Todo el codigo de juego y los assets. No conoce ningun loader.
fabric/     Entrypoint + registro + creative tab + datagen de Fabric.
neoforge/   Entrypoint + registro + creative tab de NeoForge.
buildSrc/   Convenciones de Gradle compartidas por los tres modulos.
```

## Por que funciona

Los dos loaders usan **Mojang mappings**, asi que una clase de item es
literalmente el mismo texto en ambos. Antes Fabric usaba yarn (`World`,
`Item.Settings`, `finishUsing`) y NeoForge mojmap (`Level`, `Item.Properties`,
`finishUsingItem`), y esa traduccion era el 100% de la duplicacion: habia dos
copias enteras del mod que se iban desincronizando.

`common` compila contra Minecraft vanilla puro usando ModDevGradle en modo
NeoForm (`neoFormVersion`), sin NeoForge encima. Cada modulo de loader compila
las fuentes de `common` dentro de su propio jar via las configuraciones
`commonJava` / `commonResources`; `common` no se publica como dependencia
aparte, asi que el usuario final instala un solo jar.

## El catalogo

`common/content/TeaCatalog` es la tabla de contenido del mod: una fila por
bebida, con su nombre, su recipiente y sus efectos. De ahi salen, sin repetir
nada:

| Sale del catalogo | Donde |
|---|---|
| Registro de items | `fabric/init/ItemInit`, `neoforge/items/ModItems` |
| Bloques decorativos | `fabric/init/BlockInit`, `neoforge/blocks/ModBlocks` |
| Orden del menu creativo | `ItemInit.creativeOrder()` |
| Traducciones | `data/LanguageProvider` |
| Tags | `data/ItemTagProvider` |
| Modelos de item | `data/ModelProvider` |
| Recetas de bolsita y de preparado | `data/RecipeProvider` |

**Agregar un te nuevo es una fila en `TeaCatalog`, una linea de receta en
`RecipeProvider` y dos texturas.** Antes eran unas 60 lineas repartidas en seis
archivos por loader.

Lo unico que no sale del catalogo son los ingredientes de cada bolsita, porque
mezclan items de vanilla con items del mod y esos solo existen del lado del
loader. Estan en `RecipeProvider`, una linea por te.

## Que va en cada modulo

| | common | fabric | neoforge |
|---|---|---|---|
| Catalogo de contenido | si | no | no |
| Clases de bloques e items | si | no | no |
| Assets y data | si | no | no |
| Registro | no | `init/` | `blocks/`, `items/` |
| Creative tab | no | `ItemGroupInit` | `ModCreativeModeTab` |
| Entrypoint | no | `BrewingTeaTalesFabric` | `BrewingTeaTalesNeoForge` |
| Cliente (dibujo de la bandeja) | `client/` | `BrewingTeaTalesClient` | `BrewingTeaTalesNeoForgeClient` |
| Render layers | no | (lo lee de la textura) | (lo lee de la textura) |
| Datagen | no | `data/` | no |

## Lo que cada loader hace distinto

**Los items que `common` necesita nombrar.** `DrinkableItem` tiene que devolver
el vaso vacio, `TeaCropBlock` tiene que saber cual es su semilla, y ninguno de
los dos puede importar el registro de un loader. Todos reciben un
`Supplier<Item>` en el constructor: Fabric le pasa un lambda a su campo
estatico, NeoForge le pasa el `DeferredItem`, que ya es un `Supplier`. No hace
falta ningun campo estatico que el loader complete despues.

**Los registros que `common` no puede hacer.** Sonidos, el data component del
endulzante, el serializer de `SweetenRecipe` y el oficio del aldeano si piden
un campo estatico que el loader completa: `ModSounds`, `ModComponents`,
`SweetenRecipe.SERIALIZER`, `ModVillagers.teaMaster`. Fabric los llena en
bloques `static` de `RegistryInit`; NeoForge, en `ModRegistries.shareWithCommon()`
desde `FMLCommonSetupEvent`.

**El render layer de los bloques.** NeoForge lo lee del propio JSON del modelo
(`"render_type": "minecraft:cutout"`). Fabric no tiene equivalente y hay que
declararlo en codigo, en `BrewingTeaTalesClient`. Los modelos llevan el campo
igual, asi que NeoForge no necesita codigo de cliente.

**Compostera y loot de aldea.** Fabric tiene `CompostingChanceRegistry` y
`LootTableEvents`; NeoForge escribe en `ComposterBlock.COMPOSTABLES` y necesita
un global loot modifier (`ModLoot` + `data/brewingteatales/loot_modifier/`).
Las tablas de que se composta y que aparece en los cofres estan en common
(`ModCompostables`, `VillageLoot`), asi que los dos loaders sueltan lo mismo.

**`FoodProperties.PossibleEffect` no tiene la misma firma en los dos lados.**
NeoForge parchea ese record para que el efecto llegue por un `Supplier`. Por eso
`Sweetener` arma la lista de efectos con el `Builder` y nunca con
`new PossibleEffect(...)`: el Builder si es igual en vanilla y en NeoForge.

## Las tazas

Preparar una bebida pasa por la taza puesta en el suelo, no por la mesa de
trabajo:

```
mug_block / glass_mug_block      taza vacia
        + bolsita  ->  <bebida>_block[cup=..., filled=false]
        + leche    ->  ...[milk=true]        (solo boba, lattes y cafe)
        + tetera   ->  ...[filled=true]
        mano vacia ->  te llevas la bebida

tall_glass_block                 vaso alto vacio
        + granos   ->  iced_coffee_block[cup=tall_glass, filled=false]
        + leche    ->  ...[milk=true]
        + hielo    ->  ...[ice=true]         y con eso queda servida
```

Hay **un bloque por bebida** y cada uno guarda en que taza esta (`cup`), si ya
tiene agua (`filled`), si ya tiene leche (`milk`) y si ya tiene hielo (`ice`).
Por eso la misma bebida entra igual en el vaso de vidrio o en la taza de
ceramica.

Con que se empieza cada bebida lo sabe `content/Brewing`: las que tienen
bolsita se deducen del nombre (`bag_<id>` -> `<id>`), y las que no — boba,
lattes y cafe — estan listadas ahi con su ingrediente y si piden leche.

### El vaso alto y las bebidas frias

`Cup.TALL_GLASS` es el tercer recipiente, y existe para una sola bebida: el
cafe helado. A diferencia de la taza y el vaso comun **no es intercambiable**,
y eso se apoya en una sola regla, `Brewing.canBrewIn`:

> una bebida es fria si su recipiente es el vaso alto, y una bebida fria solo
> se puede empezar en vaso alto.

De ahi sale todo lo demas. El vaso alto no acepta el agua de la tetera —
`Brewing.waterCup` no tiene un `water_tall_glass` que devolver, y tira si
alguien llega hasta ahi — asi que quien lo termina es el hielo: `ICE` ocupa el
lugar que en una bebida caliente ocupa el agua. Como la leche, entra en
cualquier orden; lo que sirve la bebida es que ya no le falte ninguno de los
dos. Tampoco larga vapor.

Los dos rechazos — la tetera sobre el vaso alto, y una bolsita en el vaso alto
o los granos en una taza — **avisan por pantalla** (`message.brewingteatales.cold_only`)
en vez de no hacer nada. Un click que no hace nada se lee como un mod roto.

`ICE` queda **afuera de las variantes del blockstate**, igual que `SWEETENER`:
las claves parciales de Minecraft lo cubren, el hielo se dibuja dentro del
modelo servido del vaso alto, y meterlo en el dispatch duplicaria las variantes
de las quince bebidas para dos modelos que no existen.

**Levantar una taza nunca pierde nada**: si esta servida te llevas la bebida, y
si esta a medias vuelven la taza, la bolsita y la leche.

### Modelos y texturas

Tres modelos padre — `cup_empty`, `cup_bag` (con la bolsita colgando del borde)
y `cup_filled` — y de ahi el datagen escribe cuatro modelos por bebida: con
bolsita o servida, en cada una de las dos tazas.

El vaso alto repite la familia entera con su propia forma —`tall_glass_empty`,
`_liquid`, `_filled`, `_ingredient` y `_milk`— porque es otro volumen: tres
tramos huecos que se van ensanchando, de 11 de alto contra los 7 del mug. El
unico que no tiene equivalente es el de la bolsita: en vaso alto no va ninguna
bebida que salga de un saquito. Los tramos **nunca comparten plano** entre si
(cada uno esta en x/z distintos), que es lo que evita el z-fighting; el liquido
se solapa 0.05 en altura por la misma razon.

Ninguno de los dos se dibujo a mano: el perfil salio de `textures/item/iced_coffee.png`,
que ya lo tenia, y las texturas las genera el mismo `make_cup_textures.py` con
los mismos cuadrantes que las tazas. El sprite del vaso vacio tambien sale de
ahi, quedandose con los pixeles donde el azul le gana al rojo — en ese sprite
el vidrio y el cafe estan en paletas separadas.

La bolsita que cuelga usa **el sprite del propio saquito**, asi que se distingue
de lejos cual es sin dibujar nada nuevo.

El pipeline sigue siendo:

```bash
./gradlew :fabric:runDatagen      # blockstates y modelos, desde el catalogo
python tools/make_cup_textures.py # texturas, desde los modelos generados
```

El script no tiene lista propia: lee los modelos generados y de cada uno saca el
material (del sufijo `_ceramic` / `_glass`) y el color del liquido (del sprite
del item de esa bebida).

**Cuidado con la etapa `alt_cup_sprites`**: lee `textures/item/` y escribe en
`textures/item/`, asi que consume su propia salida. Tiene que saltear todo lo
que termine en `_alt` o cada corrida genera `<bebida>_alt_alt`, `_alt_alt_alt`,
y sigue creciendo — llegaron a acumularse 160 texturas basura, todas dentro del
jar. Si se agrega otra etapa que escriba en una carpeta que alguien lee, va la
misma guarda.

## La tetera

En la mano son tres items: `kettle`, `kettle_water` y `kettle_hot`. Hervir
puede ser una **receta de coccion** de vanilla (horno, ahumador y fogata) o
pasar con la tetera apoyada.

Cuanta agua queda es la **durabilidad** de `kettle_hot`: el jugador ve la barra
bajar taza a taza sin que haga falta explicarle nada.

Apoyada, `KettleBlock` guarda todo en el blockstate (`KettleContents`), sin
block entity: hierve sola en 15 segundos si abajo hay algo del tag
`heats_kettle` prendido. `TeaHearthBlock` es el fogon del mod. `KettleItem`
extiende `CupBlockItem`, asi que agachado se apoya y sin agachar se llena — el
mismo gesto que el vaso de vidrio.

## La mesa de infusion

`InfusionTableBlock` tambien vive en el blockstate: tazas de agua, que hay
adentro y en que punto esta. `content/Steep` tiene los tres puntos y cuanto
cambian la duracion de los efectos; el que toca viaja en la bebida servida como
componente `steep`. Una bebida con ese componente no se apoya como bloque,
porque el bloque lo perderia.

## Tazas de porcelana y bandeja

`TeacupBlock` es un solo codigo para los dieciseis colores: la lista
`TeacupBlock.COLORS` da de alta bloques, items, recetas y tags en los dos
loaders. La cantidad (1 a 4) es una propiedad del bloque, como en las velas.

`TeaTrayBlock` es el unico bloque con block entity (`TeaTrayBlockEntity`),
porque lleva items enteros con sus componentes. Tres reglas:

- Los lugares se numeran segun el **mundo** (este +1, sur +2), no segun hacia
  donde mira la bandeja. El click y el dibujo usan la misma cuenta.
- Levantarla o romperla guarda el contenido en el componente `container` del
  item, y apoyarla lo devuelve.
- Que se puede poner lo decide el tag `tea_tray_items`.

`client/TeaTrayRenderer` dibuja las tazas paradas con el modelo de su bloque y
lo demas acostado. Desde 1.21.4 eso se pide cambiando `item_model` por una
de las definiciones de `items/tray/`, que apuntan a los modelos de bloque.

Los modelos y texturas de tazas y bandeja los escribe
`tools/make_teaware.py <carpeta de assets>` `--items`.

## Recursos

- `common/src/main/resources/` — escritos a mano: blockstates, modelos de
  bloque de Blockbench, texturas, `icon.png`, el modelo del mug.
- `common/src/generated/resources/` — salida del datagen: modelos de item,
  recetas, loot tables, advancements, tags y `en_us.json`. **No editar a mano.**

Los dos directorios se exponen por la configuracion `commonResources` y entran
al jar de los dos loaders.

## Comandos

```bash
./gradlew build              # compila los dos jars
./gradlew :fabric:runClient  # Minecraft con Fabric
./gradlew :neoforge:runClient
./gradlew :fabric:runDatagen # regenera common/src/generated/resources
```

El datagen corre **solo desde Fabric** y escribe en `common`, para que los dos
loaders consuman exactamente los mismos datos. No hay datagen de NeoForge.

## Pendientes conocidos

- **La textura del aldeano tea master es un placeholder.** Sale de recolorear
  la del farmer de vanilla en verde
  (`textures/entity/villager/profession/tea_master.png`). Funciona y se lee
  bien, pero conviene reemplazarla por arte propio antes de publicar.
- **Los sonidos `sip` y `pour` no son propios**: `sounds.json` apunta a samples
  de vanilla con otro tono. Los eventos ya existen, asi que reemplazarlos es
  soltar dos `.ogg` en `assets/brewingteatales/sounds/` y cambiar el `name`.
- **Quedan 14 texturas `textures/block/<bebida>_block.png` sin referencia**, de
  cuando el bloque decorativo tenia una textura por bebida en vez del par
  `_ceramic` / `_glass`. No las usa ningun modelo y viajan en el jar; se pueden
  borrar, pero son arte y la decision es del autor.
- **Romper una taza a medio armar no devuelve ni la leche ni el hielo**, solo el
  recipiente y el ingrediente. Levantarla con la mano si devuelve todo. Es de
  antes del vaso alto: `BlockLootProvider.drinkCupTable` nunca miro `MILK`.
- **No hay plugin de EMI**, solo de JEI.

## Compatibilidad

Los dos plugins se descubren distinto en cada loader, y **de los dos lados
Fabric necesita un entrypoint en `fabric.mod.json`**: NeoForge escanea
anotaciones y Fabric no. Si falta el entrypoint el mod carga sin un solo error y
la integracion simplemente no aparece, que es lo peor que puede pasar.

| | Fabric | NeoForge | Donde vive |
|---|---|---|---|
| Jade | entrypoint `jade` | `@WailaPlugin` | una clase por loader |
| JEI | entrypoint `jei_mod_plugin` | `@JeiPlugin` | `common` |

Jade necesita una clase por loader porque su jar para Fabric viene mapeado a
intermediary y hay que dejar que loom lo remapee (`modCompileOnly`); JEI publica
un artefacto de solo API ya en mojmap, y su anotacion esta ahi, asi que el
plugin entero entra en `common` y se escribe una sola vez.

Lo que hay que decir de una taza no esta en ninguno de los dos plugins sino en
`compat/CupInfo`, y las recetas en `compat/CupRecipes`: los dos son codigo de
common que no depende de Jade ni de JEI, asi que los loaders dicen lo mismo.

**Jade exige una traduccion por cada cosa que registre**
(`config.jade.plugin_brewingteatales` y `...cup`) o tira `AssertionError` al
cargar. Es la falla mas comun de este plugin.

## Trabajo especificado, sin empezar

Nada por ahora. Lo unico que quedo anotado esta arriba, en **Pendientes
conocidos**: son cosas chicas y ninguna bloquea.

Si aparece EMI, el trabajo ya esta casi hecho: `compat/CupRecipes` no depende de
JEI, asi que un plugin de EMI seria solo dibujar lo mismo con otra API.
