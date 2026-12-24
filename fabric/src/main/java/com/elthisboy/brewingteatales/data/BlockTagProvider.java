package com.elthisboy.brewingteatales.data;

import com.elthisboy.brewingteatales.init.BlockInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

public class BlockTagProvider extends FabricTagProvider.BlockTagProvider {

    public BlockTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        FabricTagBuilder pickaxe = getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_PICKAXE);
        for (Block cup : BlockInit.cups()) {
            pickaxe.add(cup);
        }

        getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.TEA_STAND, BlockInit.INFUSION_TABLE, BlockInit.TEA_TRAY);
        for (Block cup : BlockInit.teacups()) {
            pickaxe.add(cup);
        }
        getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockInit.KETTLE, BlockInit.TEA_HEARTH);


        getOrCreateTagBuilder(BlockTags.MAINTAINS_FARMLAND).add(BlockInit.TEA_CROP);
        getOrCreateTagBuilder(BlockTags.CROPS).add(BlockInit.TEA_CROP);
        getOrCreateTagBuilder(BlockTags.BEE_GROWABLES).add(BlockInit.TEA_CROP);
        getOrCreateTagBuilder(BlockTags.MAINTAINS_FARMLAND).add(BlockInit.COFFEE_CROP);
        getOrCreateTagBuilder(BlockTags.CROPS).add(BlockInit.COFFEE_CROP);
        getOrCreateTagBuilder(BlockTags.BEE_GROWABLES).add(BlockInit.COFFEE_CROP);
    }
}
