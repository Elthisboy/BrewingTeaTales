package com.elthisboy.brewingteatales.blocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.items.ModItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
            id -> new TeaCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT).setId(blockKey(id)),
                    () -> ModItems.TEA_SEED.get(), () -> ModItems.TEA_LEAVES.get()));

    /** El cafeto: sus granos son la semilla y la cosecha a la vez. */
    public static final DeferredBlock<Block> COFFEE_CROP = BLOCKS.register("coffee_crop",
            id -> new TeaCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT).setId(blockKey(id)),
                    () -> ModItems.COFFEE_BEANS.get(), () -> ModItems.COFFEE_BEANS.get()));

    public static final DeferredBlock<Block> MUG_BLOCK = BLOCKS.register("mug_block",
            id -> new CupBlock(cupProperties(id), Cup.CERAMIC));

    public static final DeferredBlock<Block> GLASS_MUG_BLOCK = BLOCKS.register("glass_mug_block",
            id -> new CupBlock(cupProperties(id), Cup.GLASS));

    /** El vaso alto: donde empieza y termina el cafe helado. */
    public static final DeferredBlock<Block> TALL_GLASS_BLOCK = BLOCKS.register("tall_glass_block",
            id -> new CupBlock(cupProperties(id), Cup.TALL_GLASS));

    /** El camino tematico para preparar te: varias tazas de una sola infusion. */
    public static final DeferredBlock<Block> KETTLE = BLOCKS.register("kettle",
            id -> new KettleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).setId(blockKey(id)).noOcclusion()));

    /** El lugar de trabajo del aldeano tea master. */
    public static final DeferredBlock<Block> TEA_STAND = BLOCKS.register("tea_stand",
            id -> new TeaStandBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).setId(blockKey(id)).noOcclusion()));

    /** Lleva tazas y facturas: ver TeaTrayBlock. */
    public static final DeferredBlock<Block> TEA_TRAY = BLOCKS.register("tea_tray",
            id -> new com.elthisboy.brewingteatales.blocks.TeaTrayBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).setId(blockKey(id)).noOcclusion()));

    /** Donde el te reposa: ver InfusionTableBlock. */
    public static final DeferredBlock<Block> INFUSION_TABLE = BLOCKS.register("infusion_table",
            id -> new com.elthisboy.brewingteatales.blocks.InfusionTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).setId(blockKey(id)).noOcclusion()));

    /** El fogon: hierve la tetera que tenga encima. */
    public static final DeferredBlock<Block> TEA_HEARTH = BLOCKS.register("tea_hearth",
            id -> new com.elthisboy.brewingteatales.blocks.TeaHearthBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).setId(blockKey(id)).noOcclusion().lightLevel(com.elthisboy.brewingteatales.blocks.TeaHearthBlock::light)));

    /** Las tazas de porcelana, por color. */
    public static final Map<String, DeferredBlock<Block>> TEACUPS = new LinkedHashMap<>();

    static {
        for (String color : com.elthisboy.brewingteatales.blocks.TeacupBlock.COLORS) {
            TEACUPS.put(color, BLOCKS.register(com.elthisboy.brewingteatales.blocks.TeacupBlock.id(color),
                    id -> new com.elthisboy.brewingteatales.blocks.TeacupBlock(cupProperties(id))));
        }
    }

    /** Un bloque decorativo por cada bebida que se pueda apoyar. */
    private static final Map<String, DeferredBlock<Block>> DRINK_BLOCKS = new LinkedHashMap<>();

    static {
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (drink.placeable()) {
                DRINK_BLOCKS.put(drink.id(), BLOCKS.register(drink.blockId(),
                        id -> new DrinkCupBlock(cupProperties(id), drink)));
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

    private static ResourceKey<Block> blockKey(Identifier id) {
        return ResourceKey.create(Registries.BLOCK, id);
    }

    private static BlockBehaviour.Properties cupProperties(Identifier id) {
        return BlockBehaviour.Properties.of().setId(blockKey(id))
                .strength(0.35F)
                .noOcclusion()
                .sound(com.elthisboy.brewingteatales.compat.Mc.GLASS_SOUND)
                .pushReaction(com.elthisboy.brewingteatales.compat.Mc.PUSH_BREAKS);
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
