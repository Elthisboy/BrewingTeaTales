package com.elthisboy.init;

import com.elthisboy.BrewingTeaTales;
import com.elthisboy.blocks.*;
import com.elthisboy.blocks.TeaCropBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public class BlockInit {
    //public static final Block TEST1 = registerWithItem("test1", new Block(AbstractBlock.Settings.create()
    //.strength(1.5F,6.0F)
    //.requiresTool()
    //.luminance((state) -> 5)
    //));

    //
    public static final Block TEA_CROP = register("tea_crop",
            new TeaCropBlock(AbstractBlock.Settings.create()
                    .nonOpaque()
                    .noCollision()
                    .ticksRandomly()
                    .breakInstantly()
                    .sounds(BlockSoundGroup.CROP)
                    .pistonBehavior(PistonBehavior.DESTROY)
            ));

    public static final Block MUG_BLOCK = register("mug_block",
            new CupModel(AbstractBlock.Settings.create().strength(0.35F, 0.35F).nonOpaque()));

    public static final Block GREEN_TEA_BLOCK = register("green_tea_block",
            new CupModel(AbstractBlock.Settings.create().strength(0.35F, 0.35F).nonOpaque()));

    public static <T extends Block> T register(String name, T block){
        return Registry.register(Registries.BLOCK, BrewingTeaTales.id(name), block);
    }
    public static <T extends Block> T registerWithItem(String name, T block, Item.Settings settings){
        T registered = register(name, block);
        ItemInit.register(name, new BlockItem(registered, settings));
        return registered;
    }

    public static <T extends Block> T registerWithItem(String name, T block){
        return registerWithItem(name, block, new Item.Settings());
    }

    public static void load() {}
}
