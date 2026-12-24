package com.elthisboy.brewingteatales.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import com.elthisboy.brewingteatales.content.Meals;
import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.FoodDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.items.CupBlockItem;
import com.elthisboy.brewingteatales.items.DrinkableBlockItem;
import com.elthisboy.brewingteatales.items.DrinkableItem;
import com.elthisboy.brewingteatales.items.GlassMugItem;
import com.elthisboy.brewingteatales.items.WaterCupItem;
import com.elthisboy.brewingteatales.items.KettleFilledItem;
import com.elthisboy.brewingteatales.items.KettleItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ItemInit {

    private ItemInit() {
    }

    /** Las bebidas se toman de a una tanda chica, no de a stack completo. */
    private static final int DRINK_STACK = 16;

    private static final List<Item> ALL = new ArrayList<>();
    private static final Map<String, Item> DRINKS = new LinkedHashMap<>();
    private static final Map<String, Item> BAGS = new LinkedHashMap<>();
    private static final Map<String, Item> PASTRIES = new LinkedHashMap<>();

    // -------------------------------------------------------------------------
    // Recipientes
    // -------------------------------------------------------------------------

    public static final Item GLASS_MUG = register("glass_mug",
            id -> new GlassMugItem(BlockInit.GLASS_MUG_BLOCK, props(id).stacksTo(DRINK_STACK),
                    () -> ItemInit.WATER_GLASS_MUG));

    public static final Item MUG = register("mug",
            id -> new CupBlockItem(BlockInit.MUG_BLOCK, props(id).stacksTo(DRINK_STACK)));

    /**
     * El vaso alto. Es un {@link CupBlockItem} pelado y no un {@code GlassMugItem}:
     * no se llena en el agua, porque la unica bebida que va ahi es fria.
     */
    public static final Item TALL_GLASS = register("tall_glass",
            id -> new CupBlockItem(BlockInit.TALL_GLASS_BLOCK, props(id).stacksTo(DRINK_STACK)));

    public static final Item WATER_GLASS_MUG = register("water_glass_mug",
            id -> new WaterCupItem(BlockInit.GLASS_MUG_BLOCK, Meals.drink(props(id).stacksTo(DRINK_STACK), TeaCatalog.WATER),
                    Cup.GLASS));

    public static final Item WATER_MUG = register("water_mug",
            id -> new WaterCupItem(BlockInit.MUG_BLOCK, Meals.drink(props(id).stacksTo(DRINK_STACK), TeaCatalog.WATER),
                    Cup.CERAMIC));

    // -------------------------------------------------------------------------
    // Cultivo e ingredientes
    // -------------------------------------------------------------------------

    public static final Item TEA_SEED = register("tea_seed", id -> new BlockItem(BlockInit.TEA_CROP, props(id).useItemDescriptionPrefix()));
    public static final Item TEA_LEAVES = register("tea_leaves", id -> new Item(props(id)));
    public static final Item MATCHA_POWDER = register("matcha_powder", id -> new Item(props(id)));
    public static final Item TAPIOCA_PEARL = register("tapioca_pearl", id -> new Item(props(id)));

    /** Los granos son tambien la semilla del cafeto. */
    public static final Item COFFEE_BEANS = register("coffee_beans", id -> new BlockItem(BlockInit.COFFEE_CROP, props(id).useItemDescriptionPrefix()));
    public static final Item GROUND_COFFEE = register("ground_coffee", id -> new Item(props(id)));

    // -------------------------------------------------------------------------
    // Bolsitas base
    // -------------------------------------------------------------------------

    public static final Item BAG_EMPTY = register("bag_empty", id -> new Item(props(id)));

    // -------------------------------------------------------------------------
    // Mobiliario
    // -------------------------------------------------------------------------

    /** Cuantas tazas salen de una tetera hervida. */
    public static final int KETTLE_SERVINGS = 5;

    public static final Item KETTLE = register("kettle",
            id -> new KettleItem(BlockInit.KETTLE, props(id).stacksTo(1).useBlockDescriptionPrefix(), () -> ItemInit.KETTLE_WATER));

    public static final Item KETTLE_WATER = register("kettle_water",
            id -> new KettleFilledItem(props(id).stacksTo(1), "kettle_water", false));

    /** La barra de durabilidad es cuanta agua le queda. */
    public static final Item KETTLE_HOT = register("kettle_hot",
            id -> new KettleFilledItem(props(id).stacksTo(1).durability(KETTLE_SERVINGS), "kettle_hot", true));
    public static final Item TEA_STAND = register("tea_stand", id -> new BlockItem(BlockInit.TEA_STAND, props(id).useBlockDescriptionPrefix()));
    public static final Item TEA_TRAY = register("tea_tray", id -> new BlockItem(BlockInit.TEA_TRAY, props(id).stacksTo(1).useBlockDescriptionPrefix()));

    /** Las tazas de porcelana, por color. */
    private static final java.util.Map<String, Item> TEACUPS = new java.util.LinkedHashMap<>();

    static {
        for (String color : com.elthisboy.brewingteatales.blocks.TeacupBlock.COLORS) {
            TEACUPS.put(color, register(com.elthisboy.brewingteatales.blocks.TeacupBlock.id(color), id -> new BlockItem(BlockInit.teacup(color), props(id).useBlockDescriptionPrefix())));
        }
    }

    public static Item teacup(String color) {
        return TEACUPS.get(color);
    }

    public static List<Item> teacups() {
        return List.copyOf(TEACUPS.values());
    }
    public static final Item INFUSION_TABLE = register("infusion_table", id -> new BlockItem(BlockInit.INFUSION_TABLE, props(id).useBlockDescriptionPrefix()));
    public static final Item TEA_HEARTH = register("tea_hearth", id -> new BlockItem(BlockInit.TEA_HEARTH, props(id).useBlockDescriptionPrefix()));

    // -------------------------------------------------------------------------
    // Bebidas y facturas, generadas desde el catalogo
    // -------------------------------------------------------------------------

    static {
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (drink.hasBag()) {
                BAGS.put(drink.id(), register(drink.bagId(), id -> new Item(props(id))));
            }
            DRINKS.put(drink.id(), register(drink.id(), id -> drinkItem(drink, id)));
        }
        for (FoodDef pastry : TeaCatalog.PASTRIES) {
            PASTRIES.put(pastry.id(), register(pastry.id(), id -> new com.elthisboy.brewingteatales.items.PastryItem(props(id).stacksTo(DRINK_STACK).food(pastry.food()))));
        }
    }

    private static Item drinkItem(DrinkDef drink, Identifier id) {
        Item.Properties properties = Meals.drink(props(id).stacksTo(DRINK_STACK), drink.food());

        return drink.placeable()
                ? new DrinkableBlockItem(drink, BlockInit.drinkBlock(drink), properties)
                : new DrinkableItem(drink, properties);
    }


    // -------------------------------------------------------------------------
    // Consultas
    // -------------------------------------------------------------------------

    public static Item drink(DrinkDef drink) {
        return DRINKS.get(drink.id());
    }

    /** La bolsita comun. La registra el catalogo, como la de cualquier otro te. */
    public static Item bagTea() {
        return bag(TeaCatalog.TEA);
    }

    public static Item bag(DrinkDef drink) {
        return BAGS.get(drink.id());
    }

    public static Item pastry(FoodDef pastry) {
        return PASTRIES.get(pastry.id());
    }

    /**
     * El orden en que se ven los items en el menu creativo: primero lo que se
     * toma, despues las bolsitas, despues los ingredientes y las facturas.
     */
    public static List<Item> creativeOrder() {
        List<Item> order = new ArrayList<>();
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

    /** Todos los items del mod, en orden de registro. */
    public static List<Item> all() {
        return List.copyOf(ALL);
    }

    private static Item.Properties props(Identifier id) {
        return com.elthisboy.brewingteatales.compat.Mc.compostable(
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)),
                com.elthisboy.brewingteatales.content.ModCompostables.chanceOf(id.getPath()));
    }

    private static <T extends Item> T register(String name, java.util.function.Function<Identifier, T> factory) {
        Identifier id = BrewingTeaTales.id(name);
        T registered = Registry.register(BuiltInRegistries.ITEM, id, factory.apply(id));
        ALL.add(registered);
        return registered;
    }

    /** Fuerza la carga de la clase, y con ella el registro. */
    public static void load() {
    }
}
