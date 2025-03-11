package com.elthisboy.data.provider;

import com.elthisboy.init.BlockInit;
import com.elthisboy.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.BlockStatePropertyLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;
import net.minecraft.predicate.StatePredicate;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.state.property.IntProperty;

import java.util.concurrent.CompletableFuture;

public class BrewingTeaTalesBlockTableProvider extends FabricBlockLootTableProvider {
    public BrewingTeaTalesBlockTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {

        // Obtener la propiedad "age" del bloque TEA_CROP
        IntProperty ageProperty = (IntProperty) BlockInit.TEA_CROP.getDefaultState().getBlock().getStateManager().getProperty("age");

        addDrop(BlockInit.TEA_CROP, LootTable.builder()
                .pool(LootPool.builder()
                        .rolls(ConstantLootNumberProvider.create(1)) // Siempre evalúa este pool
                        .conditionally(BlockStatePropertyLootCondition.builder(BlockInit.TEA_CROP)
                                .properties(StatePredicate.Builder.create().exactMatch(ageProperty, 7))) // Condición: solo cuando age=7
                        .with(ItemEntry.builder(ItemInit.TEA_LEAVES) // Hojas de té
                                .apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(1.0F, 4.0F))) // Entre 1 y 4 hojas
                        )
                )
                .pool(LootPool.builder()
                        .rolls(ConstantLootNumberProvider.create(1)) // Siempre evalúa este pool
                        .conditionally(BlockStatePropertyLootCondition.builder(BlockInit.TEA_CROP)
                                .properties(StatePredicate.Builder.create().exactMatch(ageProperty, 7))) // Condición: solo cuando age=7
                        .with(ItemEntry.builder(ItemInit.TEA_SEED) // SEMILLAS
                                .apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(2.0F, 4.0F))) // Entre 1 y 3 semillas
                        )
                )
                .pool(LootPool.builder()
                        .rolls(ConstantLootNumberProvider.create(1)) // Siempre evalúa este pool
                        .conditionally(BlockStatePropertyLootCondition.builder(BlockInit.TEA_CROP)
                                .properties(StatePredicate.Builder.create().exactMatch(ageProperty, 1))) // Condición: solo cuando age=1
                        .with(ItemEntry.builder(ItemInit.TEA_SEED) // SEMILLAS
                                .apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(1.0F, 1.0F))) // Entre 1 y 1 semillas
                        )
                )
        );

        addDrop(BlockInit.MUG_BLOCK);
        addDrop(BlockInit.GREEN_TEA_BLOCK);

    }
}


