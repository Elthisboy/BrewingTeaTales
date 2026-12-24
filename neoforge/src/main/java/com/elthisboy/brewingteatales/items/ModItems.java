package com.elthisboy.brewingteatales.items;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import com.elthisboy.brewingteatales.content.Meals;
import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.blocks.ModBlocks;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.FoodDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ModItems {

    private ModItems() {
    }

    /** Las bebidas se toman de a una tanda chica, no de a stack completo. */
    private static final int DRINK_STACK = 16;

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BrewingTeaTales.MOD_ID);

    private static final Map<String, DeferredItem<Item>> DRINKS = new LinkedHashMap<>();
    private static final Map<String, DeferredItem<Item>> BAGS = new LinkedHashMap<>();
    private static final Map<String, DeferredItem<Item>> PASTRIES = new LinkedHashMap<>();

    // -------------------------------------------------------------------------
    // Recipientes
    // -------------------------------------------------------------------------

    public static final DeferredItem<Item> GLASS_MUG = ITEMS.register("glass_mug",
            id -> new GlassMugItem(ModBlocks.GLASS_MUG_BLOCK.get(), props(id).stacksTo(DRINK_STACK),
                    ModItems.WATER_GLASS_MUG));

    public static final DeferredItem<Item> MUG = ITEMS.register("mug",
            id -> new CupBlockItem(ModBlocks.MUG_BLOCK.get(), props(id).stacksTo(DRINK_STACK)));

    /**
     * El vaso alto. Es un {@link CupBlockItem} pelado y no un {@code GlassMugItem}:
     * no se llena en el agua, porque la unica bebida que va ahi es fria.
     */
    public static final DeferredItem<Item> TALL_GLASS = ITEMS.register("tall_glass",
            id -> new CupBlockItem(ModBlocks.TALL_GLASS_BLOCK.get(), props(id).stacksTo(DRINK_STACK)));

    public static final DeferredItem<Item> WATER_GLASS_MUG = ITEMS.register("water_glass_mug",
            id -> new WaterCupItem(ModBlocks.GLASS_MUG_BLOCK.get(),
                    Meals.drink(props(id).stacksTo(DRINK_STACK), TeaCatalog.WATER), Cup.GLASS));

    public static final DeferredItem<Item> WATER_MUG = ITEMS.register("water_mug",
            id -> new WaterCupItem(ModBlocks.MUG_BLOCK.get(),
                    Meals.drink(props(id).stacksTo(DRINK_STACK), TeaCatalog.WATER), Cup.CERAMIC));

    // -------------------------------------------------------------------------
    // Cultivo e ingredientes
    // -------------------------------------------------------------------------

    public static final DeferredItem<Item> TEA_SEED = ITEMS.register("tea_seed",
            id -> new BlockItem(ModBlocks.TEA_CROP.get(), props(id).useItemDescriptionPrefix()));
    public static final DeferredItem<Item> TEA_LEAVES = ITEMS.registerSimpleItem("tea_leaves");
    public static final DeferredItem<Item> MATCHA_POWDER = ITEMS.registerSimpleItem("matcha_powder");
    public static final DeferredItem<Item> TAPIOCA_PEARL = ITEMS.registerSimpleItem("tapioca_pearl");

    /** Los granos son tambien la semilla del cafeto. */
    public static final DeferredItem<Item> COFFEE_BEANS = ITEMS.register("coffee_beans",
            id -> new BlockItem(ModBlocks.COFFEE_CROP.get(), props(id).useItemDescriptionPrefix()));
    public static final DeferredItem<Item> GROUND_COFFEE = ITEMS.registerSimpleItem("ground_coffee");

    // -------------------------------------------------------------------------
    // Bolsitas base
    // -------------------------------------------------------------------------

    public static final DeferredItem<Item> BAG_EMPTY = ITEMS.registerSimpleItem("bag_empty");

    // -------------------------------------------------------------------------
    // Mobiliario
    // -------------------------------------------------------------------------

    /** Cuantas tazas salen de una tetera hervida. */
    public static final int KETTLE_SERVINGS = 5;

    public static final DeferredItem<Item> KETTLE = ITEMS.register("kettle",
            id -> new KettleItem(ModBlocks.KETTLE.get(), props(id).stacksTo(1).useBlockDescriptionPrefix(), ModItems.KETTLE_WATER));

    public static final DeferredItem<Item> KETTLE_WATER = ITEMS.register("kettle_water",
            id -> new KettleFilledItem(props(id).stacksTo(1), "kettle_water", false));

    /** La barra de durabilidad es cuanta agua le queda. */
    public static final DeferredItem<Item> KETTLE_HOT = ITEMS.register("kettle_hot",
            id -> new KettleFilledItem(props(id).stacksTo(1).durability(KETTLE_SERVINGS), "kettle_hot", true));

    public static final DeferredItem<Item> TEA_STAND = ITEMS.register("tea_stand",
            id -> new BlockItem(ModBlocks.TEA_STAND.get(), props(id).useBlockDescriptionPrefix()));
    public static final DeferredItem<Item> TEA_TRAY = ITEMS.register("tea_tray",
            id -> new BlockItem(ModBlocks.TEA_TRAY.get(), props(id).stacksTo(1).useBlockDescriptionPrefix()));

    /** Las tazas de porcelana, por color. */
    public static final java.util.Map<String, DeferredItem<Item>> TEACUPS = new java.util.LinkedHashMap<>();

    static {
        for (String color : com.elthisboy.brewingteatales.blocks.TeacupBlock.COLORS) {
            TEACUPS.put(color, ITEMS.register(com.elthisboy.brewingteatales.blocks.TeacupBlock.id(color),
            id -> new BlockItem(ModBlocks.TEACUPS.get(color).get(), props(id).useBlockDescriptionPrefix())));
        }
    }
    public static final DeferredItem<Item> INFUSION_TABLE = ITEMS.register("infusion_table",
            id -> new BlockItem(ModBlocks.INFUSION_TABLE.get(), props(id).useBlockDescriptionPrefix()));
    public static final DeferredItem<Item> TEA_HEARTH = ITEMS.register("tea_hearth",
            id -> new BlockItem(ModBlocks.TEA_HEARTH.get(), props(id).useBlockDescriptionPrefix()));

    // -------------------------------------------------------------------------
    // Bebidas y facturas, generadas desde el catalogo
    // -------------------------------------------------------------------------

    static {
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (drink.hasBag()) {
                BAGS.put(drink.id(), ITEMS.registerSimpleItem(drink.bagId()));
            }
            DRINKS.put(drink.id(), ITEMS.register(drink.id(), id -> drinkItem(drink, id)));
        }
        for (FoodDef pastry : TeaCatalog.PASTRIES) {
            PASTRIES.put(pastry.id(), ITEMS.register(pastry.id(),
                    id -> new com.elthisboy.brewingteatales.items.PastryItem(props(id).stacksTo(DRINK_STACK).food(pastry.food()))));
        }
    }

    private static Item drinkItem(DrinkDef drink, Identifier id) {
        Item.Properties properties = Meals.drink(props(id).stacksTo(DRINK_STACK), drink.food());

        return drink.placeable()
                ? new DrinkableBlockItem(drink, ModBlocks.drinkBlock(drink).get(), properties)
                : new DrinkableItem(drink, properties);
    }

    // -------------------------------------------------------------------------
    // Consultas
    // -------------------------------------------------------------------------

    public static DeferredItem<Item> drink(DrinkDef drink) {
        return DRINKS.get(drink.id());
    }

    /** La bolsita comun. La registra el catalogo, como la de cualquier otro te. */
    public static DeferredItem<Item> bagTea() {
        return bag(TeaCatalog.TEA);
    }

    public static DeferredItem<Item> bag(DrinkDef drink) {
        return BAGS.get(drink.id());
    }

    public static DeferredItem<Item> pastry(FoodDef pastry) {
        return PASTRIES.get(pastry.id());
    }

    /** El orden en que se ven los items en el menu creativo. */
    public static List<Supplier<Item>> creativeOrder() {
        List<Supplier<Item>> order = new ArrayList<>();
        order.add(GLASS_MUG);
        order.add(WATER_GLASS_MUG);
        order.add(WATER_MUG);
        order.add(MUG);
        order.add(TALL_GLASS);
        TeaCatalog.DRINKS.forEach(drink -> order.add(drink(drink)));
        order.add(BAG_EMPTY);
        TeaCatalog.DRINKS.stream().filter(DrinkDef::hasBag).forEach(drink -> order.add(bag(drink)));
        order.add(TEA_SEED);
        order.add(TEA_LEAVES);
        order.add(MATCHA_POWDER);
        order.add(TAPIOCA_PEARL);
        order.add(COFFEE_BEANS);
        order.add(GROUND_COFFEE);
        TeaCatalog.PASTRIES.forEach(pastry -> order.add(pastry(pastry)));
        order.add(KETTLE);
        order.add(KETTLE_WATER);
        order.add(KETTLE_HOT);
        order.add(TEA_STAND);
        order.add(TEA_HEARTH);
        order.add(INFUSION_TABLE);
        order.add(TEA_TRAY);
        order.addAll(TEACUPS.values());
        return order;
    }

    private static Item.Properties props(Identifier id) {
        return com.elthisboy.brewingteatales.compat.Mc.compostable(
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)),
                com.elthisboy.brewingteatales.content.ModCompostables.chanceOf(id.getPath()));
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
