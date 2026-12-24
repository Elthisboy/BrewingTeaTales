# Changelog

## 2.1.0

More to brew, a plant to grow it from, and a bonus for sitting down with a pastry.

### New teas

- **Jasmine Tea** (Luck), **Mint Tea** (Water Breathing), **Rooibos Tea** (Absorption), **Yerba Mate Tea** (Haste) and **Pu-erh Tea** (Dolphin's Grace).
- Each has its own tea bag, made on top of a plain tea bag (pu-erh on top of black tea): lily of the valley for jasmine, fern for mint, red dye for rooibos, lime dye for yerba mate, brown mushroom for pu-erh.
- The tea master sells them: mint and yerba mate from Journeyman, jasmine, rooibos and pu-erh from Expert.

### Coffee, for real

- **Coffee beans can be planted.** The coffee plant grows like the tea plant: right-click it when ripe to pick beans and it grows back, no replanting. The beans are also the seed.
- **Ground coffee** (two beans) is the base of a new hot drink, **Coffee** (Speed + Haste), brewed in a mug with the kettle.
- **Mocha** (cocoa beans, milk, kettle) and **Pumpkin Spice Latte** (pumpkin pie, milk, kettle) join the lattes.

### The kettle and the tea hearth

- **Tea Hearth**: a small brick stove. Light it with flint and steel or a fire charge, put it out with a shovel. It needs no fuel.
- **The kettle now boils where it stands.** Set a kettle of water on a lit tea hearth, a lit furnace, smoker or blast furnace, or a magma block, and it whistles after 15 seconds. The furnace, smoker and campfire recipes still work.
- A placed kettle keeps its water and its remaining cups. Fill an empty one with a water bucket, sneak with an empty hand to pick any of them up, and sneak to put a full one down anywhere.

### The infusion table

- **Infusion Table**: a glass teapot where tea takes its time. Pour in up to three cups of water from a hot kettle, add **one** tea bag (or ground coffee) for all of them, and serve with an empty mug or glass mug.
- **When you serve it matters.** For the first 20 seconds the tea is weak (effects last half as long). Then the bell rings and it is just right for 40 seconds (effects last 50% longer). After that it is over-steeped (25% shorter).
- The hourglass and the steam show how it is going; an empty hand or Jade tells you in words, and a comparator reads 5, 10 or 15.
- Sneak with an empty hand to pour it out. A steeped cup is for drinking and cannot be set down as a block.

### Porcelain teacups and the tea tray

- **16 porcelain teacups**, one per dye: craft a mug with a dye, or repaint a teacup with another one. They are for show: up to four sit on one block, and sneaking with an empty hand picks them up one at a time.
- **Tea Tray** (two gold nuggets and three planks): holds up to four cups, drinks or pastries, and shows them. Click a corner to put something down, click it with an empty hand to take it back.
- Sneak with an empty hand to pick up the tray **with everything on it**. A steeped tea stays steeped. Datapacks can add more to it with `brewingteatales:tea_tray_items`.

### Pastries and tea time

- New pastries: **Scone**, **Macaron** and **Biscotti**.
- **Tea time**: eat a pastry within 45 seconds of drinking a drink (either order) and you get Regeneration and Absorption for a while.
- "The Whole Table" now asks for every pastry; the coffee advancement asks you to plant beans and brew a cup.

### Wandering trader

- The wandering trader now carries jasmine and pu-erh tea bags, macarons and ground coffee besides seeds and beans.

### Works with other mods

All of this is optional: nothing is bundled and nothing is required.

- **Patchouli** (1.21.1 and 26.1): *The Tea Table Companion*, a guide book in English and Spanish. Craft it with a book and tea leaves.
- **Create** (1.21.1, 1.21.11 and 26.1 to 26.3): mill coffee beans, fill kettles, mugs and glass mugs with a spout, and boil a kettle on a lit blaze burner. Cups travel upright on belts.
- **Farmer's Delight**: the tea hearth is a heat source for its cooking pots, and a knife and cutting board turn coffee beans into ground coffee.
- More common tags: `c:drinks/tea`, `c:drinks/water`, `c:drinks/watery` and `c:foods/cookie`.
- Mod Menu shows links to the mod's pages.

### Fixed

- NeoForge: village house chests hold tea seeds, as they already did on Fabric.
- The advancements for the first tea plant, first tea, lattes and coffee asked you to carry **every** item of their list at once. Any one of them is enough now, and "The Whole Table" counts pastries one by one.

### Under the hood

- Every new drink can be placed as a cup and has its own sprite and cup textures.
- New `c:crops/coffee` and `c:seeds/coffee` tags.
- In-game test for both loaders (`:fabric:runClientTest`, `:neoforge:runClientTest`): brews every drink the way a player does and checks effects, the coffee plant, recipes, trades, tea time, models and names.


## 2.0.0

The mod has been rebuilt from scratch. Brewing a cup of tea used to mean
dropping a tea bag and a glass of water into a crafting grid: two clicks and
done. **Now you actually brew it** — put the kettle on, heat the water, build
the cup — and that's what earns this version its number.

Along the way, Fabric and NeoForge now come from the same code, so the two
versions can no longer drift apart.

### Brewing a cup

**No drink is crafted anymore.** There's one way to make one, and it's physical:

1. **Place the cup** on the ground.
2. **Add the tea bag** — or the ingredient, for drinks that don't use one.
3. **Pour in the milk**, if the drink calls for it.
4. **Pour the boiling kettle over it.**

Milk and water can go in either order, and **picking up a half-made cup gives
you everything back**: the container, the tea bag and the milk. Changing your
mind costs you nothing.

Still crafted at a table: tea bags, containers, pastries, the kettle and the
tea stand.

### The kettle

All of it lives in your hand, not in a block:

1. **Right-click water** with an empty kettle to fill it. It holds 5 cups.
2. **Put it in a furnace, smoker or campfire** and it comes out boiling. The
   durability bar shows how much water is left.
3. **Right-click a cup on the ground** to pour one serving.

An empty kettle can also be placed as decoration with sneak + right-click.

### Cups

A placed cup used to be a solid cube with an almost blank texture. Now it's a
real cup: **hollow, with a handle**, and you can see the drink inside.

**All fifteen drinks can be placed**, not just green tea. Each one takes its
colour from its own item sprite, and glass mugs render translucent. A
freshly poured drink gives off steam.

Place them with **right-click**, pick them up with **sneak + right-click**.
Without sneaking, right-click does what it always did: drink it, or fill the
glass if you're aiming at water.

In your inventory and in your hand they show as their **pixel art sprite**, not
as the block.

### The tall glass and iced coffee

Iced coffee now has **a glass of its own**: tall, no handle, tapering toward the
bottom. It's the only cold drink in the mod, so it's built differently — **no
kettle water, ice instead**:

1. Place the **tall glass**.
2. Add the **coffee beans**.
3. The **milk**.
4. The **ice**, and it's served. You can see the cubes inside.

The tall glass only takes cold drinks and every other cup only takes hot ones.
Use the wrong container and the game tells you, instead of doing nothing. Cold
drinks don't steam.

### Sweeten your tea

Any drink plus **honey** or **sugar**, either at a crafting table or poured
straight onto a cup you've already served:

- **Honeyed** drinks feed you more.
- **Sweetened** with sugar, the effect goes up a level but lasts half as long.

It adds no new items: the same drink changes its name and its effect, so the
creative menu still has one entry per drink.

### The tea master villager

Build a **tea stand** and an unemployed villager will take the job. They buy
leaves and matcha, and sell seeds, empty tea bags, the containers, and from
expert level the tea bags that don't come from common flowers. At master level
they sell the only **galaxy tea** bag you can get without going to the End.

### Coffee

**Coffee beans** are sold by the tea master and occasionally by the wandering
trader. They can't be farmed.

### Harvest without breaking the plant

A grown tea plant is harvested with **right-click**: it drops leaves and grows
back on its own, like sweet berries. No breaking and replanting.

### Every drink tells you what it does

Tooltips show a flavour line and **the effects with their durations**, in the
same format potions use. If you sweetened it, the numbers shown are the
adjusted ones.

### With Jade, you can see what a cup is missing

Point at a cup and it tells you where it's at: ready to drink, or still waiting
on milk, ice or boiling water. No more guessing why it won't pour.

### With JEI, every recipe is listed

Since brewing is no longer an ordinary recipe, JEI had no way to show it. There
are now **two sections of our own**:

- **Preparing a Cup**, with the steps for each of the fifteen drinks.
- **Sweetening**, which never showed up anywhere before because the result
  depends on which drink you use.

### Effects

Every drink does something different. Fabric and NeoForge used to give different
effects for the same tea, and several NeoForge teas all repeated Health Boost.

| Drink | Effect |
|---|---|
| Tea | none |
| Green Tea | Health Boost |
| Matcha Tea | Regeneration |
| Chai Tea | Strength |
| Earl Grey Tea | Night Vision |
| Chamomile Tea | Fire Resistance |
| Black Tea | Resistance |
| Cinnamon Tea | Speed |
| Hibiscus Flower Tea | Instant Health |
| Butterfly Pea Tea | Slow Falling |
| Galaxy Tea | Jump Boost II + Haste + Health Boost II |
| Boba Tea | Absorption II |
| Matcha Latte | Regeneration + Resistance |
| Chai Latte | Strength + Speed |
| Iced Coffee | Speed II + Haste |

Teas are light food (2). Lattes, boba, coffee and pastries feed you like a meal
(4).

### Other changes

- **There's a plain tea now**, no effects, for when you just want tea.
- **Tea seeds turn up in village house chests.** Crafting them used to be the
  only way to start.
- **The wandering trader** carries seeds and coffee beans.
- **Everything composts**: leaves, seeds, matcha, tapioca, tea bags and
  pastries.
- **The mod is translated to Spanish** (Spain, Mexico and Argentina).
- **Ten advancements of its own**, from planting your first seed to brewing
  every tea.
- **Its own drinking sound**, distinct from eating.
- **Galaxy tea now costs chorus fruit** instead of pink dye. It was too cheap
  for the mod's premium tea.
- **Conventional `c:` tags** (`c:foods`, `c:drinks`, `c:crops`, `c:seeds`) let
  other mods recognise the mod's content.

### Fixes

- **Kettles and glasses fill again when you aim at water.** If there was a block
  behind the water within reach, the click ended up placing the container on the
  bottom instead of filling it.
- **The glass isn't lost anymore.** Drinking a tea while holding more than one
  used to swallow the empty glass. Now it always comes back, and drops on the
  floor if your inventory is full.
- **Teas sound like a drink**, not like food.
- **Filling a glass behaves like a vanilla bottle**: it respects area protection,
  it plays a sound, and with a stack of glasses it uses one instead of replacing
  the whole stack.
- **The tea plant always returns its seed.** Breaking it at the wrong stage used
  to leave you with nothing.
- **The creative menu no longer sorts by tags**, so the order is always the same.
- **Name fixes**: "Bag Green tea" → "Bag Green Tea", "Earl Grey tea" → "Earl
  Grey Tea", "Matcha latte" → "Matcha Latte". The glass of water is now "Glass
  of Water" and the bags are "Tea Bag" / "Empty Tea Bag".
