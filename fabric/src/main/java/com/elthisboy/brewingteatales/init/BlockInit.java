package com.elthisboy.brewingteatales.init;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.blocks.CupBlock;
import com.elthisboy.brewingteatales.blocks.DrinkCupBlock;
import com.elthisboy.brewingteatales.blocks.KettleBlock;
import com.elthisboy.brewingteatales.blocks.TeaCropBlock;
import com.elthisboy.brewingteatales.blocks.TeaStandBlock;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BlockInit {

    private BlockInit() {
    }

    private static final List<Block> ALL = new ArrayList<>();

    /** Un bloque decorativo por cada bebida que se pueda apoyar. */
    private static final Map<String, Block> DRINK_BLOCKS = new LinkedHashMap<>();

    public static final Block TEA_CROP = register("tea_crop",
            new TeaCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT),
                    () -> ItemInit.TEA_SEED, () -> ItemInit.TEA_LEAVES));

    /** El cafeto: sus granos son la semilla y la cosecha a la vez. */
    public static final Block COFFEE_CROP = register("coffee_crop",
            new TeaCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT),
                    () -> ItemInit.COFFEE_BEANS, () -> ItemInit.COFFEE_BEANS));

    public static final Block MUG_BLOCK = register("mug_block", new CupBlock(cupProperties(), Cup.CERAMIC));

    public static final Block GLASS_MUG_BLOCK = register("glass_mug_block", new CupBlock(cupProperties(), Cup.GLASS));

    /** El vaso alto: donde empieza y termina el cafe helado. */
    public static final Block TALL_GLASS_BLOCK = register("tall_glass_block", new CupBlock(cupProperties(), Cup.TALL_GLASS));

    /** El camino tematico para preparar te: varias tazas de una sola infusion. */
    public static final Block KETTLE = register("kettle",
            new KettleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noOcclusion()));

    /** El lugar de trabajo del aldeano tea master. */
    public static final Block TEA_STAND = register("tea_stand",
            new TeaStandBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));

    /** Lleva tazas y facturas: ver TeaTrayBlock. */
    public static final Block TEA_TRAY = register("tea_tray",
            new com.elthisboy.brewingteatales.blocks.TeaTrayBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));

    /** Donde el te reposa: ver InfusionTableBlock. */
    public static final Block INFUSION_TABLE = register("infusion_table",
            new com.elthisboy.brewingteatales.blocks.InfusionTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));

    /** El fogon: hierve la tetera que tenga encima. */
    public static final Block TEA_HEARTH = register("tea_hearth",
            new com.elthisboy.brewingteatales.blocks.TeaHearthBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).noOcclusion().lightLevel(com.elthisboy.brewingteatales.blocks.TeaHearthBlock::light)));

    /** Las tazas de porcelana, por color. */
    private static final Map<String, Block> TEACUPS = new LinkedHashMap<>();

    static {
        for (String color : com.elthisboy.brewingteatales.blocks.TeacupBlock.COLORS) {
            TEACUPS.put(color, register(com.elthisboy.brewingteatales.blocks.TeacupBlock.id(color), new com.elthisboy.brewingteatales.blocks.TeacupBlock(cupProperties())));
        }
    }

    public static Block teacup(String color) {
        return TEACUPS.get(color);
    }

    public static List<Block> teacups() {
        return List.copyOf(TEACUPS.values());
    }

    static {
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (drink.placeable()) {
                DRINK_BLOCKS.put(drink.id(), register(drink.blockId(), new DrinkCupBlock(cupProperties(), drink)));
            }
        }
    }

    /** El bloque decorativo de una bebida. Solo si {@code drink.placeable()}. */
    public static Block drinkBlock(DrinkDef drink) {
        Block block = DRINK_BLOCKS.get(drink.id());
        if (block == null) {
            throw new IllegalArgumentException(drink.id() + " no tiene bloque decorativo");
        }
        return block;
    }

    /** Las tazas apoyadas. Se dibujan y se rompen todas igual. */
    public static List<Block> cups() {
        List<Block> cups = new ArrayList<>(DRINK_BLOCKS.values());
        cups.add(MUG_BLOCK);
        cups.add(GLASS_MUG_BLOCK);
        cups.add(TALL_GLASS_BLOCK);
        return cups;
    }

    /** Todos los bloques del mod, en orden de registro. */
    public static List<Block> all() {
        return List.copyOf(ALL);
    }

    private static BlockBehaviour.Properties cupProperties() {
        return BlockBehaviour.Properties.of()
                .strength(0.35F)
                .noOcclusion()
                .sound(SoundType.GLASS)
                .pushReaction(PushReaction.DESTROY);
    }

    private static <T extends Block> T register(String name, T block) {
        T registered = Registry.register(BuiltInRegistries.BLOCK, BrewingTeaTales.id(name), block);
        ALL.add(registered);
        return registered;
    }

    /** Fuerza la carga de la clase, y con ella el registro. */
    public static void load() {
    }
}
