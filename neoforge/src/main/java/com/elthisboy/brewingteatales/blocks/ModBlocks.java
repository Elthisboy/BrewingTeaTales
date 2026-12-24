package com.elthisboy.brewingteatales.blocks;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.items.ModItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModBlocks {

    private ModBlocks() {
    }

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(BrewingTeaTales.MOD_ID);

    public static final DeferredBlock<Block> TEA_CROP = BLOCKS.register("tea_crop",
            () -> new TeaCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT),
                    () -> ModItems.TEA_SEED.get(), () -> ModItems.TEA_LEAVES.get()));

    /** El cafeto: sus granos son la semilla y la cosecha a la vez. */
    public static final DeferredBlock<Block> COFFEE_CROP = BLOCKS.register("coffee_crop",
            () -> new TeaCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT),
                    () -> ModItems.COFFEE_BEANS.get(), () -> ModItems.COFFEE_BEANS.get()));

    public static final DeferredBlock<Block> MUG_BLOCK = BLOCKS.register("mug_block",
            () -> new CupBlock(cupProperties(), Cup.CERAMIC));

    public static final DeferredBlock<Block> GLASS_MUG_BLOCK = BLOCKS.register("glass_mug_block",
            () -> new CupBlock(cupProperties(), Cup.GLASS));

    /** El vaso alto: donde empieza y termina el cafe helado. */
    public static final DeferredBlock<Block> TALL_GLASS_BLOCK = BLOCKS.register("tall_glass_block",
            () -> new CupBlock(cupProperties(), Cup.TALL_GLASS));

    /** El camino tematico para preparar te: varias tazas de una sola infusion. */
    public static final DeferredBlock<Block> KETTLE = BLOCKS.register("kettle",
            () -> new KettleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noOcclusion()));

    /** El lugar de trabajo del aldeano tea master. */
    public static final DeferredBlock<Block> TEA_STAND = BLOCKS.register("tea_stand",
            () -> new TeaStandBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));

    /** Lleva tazas y facturas: ver TeaTrayBlock. */
    public static final DeferredBlock<Block> TEA_TRAY = BLOCKS.register("tea_tray",
            () -> new com.elthisboy.brewingteatales.blocks.TeaTrayBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));

    /** Donde el te reposa: ver InfusionTableBlock. */
    public static final DeferredBlock<Block> INFUSION_TABLE = BLOCKS.register("infusion_table",
            () -> new com.elthisboy.brewingteatales.blocks.InfusionTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));

    /** El fogon: hierve la tetera que tenga encima. */
    public static final DeferredBlock<Block> TEA_HEARTH = BLOCKS.register("tea_hearth",
            () -> new com.elthisboy.brewingteatales.blocks.TeaHearthBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).noOcclusion().lightLevel(com.elthisboy.brewingteatales.blocks.TeaHearthBlock::light)));

    /** Las tazas de porcelana, por color. */
    public static final Map<String, DeferredBlock<Block>> TEACUPS = new LinkedHashMap<>();

    static {
        for (String color : com.elthisboy.brewingteatales.blocks.TeacupBlock.COLORS) {
            TEACUPS.put(color, BLOCKS.register(com.elthisboy.brewingteatales.blocks.TeacupBlock.id(color),
                    () -> new com.elthisboy.brewingteatales.blocks.TeacupBlock(cupProperties())));
        }
    }

    /** Un bloque decorativo por cada bebida que se pueda apoyar. */
    private static final Map<String, DeferredBlock<Block>> DRINK_BLOCKS = new LinkedHashMap<>();

    static {
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (drink.placeable()) {
                DRINK_BLOCKS.put(drink.id(), BLOCKS.register(drink.blockId(),
                        () -> new DrinkCupBlock(cupProperties(), drink)));
            }
        }
    }

    public static DeferredBlock<Block> drinkBlock(DrinkDef drink) {
        DeferredBlock<Block> block = DRINK_BLOCKS.get(drink.id());
        if (block == null) {
            throw new IllegalArgumentException(drink.id() + " no tiene bloque decorativo");
        }
        return block;
    }

    private static BlockBehaviour.Properties cupProperties() {
        return BlockBehaviour.Properties.of()
                .strength(0.35F)
                .noOcclusion()
                .sound(SoundType.GLASS)
                .pushReaction(PushReaction.DESTROY);
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
