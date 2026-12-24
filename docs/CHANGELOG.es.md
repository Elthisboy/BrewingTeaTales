# Changelog

## 2.1.0

Más para preparar, una planta de donde sacarlo y un premio por sentarse a comer algo dulce.

### Tés nuevos

- **Té de jazmín** (Suerte), **té de menta** (Respiración acuática), **té de rooibos** (Absorción), **yerba mate** (Prisa minera) y **té pu-erh** (Gracia del delfín).
- Cada uno tiene su saquito, que sale de un saquito común (el pu-erh, de uno de té negro): lirio de los valles para el jazmín, helecho para la menta, tinte rojo para el rooibos, tinte lima para la yerba mate y hongo marrón para el pu-erh.
- El tea master los vende: menta y yerba mate desde oficial, y jazmín, rooibos y pu-erh desde experto.

### Café de verdad

- **Los granos de café se plantan.** El cafeto crece como la planta de té: click derecho cuando está maduro y vuelve a crecer solo. El grano también es la semilla.
- El **café molido** (dos granos) es la base de una bebida caliente nueva, el **café** (Velocidad y Prisa minera).
- El **moca** (cacao, leche y tetera) y el **latte de calabaza y especias** (tarta de calabaza, leche y tetera) se suman a los lattes.

### La tetera y el fogón

- **Fogón de té**: una cocinita de ladrillo. Se prende con encendedor o carga ígnea, se apaga con una pala y no gasta combustible.
- **La tetera ahora hierve apoyada.** Con agua y sobre un fogón prendido, un horno, ahumador o alto horno prendido, o un bloque de magma, silba a los 15 segundos. Las recetas de horno, ahumador y fogata siguen andando.
- Apoyada conserva el agua y las tazas que le quedan. La vacía se llena con un cubo de agua, cualquiera se levanta agachado y con la mano vacía, y una llena se apoya donde sea agachándose.

### La mesa de infusión

- **Mesa de infusión**: una tetera de vidrio donde el té se toma su tiempo. Ponele hasta tres tazas de agua de la tetera hirviendo, **un solo** saquito (o café molido) para todas, y servilo con una taza vacía de cerámica o de vidrio.
- **Importa cuándo lo servís.** Los primeros 20 segundos sale flojo (los efectos duran la mitad). Después suena la campanita y está en su punto por 40 segundos (duran un 50% más). Si se te pasa, queda pasado (duran un 25% menos).
- El reloj de arena y el vapor muestran cómo va; la mano vacía o Jade lo dicen con palabras, y un comparador lee 5, 10 o 15.
- Agachado y con la mano vacía se tira. Una taza infusionada es para tomar: no se apoya como bloque.

### Tazas de porcelana y bandeja

- **16 tazas de porcelana**, una por tinte: una taza y un tinte, o repintá una ya pintada con otro. Son de adorno: entran hasta cuatro por bloque y, agachado y con la mano vacía, se levantan de a una.
- **Bandeja de té** (dos pepitas de oro y tres tablas): lleva hasta cuatro tazas, bebidas o facturas a la vista. Click en una esquina para apoyar, y con la mano vacía para sacar.
- Agachado y con la mano vacía se levanta la bandeja **con todo encima**. Un té infusionado sigue infusionado. Los datapacks pueden sumarle cosas con `brewingteatales:tea_tray_items`.

### Facturas y la hora del té

- Facturas nuevas: **scone**, **macaron** y **biscotti**.
- **La hora del té**: comé una factura dentro de los 45 segundos de haber tomado algo (o al revés) y ganás Regeneración y Absorción por un rato.
- "La mesa servida" ahora pide todas las facturas; el logro del café pide plantar granos y preparar una taza.

### Vendedor ambulante

- Ahora también trae saquitos de jazmín y pu-erh, macarons y café molido, además de semillas y granos.

### Con otros mods

Todo esto es opcional: no viene ningún mod adentro y no hace falta ninguno.

- **Patchouli** (1.21.1 y 26.1): *El compañero de la mesa de té*, una guía en inglés y español. Se craftea con un libro y hojas de té.
- **Create** (1.21.1, 1.21.11 y 26.1 a 26.3): molé granos de café, llená teteras, tazas y vasos con el surtidor, y herví la tetera sobre un quemador de blaze prendido. Las tazas viajan paradas en la cinta.
- **Farmer's Delight**: el fogón de té calienta sus ollas, y con cuchillo y tabla los granos de café salen molidos.
- Más tags comunes: `c:drinks/tea`, `c:drinks/water`, `c:drinks/watery` y `c:foods/cookie`.
- Mod Menu muestra enlaces a las páginas del mod.

### Arreglos

- NeoForge: los cofres de las casas de aldea traen semillas de té, como ya pasaba en Fabric.
- Los logros de la primera planta, el primer té, los lattes y el café pedían llevar **toda** su lista a la vez. Ahora alcanza con cualquiera, y "La mesa servida" cuenta las facturas de a una.

### Por dentro

- Toda bebida nueva se puede apoyar como taza y tiene su sprite y sus texturas.
- Tags nuevos `c:crops/coffee` y `c:seeds/coffee`.
- Prueba dentro del juego para los dos loaders (`:fabric:runClientTest`, `:neoforge:runClientTest`).


## 2.0.0

El mod está rehecho de cero. Antes, preparar un té era tirar un saquito y un
vaso de agua en la mesa de trabajo: dos clicks y listo. **Ahora el té se
prepara de verdad** — se pone la pava, se calienta el agua, se arma la taza —
y eso es lo que le da el número a la versión.

De paso, Fabric y NeoForge pasan a salir del mismo código, así que las dos
versiones ya no se desincronizan.

### Preparar una taza

**Ninguna bebida se craftea más.** Hay un solo camino y es el físico:

1. **Apoyá la taza** en el suelo.
2. **Ponele el saquito** — o el ingrediente, si la bebida no lleva saquito.
3. **Echale la leche**, si la pide.
4. **Servile la tetera hirviendo.**

El orden entre la leche y el agua no importa, y **levantar una taza a medio
armar te devuelve todo**: el recipiente, el saquito y la leche. No se pierde
nada por arrepentirse.

Lo que sí se sigue armando en la mesa: los saquitos, los recipientes, las
facturas, la tetera y la mesita.

### La tetera

Toda la mecánica está en la mano, no en un bloque:

1. **Click derecho en agua** con la tetera vacía y se llena. Rinde 5 tazas.
2. **Al horno, al ahumador o a la fogata** — sale con el agua hirviendo. La
   barra de durabilidad te dice cuánta agua le queda.
3. **Click derecho sobre una taza puesta** y sirve una.

La tetera vacía además se puede apoyar como adorno, agachado + click derecho.

### Las tazas

La taza apoyada estaba modelada como un cubo macizo con una textura casi en
blanco. Ahora es una taza de verdad: **hueca, con asa**, y se le ve la bebida
adentro.

**Las quince bebidas se pueden apoyar**, no solo el té verde. El color de cada
una sale del color de su propio ítem, y los vasos de vidrio se ven translúcidos.
Una bebida recién servida larga vapor.

Se colocan con **click derecho** y se levantan **agachado + click derecho**. Sin
agacharse, el click hace lo de siempre: tomar la bebida, o llenar el vaso si
estás apuntando al agua.

En el inventario y en la mano se ven como su **sprite pixel art**, no como el
bloque.

### El vaso alto y el café helado

El café helado tiene **su propio vaso**: alto, sin asa, más angosto abajo. Es la
única bebida fría del mod, así que se arma distinto — **no lleva agua de la
tetera, lleva hielo**:

1. Apoyá el **vaso alto**.
2. Ponele los **granos de café**.
3. La **leche**.
4. El **hielo**, y con eso queda servido. Se le ven los cubitos adentro.

El vaso alto es solo para bebidas frías y el resto de las tazas solo para
calientes: si te equivocás de recipiente, el juego te avisa en vez de no hacer
nada. Una bebida fría tampoco larga vapor.

### Endulzá el té

Cualquier bebida más **miel** o **azúcar**, en la mesa de trabajo o echándoselo
directamente a una taza ya servida:

- **Con miel** alimenta más.
- **Endulzado** con azúcar, el efecto sube un nivel pero dura la mitad.

No agrega ítems nuevos: la misma bebida cambia de nombre y de efecto, así que el
menú creativo sigue teniendo una entrada por bebida.

### El aldeano maestro del té

Armá una **mesita de té** y un aldeano sin oficio la toma como lugar de trabajo.
Compra hojas y matcha, y vende semillas, saquitos vacíos, los recipientes, y a
partir del nivel experto los saquitos que no salen de flores comunes. En nivel
maestro vende el único saquito de **té galaxia** que se consigue sin ir al End.

### Café

Los **granos de café** los vende el maestro del té y a veces el wandering
trader. No se cultivan.

### La planta se cosecha sin romperla

Una planta madura se cosecha con **click derecho**: da hojas y vuelve a brotar
sola, como los sweet berries. No hay que romperla ni replantar.

### Cada bebida dice qué hace

El tooltip muestra una línea de sabor y **los efectos con su duración**, con el
mismo formato que usan las pociones. Si la endulzaste, muestra los valores ya
cambiados.

### Con Jade, se ve qué le falta a cada taza

Apuntar a una taza te dice en qué anda: si está lista, o si le falta la leche,
el hielo o el agua hirviendo. Nada de adivinar por qué no se sirve.

### Con JEI, están todas las recetas

Como preparar una bebida ya no es una receta común, JEI no tenía cómo mostrarla.
Hay **dos secciones propias**:

- **Preparar una taza**, con los pasos de cada una de las quince bebidas.
- **Endulzar**, que antes no aparecía en ningún lado porque el resultado depende
  de qué bebida le pongas.

### Efectos

Cada bebida da algo distinto. Antes Fabric y NeoForge daban efectos diferentes
para el mismo té, y en NeoForge varios repetían Health Boost.

| Bebida | Efecto |
|---|---|
| Té | ninguno |
| Verde | Health Boost |
| Matcha | Regeneration |
| Chai | Strength |
| Earl Grey | Night Vision |
| Manzanilla | Fire Resistance |
| Negro | Resistance |
| Canela | Speed |
| Hibisco | Instant Health |
| Flor de mariposa | Slow Falling |
| Galaxia | Jump Boost II + Haste + Health Boost II |
| Boba | Absorption II |
| Latte de matcha | Regeneration + Resistance |
| Latte de chai | Strength + Speed |
| Café helado | Speed II + Haste |

Los tés alimentan poco (2); los lattes, el boba, el café y las facturas
alimentan como una comida (4).

### Otras cosas

- **Hay un té común**, sin efectos, para cuando solo querés un té.
- **Las semillas de té aparecen en los cofres de las casas de aldea.** Antes la
  única forma de empezar era craftearlas.
- **El wandering trader** trae semillas y granos de café.
- **Todo se puede compostar**: hojas, semillas, matcha, tapioca, saquitos y
  facturas.
- **El mod está en castellano** (España, México y Argentina).
- **Logros propios**: diez, desde plantar la primera semilla hasta preparar
  todos los tés.
- **Sonido propio al tomar**, distinto al de comer.
- **El té galaxia pide chorus fruit** en vez de tinte rosa. Era barato para ser
  el té premium del mod.
- **Los tags convencionales `c:`** (`c:foods`, `c:drinks`, `c:crops`, `c:seeds`)
  hacen que otros mods reconozcan el contenido.

### Arreglos

- **La tetera y el vaso se llenan apuntando al agua.** Si había un bloque detrás
  del agua al alcance de la mano, el click terminaba apoyando el recipiente en
  el fondo en vez de llenarlo.
- **El vaso ya no se pierde.** Si tomabas un té teniendo más de uno en la mano,
  el vaso vacío no volvía. Ahora vuelve siempre, y si no entra en el inventario
  cae al piso.
- **Los tés suenan a bebida**, no a comida.
- **Llenar el vaso funciona como una botella de vanilla**: respeta la protección
  de la zona, suena, y si tenías varios vasos consume uno solo en vez de
  reemplazar la pila entera.
- **La planta de té siempre devuelve la semilla.** Antes, romperla en la etapa
  equivocada te dejaba sin nada.
- **El menú creativo no depende más de los tags** para ordenarse, así que el
  orden es siempre el mismo.
- **Nombres corregidos**: "Bag Green tea" → "Bag Green Tea", "Earl Grey tea" →
  "Earl Grey Tea", "Matcha latte" → "Matcha Latte". El vaso con agua pasa a
  llamarse "Glass of Water" y las bolsitas "Tea Bag" / "Empty Tea Bag".

---

Las dos entradas que siguen son **hitos internos** del desarrollo de la 2.0.0.
No se publicaron por separado y todo lo suyo está arriba; quedan como historia.

## 1.2.0

### La tetera

Se llena, se hierve y se sirve. Toda la mecánica está en la mano, no en un
bloque:

1. **Click derecho en agua** con la tetera vacía y se llena. Rinde 5 tazas.
2. **Al horno, al ahumador o a la fogata** — sale con el agua hirviendo. La
   barra de durabilidad te dice cuánta agua le queda.
3. Se sirve sobre una taza puesta en el suelo *(en camino)*.

La tetera vacía además se puede apoyar como adorno, agachado + click derecho.

### La planta se cosecha sin romperla

Una planta madura ahora se cosecha con **click derecho**: da hojas y vuelve a
brotar sola, como los sweet berries. No hay que romperla ni replantar.

### Endulzá el té

Cualquier bebida más **miel** o **azúcar** en la mesa de trabajo:

- **Con miel** alimenta más.
- **Endulzado** con azúcar, el efecto sube un nivel pero dura la mitad.

No agrega items nuevos: el mismo té cambia de nombre y de efecto, así que el
menú creativo sigue teniendo una entrada por bebida.

### El aldeano maestro del té

Armá una **mesita de té** y un aldeano sin oficio la toma como lugar de
trabajo. Compra hojas y matcha, y vende semillas, saquitos vacíos, los
recipientes, y a partir del nivel experto los saquitos que no salen de flores
comunes. En nivel maestro vende el único saquito de **té galaxia** que se
consigue sin ir al End.

### Café

Los **granos de café** los vende el maestro del té y a veces el wandering
trader. Con agua, hielo y leche sale un **café helado**, que da Velocidad II y
Prisa.

### Las tazas

La taza apoyada estaba modelada como un cubo macizo con una textura casi en
blanco. Ahora es una taza de verdad: **hueca, con asa**, y se le ve la bebida
adentro.

**Todas las bebidas se pueden apoyar**, no solo el té verde: los once tés, los
dos lattes, el café helado, la taza vacía y el vaso de vidrio. El color de cada
una sale del color de su propio ítem, y los vasos de vidrio se ven
translúcidos.

Se colocan **agachado + click derecho**. Sin agacharse, el click derecho hace
lo de siempre: tomar la bebida, o llenar el vaso si estás apuntando al agua.

En el inventario y en la mano se ven como su **sprite pixel art**, no como el
bloque.

### Cada bebida dice qué hace

El tooltip ahora muestra una línea de sabor y **los efectos con su duración**,
con el mismo formato que usan las pociones. Si la endulzaste, muestra los
valores ya cambiados.

### Otras cosas

- **Las semillas de té aparecen en los cofres de las casas de aldea.** Antes la
  única forma de empezar era craftearlas.
- **El wandering trader** trae semillas y granos de café.
- **Todo se puede compostar**: hojas, semillas, matcha, tapioca, saquitos y
  facturas.
- **El mod está en castellano** (España, México y Argentina).
- **Logros propios**: diez, desde plantar la primera semilla hasta preparar los
  once tés.
- **Sonido propio al tomar**, distinto al de comer.
- **El té galaxia ahora pide chorus fruit** en vez de tinte rosa. Era barato
  para ser el té premium del mod.
- **Los tags convencionales `c:`** (`c:foods`, `c:drinks`, `c:crops`, `c:seeds`)
  hacen que otros mods reconozcan el contenido.

## 1.1.0

Primera version con un solo codigo para los dos loaders. Para el jugador cambia
poco; lo grande es que de ahora en mas Fabric y NeoForge salen siempre iguales.

### Arreglos

- **El vaso ya no se pierde.** Si tomabas un te teniendo mas de uno en la mano,
  el vaso vacio no volvia. Ahora vuelve siempre, y si no entra en el inventario
  cae al piso.
- **Los tes suenan a bebida**, no a comida.
- **Llenar el vaso funciona como una botella de vanilla**: respeta la
  proteccion de la zona, suena, y si tenias varios vasos consume uno solo en vez
  de reemplazar la pila entera.
- **La planta de te siempre devuelve la semilla.** Antes, romperla en la etapa
  equivocada te dejaba sin nada.
- **El menu creativo no depende mas de los tags** para ordenarse, asi que el
  orden es siempre el mismo.
- **Nombres corregidos**: "Bag Green tea" → "Bag Green Tea", "Earl Grey tea" →
  "Earl Grey Tea", "Matcha latte" → "Matcha Latte". El vaso con agua pasa a
  llamarse "Glass of Water" y las bolsitas "Tea Bag" / "Empty Tea Bag".

### Balance

Los efectos de cada te ahora son distintos entre si en las dos versiones: antes
Fabric y NeoForge daban efectos diferentes para el mismo te, y en NeoForge
varios repetian Health Boost.

| Te | Efecto |
|---|---|
| Green | Health Boost |
| Matcha | Regeneration |
| Chai | Strength |
| Earl Grey | Night Vision |
| Chamomile | Fire Resistance |
| Black | Resistance |
| Cinnamon | Speed |
| Hibiscus | Instant Health |
| Butterfly Pea | Slow Falling |
| Galaxy | Jump Boost II + Haste + Health Boost II |
| Boba | Absorption II |
| Matcha Latte | Regeneration + Resistance |
| Chai Latte | Strength + Speed |

Los tes alimentan poco (2) y los lattes, el boba y las facturas alimentan como
una comida (4).

### Interno

- Un solo repo con `common` / `fabric` / `neoforge`. Los dos loaders usan Mojang
  mappings.
- Todo el contenido sale de una tabla, `TeaCatalog`. Agregar un te es una fila.
- El datagen genera modelos, recetas, loot, tags y traducciones.
