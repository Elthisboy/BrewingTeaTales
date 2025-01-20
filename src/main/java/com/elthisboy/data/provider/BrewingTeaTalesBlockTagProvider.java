package com.elthisboy.data.provider;

import com.elthisboy.BrewingTeaTales;
import com.elthisboy.init.BlockInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

import java.util.concurrent.CompletableFuture;

public class BrewingTeaTalesBlockTagProvider extends FabricTagProvider.BlockTagProvider {

    public BrewingTeaTalesBlockTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    private static final TagKey<Block> BREWINGTEATALES_TAG = TagKey.of(RegistryKeys.BLOCK, BrewingTeaTales.id("brewingteatalestag"));

    @Override
    protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
        getOrCreateTagBuilder(BlockTags.NEEDS_IRON_TOOL)
                .add(BlockInit.TEST1);

        getOrCreateTagBuilder(BlockTags.PICKAXE_MINEABLE)
                .add(BlockInit.TEST1);

        getOrCreateTagBuilder(BREWINGTEATALES_TAG)
                .add(BlockInit.TEST1)
                .add(Blocks.BLUE_ORCHID);
    }
}
