package com.elthisboy.brewingteatales.data;

import com.elthisboy.brewingteatales.blocks.DrinkCupBlock;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.init.BlockInit;
import com.elthisboy.brewingteatales.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.concurrent.CompletableFuture;

public class BlockLootProvider extends FabricBlockLootTableProvider {

    public BlockLootProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        // La planta: siempre devuelve la semilla; ya crecida da hojas y semillas
        LootItemCondition.Builder grown = LootItemBlockStatePropertyCondition
                .hasBlockStateProperties(BlockInit.TEA_CROP)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(CropBlock.AGE, CropBlock.MAX_AGE));

        add(BlockInit.TEA_CROP, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ItemInit.TEA_SEED)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(grown)
                        .add(LootItem.lootTableItem(ItemInit.TEA_LEAVES)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(grown)
                        .add(LootItem.lootTableItem(ItemInit.TEA_SEED)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))));

        // El cafeto: los granos son la semilla; maduro da de 1 a 3 mas
        LootItemCondition.Builder coffeeGrown = LootItemBlockStatePropertyCondition
                .hasBlockStateProperties(BlockInit.COFFEE_CROP)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(CropBlock.AGE, CropBlock.MAX_AGE));
        add(BlockInit.COFFEE_CROP, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ItemInit.COFFEE_BEANS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(coffeeGrown)
                        .add(LootItem.lootTableItem(ItemInit.COFFEE_BEANS)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))));

        // Las tazas vacias y los muebles se recogen enteros
        dropSelf(BlockInit.MUG_BLOCK);
        dropSelf(BlockInit.GLASS_MUG_BLOCK);
        dropSelf(BlockInit.TALL_GLASS_BLOCK);
        dropSelf(BlockInit.TEA_STAND);
        dropSelf(BlockInit.TEA_HEARTH);
        dropSelf(BlockInit.INFUSION_TABLE);
        dropSelf(BlockInit.TEA_TRAY);
        BlockInit.teacups().forEach(this::dropSelf);
        dropSelf(BlockInit.KETTLE);

        // Romper una taza con bebida devuelve hasta donde haya llegado, igual
        // que levantarla con la mano
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            add(BlockInit.drinkBlock(drink), drinkCupTable(drink));
        }
    }

    /** Si esta servida sale la bebida; si no, la taza vacia y con que se empezo. */
    private LootTable.Builder drinkCupTable(DrinkDef drink) {
        Block block = BlockInit.drinkBlock(drink);
        LootItemCondition.Builder served = LootItemBlockStatePropertyCondition
                .hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(DrinkCupBlock.FILLED, true));

        LootTable.Builder table = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(served)
                        .add(LootItem.lootTableItem(Brewing.drinkItem(drink))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(served.invert())
                        .add(LootItem.lootTableItem(Brewing.starterItem(drink))));

        // Un pool por recipiente, recorriendo el enum en vez de listarlos a
        // mano: asi un recipiente nuevo dropea desde el dia uno y no se pierde
        // al romper el bloque.
        for (Cup cup : Cup.values()) {
            table.withPool(emptyCupPool(block, cup));
        }
        return table;
    }

    /** La taza vacia vuelve solo si no llego a servirse, y del material que era. */
    private LootPool.Builder emptyCupPool(Block block, Cup cup) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                .hasProperty(DrinkCupBlock.FILLED, false)
                                .hasProperty(DrinkCupBlock.CUP, cup)))
                .add(LootItem.lootTableItem(Brewing.emptyCup(cup)));
    }
}
