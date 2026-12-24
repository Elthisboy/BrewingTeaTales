package com.elthisboy.brewingteatales.test;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.blocks.CupBlock;
import com.elthisboy.brewingteatales.blocks.DrinkCupBlock;
import com.elthisboy.brewingteatales.blocks.InfusionTableBlock;
import com.elthisboy.brewingteatales.blocks.KettleBlock;
import com.elthisboy.brewingteatales.blocks.KettleContents;
import com.elthisboy.brewingteatales.blocks.TeaHearthBlock;
import com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity;
import com.elthisboy.brewingteatales.blocks.TeacupBlock;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.FoodDef;
import com.elthisboy.brewingteatales.content.ModComponents;
import com.elthisboy.brewingteatales.content.Steep;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.items.Drinking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Comprobaciones del servidor: preparar bebidas de verdad, cultivo, recetas, trueques. Comun a los loaders. */
public final class BrewingChecks {

    private static final BlockPos LAB = new BlockPos(0, 101, 0);

    private BrewingChecks() {
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.getValue(BrewingTeaTales.id(path));
    }

    private static Block block(String path) {
        return BuiltInRegistries.BLOCK.getValue(BrewingTeaTales.id(path));
    }

    private static ItemStack stack(String path) {
        return new ItemStack(item(path));
    }

    private static net.minecraft.world.InteractionResult use(ServerLevel level, ServerPlayer player, BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        return level.getBlockState(pos).useItemOn(stack, level, player, InteractionHand.MAIN_HAND, hit);
    }

    /** Todo lo que el servidor puede comprobar. Va en el hilo del servidor. */
    public static void run(MinecraftServer server, Check check) {
        ServerLevel level = server.overworld();
        ServerPlayer player = server.getPlayerList().getPlayers().get(0);

        registry(check);
        starters(check);
        recipes(server, check);
        trades(check, server.overworld());
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            brew(level, player, drink, check);
        }
        effects(level, player, check);
        coffeeCrop(level, player, check);
        pastries(level, player, check);
        teaTime(level, player, check);
        kettle(level, player, check);
        infusion(level, player, check);
        advancement(level, player, check);
        loot(level, check);
        villageChest(level, check);
        teacups(level, player, check);
        tray(level, player, check);
    }

    private static void teaTime(ServerLevel level, ServerPlayer player, Check check) {
        player.removeAllEffects();
        ItemStack tea = stack("green_tea");
        tea.getItem().finishUsingItem(tea, level, player);
        player.removeAllEffects();
        ItemStack scone = stack("scone");
        scone.getItem().finishUsingItem(scone, level, player);
        boolean bonus = player.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION)
                && player.hasEffect(net.minecraft.world.effect.MobEffects.ABSORPTION);
        player.removeAllEffects();
        ItemStack lone = stack("scone");
        lone.getItem().finishUsingItem(lone, level, player);
        boolean none = !player.hasEffect(net.minecraft.world.effect.MobEffects.ABSORPTION);
        player.removeAllEffects();
        check.accept("tea time: drink + pastry gives the bonus, a lone pastry does not", bonus && none,
                "bonus=" + bonus + " lone=" + none);
    }

    private static void registry(Check check) {
        List<String> missing = new ArrayList<>();
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (!BuiltInRegistries.ITEM.containsKey(BrewingTeaTales.id(drink.id()))) {
                missing.add(drink.id());
            }
            if (drink.hasBag() && !BuiltInRegistries.ITEM.containsKey(BrewingTeaTales.id(drink.bagId()))) {
                missing.add(drink.bagId());
            }
            if (drink.placeable() && !BuiltInRegistries.BLOCK.containsKey(BrewingTeaTales.id(drink.blockId()))) {
                missing.add(drink.blockId());
            }
        }
        for (FoodDef pastry : TeaCatalog.PASTRIES) {
            if (!BuiltInRegistries.ITEM.containsKey(BrewingTeaTales.id(pastry.id()))) {
                missing.add(pastry.id());
            }
        }
        for (String path : List.of("ground_coffee", "coffee_beans")) {
            if (!BuiltInRegistries.ITEM.containsKey(BrewingTeaTales.id(path))) {
                missing.add(path);
            }
        }
        check.accept("every drink, bag, pastry and block is registered", missing.isEmpty(), missing.toString());
        check.accept("coffee crop block is registered",
                BuiltInRegistries.BLOCK.containsKey(BrewingTeaTales.id("coffee_crop")), "coffee_crop");
        check.accept("catalog has 23 drinks",
                TeaCatalog.DRINKS.size() == 23, String.valueOf(TeaCatalog.DRINKS.size()));
    }

    private static void starters(Check check) {
        List<String> bad = new ArrayList<>();
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            ItemStack starter = new ItemStack(Brewing.starterItem(drink));
            DrinkDef back = Brewing.fromStarter(starter).orElse(null);
            if (back != drink) {
                bad.add(drink.id() + " -> " + (back == null ? "none" : back.id()));
            }
        }
        check.accept("every drink starts from a unique item", bad.isEmpty(), bad.toString());
    }

    private static void recipes(MinecraftServer server, Check check) {
        List<String> missing = new ArrayList<>();
        List<String> ids = new ArrayList<>(List.of("tea_tray", "white_teacup", "black_teacup", "tea_hearth", "infusion_table", "ground_coffee", "scone", "macaron", "biscotti"));
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (drink.hasBag()) {
                ids.add(drink.bagId());
            }
        }
        for (String id : ids) {
            Identifier key = BrewingTeaTales.id(id);
            if (server.getRecipeManager().byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, key)).isEmpty()) {
                missing.add(id);
            }
        }
        check.accept("crafting recipes exist (bags, ground coffee, pastries)", missing.isEmpty(), missing.toString());
    }

    private static void trades(Check check, net.minecraft.server.level.ServerLevel level) {
        var registry = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.VILLAGER_TRADE);
        List<String> ids = registry.keySet().stream()
                .filter(id -> id.getNamespace().equals(BrewingTeaTales.MOD_ID)).map(Identifier::getPath).toList();
        check.accept("trades are data: 17 tea master + 6 wandering trader", ids.size() == 23, ids.size() + " " + ids);
        var wandering = registry.get(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.VILLAGER_TRADE, BrewingTeaTales.id("wandering_trader/macaron")));
        check.accept("wandering trader trade has the macaron", wandering.isPresent(), "");
        var tag = registry.get(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.VILLAGER_TRADE,
                Identifier.withDefaultNamespace("wandering_trader/uncommon")));
        check.accept("wandering trader pool includes our trades",
                tag.isPresent() && tag.get().stream().anyMatch(h -> h.unwrapKey().orElseThrow().identifier().getNamespace().equals(BrewingTeaTales.MOD_ID)), "");
        boolean levels = true;
        for (int lvl = 1; lvl <= 5; lvl++) {
            levels &= level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.TRADE_SET)
                    .get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.TRADE_SET,
                            BrewingTeaTales.id("tea_master/level_" + lvl))).isPresent();
        }
        check.accept("tea master has a trade set per level", levels, "");
    }

    /** Taza -> starter -> (leche) -> agua hirviendo, como lo hace un jugador. */
    private static void brew(ServerLevel level, ServerPlayer player, DrinkDef drink, Check check) {
        boolean cold = Brewing.isCold(drink);
        Cup cup = drink.cup();
        String cupBlock = switch (cup) {
            case GLASS -> "glass_mug_block";
            case CERAMIC -> "mug_block";
            case TALL_GLASS -> "tall_glass_block";
        };
        level.setBlockAndUpdate(LAB, block(cupBlock).defaultBlockState());
        use(level, player, LAB, new ItemStack(Brewing.starterItem(drink)));
        if (Brewing.needsMilk(drink)) {
            use(level, player, LAB, new ItemStack(Items.MILK_BUCKET));
        }
        if (cold) {
            use(level, player, LAB, new ItemStack(Items.ICE));
        } else {
            use(level, player, LAB, stack("kettle_hot"));
        }
        BlockState state = level.getBlockState(LAB);
        boolean ok = state.is(block(drink.blockId())) && state.getValue(DrinkCupBlock.FILLED);
        check.accept("brewing " + drink.id() + " ends in a filled cup", ok, state.toString());
        level.setBlockAndUpdate(LAB, Blocks.AIR.defaultBlockState());
    }

    /** Beber cada bebida da los efectos del catalogo. */
    private static void effects(ServerLevel level, ServerPlayer player, Check check) {
        List<String> bad = new ArrayList<>();
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            player.removeAllEffects();
            ItemStack drinkStack = stack(drink.id());
            drinkStack.getItem().finishUsingItem(drinkStack, level, player);
            for (MobEffectInstance wanted : drink.food().effects()) {
                if (!com.elthisboy.brewingteatales.compat.Mc.isInstant(wanted.getEffect().value()) && !player.hasEffect(wanted.getEffect())) {
                    bad.add(drink.id() + ":" + wanted.getDescriptionId());
                }
            }
        }
        player.removeAllEffects();
        check.accept("drinking every drink applies its effects", bad.isEmpty(), bad.toString());
    }

    private static void coffeeCrop(ServerLevel level, ServerPlayer player, Check check) {
        BlockPos farm = LAB.below(1);
        BlockPos crop = LAB;
        level.setBlockAndUpdate(farm, Blocks.FARMLAND.defaultBlockState());
        level.setBlockAndUpdate(crop, block("coffee_crop").defaultBlockState().setValue(CropBlock.AGE, 7));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(crop), Direction.UP, crop, false);
        InteractionResult result = level.getBlockState(crop).useWithoutItem(level, player, hit);
        int age = level.getBlockState(crop).getValue(CropBlock.AGE);
        int beans = level.getEntitiesOfClass(ItemEntity.class, new AABB(crop).inflate(2.0),
                e -> e.getItem().is(item("coffee_beans"))).stream().mapToInt(e -> e.getItem().getCount()).sum();
        check.accept("ripe coffee plant yields beans and regrows", result.consumesAction() && age == 3 && beans >= 1,
                "age=" + age + " beans=" + beans + " " + result);
        level.getEntitiesOfClass(ItemEntity.class, new AABB(crop).inflate(3.0)).forEach(ItemEntity::discard);

        // Plantar un grano en tierra labrada
        level.setBlockAndUpdate(crop, Blocks.AIR.defaultBlockState());
        ItemStack beans1 = stack("coffee_beans");
        player.setItemInHand(InteractionHand.MAIN_HAND, beans1);
        beans1.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(farm).add(0, 0.5, 0), Direction.UP, farm, false)));
        check.accept("coffee beans plant a coffee crop", level.getBlockState(crop).is(block("coffee_crop")),
                level.getBlockState(crop).toString());
        level.setBlockAndUpdate(crop, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(farm, Blocks.AIR.defaultBlockState());
    }

    /** El fogon se prende, hierve la tetera y la tetera se levanta con lo que tiene. */
    private static void kettle(ServerLevel level, ServerPlayer player, Check check) {
        BlockPos hearth = new BlockPos(0, 101, -2);
        BlockPos pot = hearth.above();
        level.setBlockAndUpdate(hearth, block("tea_hearth").defaultBlockState());

        // La tetera con agua se apoya con un click sobre el fogon
        ItemStack water = stack("kettle_water");
        player.setItemInHand(InteractionHand.MAIN_HAND, water);
        water.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(hearth).add(0, 0.5, 0), Direction.UP, hearth, false)));
        BlockState placed = level.getBlockState(pot);
        check.accept("a kettle of water goes on the hearth", placed.is(block("kettle"))
                && placed.getValue(KettleBlock.CONTENTS) == KettleContents.WATER, placed.toString());

        boolean cold = !level.getBlockTicks().hasScheduledTick(pot, block("kettle"));
        use(level, player, hearth, new ItemStack(Items.FLINT_AND_STEEL));
        check.accept("flint and steel lights the hearth and starts the boil",
                level.getBlockState(hearth).getValue(TeaHearthBlock.LIT) && cold
                        && level.getBlockTicks().hasScheduledTick(pot, block("kettle")), "cold=" + cold);

        level.getBlockState(pot).tick(level, pot, level.getRandom());
        BlockState hot = level.getBlockState(pot);
        check.accept("the kettle boils on the lit hearth", hot.is(block("kettle"))
                && hot.getValue(KettleBlock.CONTENTS) == KettleContents.HOT, hot.toString());

        level.setBlockAndUpdate(pot, hot.setValue(KettleBlock.SERVINGS, 3));
        List<ItemStack> drops = level.getBlockState(pot).getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(pot))
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, ItemStack.EMPTY));
        check.accept("breaking a hot kettle keeps the water", drops.size() == 1 && drops.get(0).is(item("kettle_hot"))
                && drops.get(0).getDamageValue() == 2, drops.toString());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getInventory().clearContent();
        player.setShiftKeyDown(true);
        level.getBlockState(pot).useWithoutItem(level, player,
                new BlockHitResult(Vec3.atCenterOf(pot), Direction.UP, pot, false));
        player.setShiftKeyDown(false);
        boolean held = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            held |= s.is(item("kettle_hot")) && s.getDamageValue() == 2;
        }
        check.accept("sneaking with an empty hand picks the kettle up with its cups", held && level.getBlockState(pot).isAir(),
                player.getInventory().getItem(0).toString());

        level.setBlockAndUpdate(pot, block("kettle").defaultBlockState());
        use(level, player, pot, new ItemStack(Items.WATER_BUCKET));
        check.accept("a water bucket fills a placed kettle",
                level.getBlockState(pot).getValue(KettleBlock.CONTENTS) == KettleContents.WATER, "");
        use(level, player, hearth, new ItemStack(Items.IRON_SHOVEL));
        level.getBlockState(pot).tick(level, pot, level.getRandom());
        check.accept("a shovel puts the hearth out and the water stays cold",
                !level.getBlockState(hearth).getValue(TeaHearthBlock.LIT)
                        && level.getBlockState(pot).getValue(KettleBlock.CONTENTS) == KettleContents.WATER, "");
        level.setBlockAndUpdate(pot, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(hearth, Blocks.AIR.defaultBlockState());
        player.getInventory().clearContent();
    }

    /** La mesa de infusion: agua, saquito, los tres puntos y servir. */
    private static void infusion(ServerLevel level, ServerPlayer player, Check check) {
        BlockPos at = new BlockPos(0, 101, -4);
        Block table = block("infusion_table");
        java.util.function.Supplier<BlockState> now = () -> level.getBlockState(at);
        java.util.function.Function<ItemStack, Integer> length = stack -> durationOf(stack);
        List<String> unknown = new ArrayList<>();
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            boolean fits = !Brewing.needsMilk(drink) && !Brewing.isCold(drink);
            if (fits != InfusionTableBlock.TEAS.contains(drink.id())) {
                unknown.add(drink.id());
            }
        }
        check.accept("the infusion table takes every hot drink without milk", unknown.isEmpty(), unknown.toString());

        level.setBlockAndUpdate(at, table.defaultBlockState());
        use(level, player, at, stack("bag_green_tea"));
        boolean dry = now.get().getValue(InfusionTableBlock.TEA) == 0;
        for (int i = 0; i < 4; i++) {
            use(level, player, at, stack("kettle_hot"));
        }
        check.accept("water first, three cups at most", dry && now.get().getValue(InfusionTableBlock.CUPS) == 3,
                now.get().toString());

        use(level, player, at, stack("bag_green_tea"));
        check.accept("the tea bag starts the infusion", now.get().getValue(InfusionTableBlock.TEA) == 2
                && level.getBlockTicks().hasScheduledTick(at, table), now.get().toString());

        int base = length.apply(stack("green_tea"));
        List<Integer> served = new ArrayList<>();
        List<Integer> signals = new ArrayList<>();
        ItemStack last = ItemStack.EMPTY;
        for (Steep steep : Steep.values()) {
            signals.add(now.get().getAnalogOutputSignal(level, at, Direction.NORTH));
            player.getInventory().clearContent();
            use(level, player, at, stack("mug"));
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack found = player.getInventory().getItem(i);
                if (found.is(item("green_tea")) && found.get(ModComponents.steep) == steep) {
                    served.add(length.apply(found));
                    last = found.copy();
                }
            }
            now.get().tick(level, at, level.getRandom());
        }
        check.accept("weak, perfect and over-steeped tea last 50%, 150% and 75%",
                base > 0 && served.equals(List.of(base / 2, base * 3 / 2, base * 3 / 4)), base + " -> " + served);
        check.accept("a comparator reads the infusion", signals.equals(List.of(5, 10, 15)), signals.toString());
        check.accept("the last cup empties the teapot", now.get() == table.defaultBlockState(), now.get().toString());

        // Agachado, una taza infusionada no se apoya
        player.setItemInHand(InteractionHand.MAIN_HAND, last);
        player.setShiftKeyDown(true);
        last.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(at.below()).add(3, 0.5, 0), Direction.UP, at.below().east(3), false)));
        check.accept("a steeped cup is not lost by setting it down", !last.isEmpty() && level.getBlockState(at.east(3)).isAir(),
                level.getBlockState(at.east(3)).toString());

        level.setBlockAndUpdate(at, table.defaultBlockState().setValue(InfusionTableBlock.CUPS, 2));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        now.get().useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        player.setShiftKeyDown(false);
        check.accept("sneaking with an empty hand empties the teapot",
                now.get().getValue(InfusionTableBlock.CUPS) == 0, now.get().toString());
        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
        player.getInventory().clearContent();
    }

    /** Cuanto dura el primer efecto de esta bebida. */
    private static int durationOf(ItemStack drink) {
        var effects = com.elthisboy.brewingteatales.content.Meals.effectsOf(drink);
        return effects.isEmpty() ? 0 : effects.get(0).getDuration();
    }

    /** Un solo te alcanza para el logro de la primera taza. */
    private static void advancement(ServerLevel level, ServerPlayer player, Check check) {
        var first = level.getServer().getAdvancements().get(BrewingTeaTales.id("first_tea"));
        player.getAdvancements().revoke(first, "requirement");
        player.getInventory().clearContent();
        player.getInventory().add(stack("green_tea"));
        player.inventoryMenu.broadcastChanges();
        check.accept("one tea is enough for the first cup advancement",
                player.getAdvancements().getOrStartProgress(first).isDone(), "not granted");
        player.getInventory().clearContent();
    }

    /** Lo que suelta cada cosa segun su estado: es donde fallan las tablas de botin mal escritas. */
    private static void loot(ServerLevel level, Check check) {
        java.util.function.Function<BlockState, String> drops = state -> state.getDrops(
                new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, ItemStack.EMPTY))
                .stream().map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath()).distinct().sorted()
                .collect(java.util.stream.Collectors.joining(","));
        BlockState tea = block("tea_crop").defaultBlockState();
        BlockState latte = block("matcha_latte_block").defaultBlockState().setValue(DrinkCupBlock.CUP, Cup.CERAMIC);
        String young = drops.apply(tea.setValue(CropBlock.AGE, 2));
        String ripe = drops.apply(tea.setValue(CropBlock.AGE, 7));
        check.accept("tea plants give leaves only when ripe", young.equals("tea_seed") && ripe.contains("tea_leaves"),
                young + " / " + ripe);
        String served = drops.apply(latte.setValue(DrinkCupBlock.FILLED, true));
        String half = drops.apply(latte.setValue(DrinkCupBlock.FILLED, false));
        check.accept("a broken cup gives back only what it holds",
                served.equals("matcha_latte") && half.equals("matcha_powder,mug"), served + " / " + half);
    }

    /** Los cofres de las casas de aldea traen semillas de te. */
    private static void villageChest(ServerLevel level, Check check) {
        BlockPos at = new BlockPos(0, 101, -10);
        level.setBlockAndUpdate(at, Blocks.CHEST.defaultBlockState());
        boolean seeds = false;
        for (int i = 0; i < 60 && !seeds; i++) {
            level.getServer().getCommands().performPrefixedCommand(
                    level.getServer().createCommandSourceStack().withSuppressedOutput(),
                    "loot insert 0 101 -10 loot minecraft:chests/village/village_plains_house");
            if (level.getBlockEntity(at) instanceof net.minecraft.world.Container chest) {
                for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                    seeds |= chest.getItem(slot).is(item("tea_seed"));
                }
                chest.clearContent();
            }
        }
        check.accept("village house chests hold tea seeds", seeds, "none in 60 chests");
        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
    }

    /** Las tazas de porcelana se suman de a cuatro y salen todas. */
    private static void teacups(ServerLevel level, ServerPlayer player, Check check) {
        BlockPos floor = new BlockPos(0, 100, -6);
        BlockPos at = floor.above();
        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        ItemStack cups = new ItemStack(item("red_teacup"), 8);
        player.setItemInHand(InteractionHand.MAIN_HAND, cups);
        for (int i = 0; i < 4; i++) {
            BlockPos clicked = i == 0 ? floor : at;
            cups.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(clicked).add(0, 0.4, 0), Direction.UP, clicked, false)));
        }
        BlockState four = level.getBlockState(at);
        check.accept("four teacups share a block", four.is(block("red_teacup"))
                && four.getValue(TeacupBlock.CUPS) == 4, four.toString());
        int dropped = four.getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(at))
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, ItemStack.EMPTY))
                .stream().mapToInt(ItemStack::getCount).sum();
        check.accept("breaking them gives all four back", dropped == 4, String.valueOf(dropped));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true);
        four.useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        player.setShiftKeyDown(false);
        check.accept("sneaking picks teacups up one by one", level.getBlockState(at).is(block("red_teacup"))
                && level.getBlockState(at).getValue(TeacupBlock.CUPS) == 3, level.getBlockState(at).toString());
        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(floor, Blocks.AIR.defaultBlockState());
        player.getInventory().clearContent();
    }

    /** La bandeja: poner, sacar, levantarla llena, guardarla y volver a apoyarla. */
    private static void tray(ServerLevel level, ServerPlayer player, Check check) {
        BlockPos floor = new BlockPos(0, 100, -8);
        BlockPos at = floor.above();
        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(at, block("tea_tray").defaultBlockState());
        java.util.function.Supplier<List<String>> on = () -> {
            List<String> out = new ArrayList<>();
            if (level.getBlockEntity(at) instanceof TeaTrayBlockEntity tray) {
                for (int i = 0; i < TeaTrayBlockEntity.SLOTS; i++) {
                    out.add(BuiltInRegistries.ITEM.getKey(tray.get(i).getItem()).getPath());
                }
            }
            return out;
        };
        ItemStack steeped = Steep.PERFECT.applyTo(stack("green_tea"));
        use(level, player, at, steeped);
        use(level, player, at, new ItemStack(Items.DIRT));
        for (String path : List.of("scone", "blue_teacup", "mocha", "macaron")) {
            use(level, player, at, stack(path));
        }
        List<String> full = List.of("green_tea", "scone", "blue_teacup", "mocha");
        check.accept("the tray takes four cups or pastries and nothing else", on.get().equals(full), on.get().toString());

        List<ItemStack> drops = level.getBlockState(at).getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(at))
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, ItemStack.EMPTY)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY, level.getBlockEntity(at)));
        check.accept("a broken tray keeps what it carries", drops.size() == 1
                && drops.get(0).has(net.minecraft.core.component.DataComponents.CONTAINER), drops.toString());

        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true);
        level.getBlockState(at).useWithoutItem(level, player,
                new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        player.setShiftKeyDown(false);
        boolean gone = level.getBlockState(at).isAir();
        ItemStack held = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(item("tea_tray"))) {
                held = player.getInventory().getItem(i);
            }
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        held.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false)));
        boolean steep = level.getBlockEntity(at) instanceof TeaTrayBlockEntity tray
                && tray.get(0).get(ModComponents.steep) == Steep.PERFECT;
        check.accept("the tray is carried with everything on it", gone && steep && on.get().equals(full),
                "gone=" + gone + " steep=" + steep + " " + on.get());

        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.getBlockState(at).useWithoutItem(level, player,
                new BlockHitResult(Vec3.atCenterOf(at).add(0.2, 0, 0.2), Direction.UP, at, false));
        check.accept("an empty hand takes what it points at", player.getMainHandItem().is(item("mocha"))
                && on.get().get(3).equals("air"), player.getMainHandItem() + " " + on.get());
        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(floor, Blocks.AIR.defaultBlockState());
        player.getInventory().clearContent();
    }

    private static void pastries(ServerLevel level, ServerPlayer player, Check check) {
        List<String> bad = new ArrayList<>();
        for (FoodDef pastry : TeaCatalog.PASTRIES) {
            Item it = item(pastry.id());
            if (!it.components().has(net.minecraft.core.component.DataComponents.FOOD)) {
                bad.add(pastry.id());
            }
        }
        check.accept("every pastry is edible", bad.isEmpty(), bad.toString());
    }

    /** Escena para capturas: todas las bebidas apoyadas en fila y el cafeto en cada etapa. */
    public static void buildScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        int n = 0;
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            BlockPos at = new BlockPos(4 + n % 11, 101, 3 + 2 * (n / 11));
            n++;
            level.setBlockAndUpdate(at.below(), Blocks.SMOOTH_QUARTZ.defaultBlockState());
            level.setBlockAndUpdate(at, block(drink.blockId()).defaultBlockState()
                    .setValue(DrinkCupBlock.CUP, drink.cup())
                    .setValue(DrinkCupBlock.FILLED, true)
                    .setValue(DrinkCupBlock.MILK, Brewing.needsMilk(drink) || drink.cup() == Cup.TALL_GLASS)
                    .setValue(CupBlock.FACING, Direction.SOUTH));
        }
        for (int i = 0; i < 4; i++) {
            BlockPos at = new BlockPos(22 + 2 * i, 101, 1);
            level.setBlockAndUpdate(at, block("tea_hearth").defaultBlockState()
                    .setValue(TeaHearthBlock.FACING, i == 3 ? Direction.SOUTH : Direction.NORTH)
                    .setValue(TeaHearthBlock.LIT, i > 0));
            level.setBlockAndUpdate(at.above(), block("kettle").defaultBlockState()
                    .setValue(KettleBlock.CONTENTS, KettleContents.values()[Math.min(i, 2)]));
        }
        for (BlockPos floor : BlockPos.betweenClosed(20, 100, -5, 62, 100, 5)) {
            level.setBlockAndUpdate(floor, Blocks.SMOOTH_QUARTZ.defaultBlockState());
        }
        // Mesas de infusion: vacia, floja, en su punto y pasada
        for (int i = 0; i < 4; i++) {
            level.setBlockAndUpdate(new BlockPos(34 + 2 * i, 101, 1), block("infusion_table").defaultBlockState()
                    .setValue(InfusionTableBlock.CUPS, i == 0 ? 0 : 4 - i)
                    .setValue(InfusionTableBlock.TEA, new int[]{0, 2, 14, 16}[i])
                    .setValue(InfusionTableBlock.STEEP, Steep.values()[Math.max(0, i - 1)]));
        }
        // Las dieciseis tazas, de a una a cuatro, y tres bandejas servidas
        for (int i = 0; i < TeacupBlock.COLORS.size(); i++) {
            level.setBlockAndUpdate(new BlockPos(48 + i % 8, 101, i < 8 ? 3 : 2),
                    block(TeacupBlock.id(TeacupBlock.COLORS.get(i))).defaultBlockState()
                            .setValue(TeacupBlock.CUPS, 1 + i % 4));
        }
        List<List<ItemStack>> served = List.of(
                List.of(stack("green_tea"), stack("scone"), stack("blue_teacup"), stack("matcha_latte")),
                List.of(stack("mug"), stack("iced_coffee"), stack("macaron"), stack("croissant")),
                List.of(Drinking.serve(TeaCatalog.DRINKS.get(9), Cup.CERAMIC), stack("glass_mug"),
                        new ItemStack(Items.COOKIE), stack("red_teacup")));
        for (int i = 0; i < 3; i++) {
            BlockPos at = new BlockPos(50 + 2 * i, 101, 0);
            level.setBlockAndUpdate(at, block("tea_tray").defaultBlockState()
                    .setValue(CupBlock.FACING, i == 1 ? Direction.EAST : Direction.NORTH));
            if (level.getBlockEntity(at) instanceof TeaTrayBlockEntity tray) {
                for (int slot = 0; slot < 4; slot++) {
                    tray.set(slot, served.get(i).get(slot).copy());
                }
            }
        }
        for (int age = 0; age <= 7; age++) {
            BlockPos at = new BlockPos(4 + age, 101, 8);
            level.setBlockAndUpdate(at.below(), Blocks.FARMLAND.defaultBlockState());
            level.setBlockAndUpdate(at, block("coffee_crop").defaultBlockState().setValue(CropBlock.AGE, age));
            BlockPos tea = new BlockPos(4 + age, 101, 10);
            level.setBlockAndUpdate(tea.below(), Blocks.FARMLAND.defaultBlockState());
            level.setBlockAndUpdate(tea, block("tea_crop").defaultBlockState().setValue(CropBlock.AGE, age));
        }
    }
}
