package com.elthisboy.brewingteatales.loot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Set;

/**
 * Semillas de te en los cofres de aldea.
 *
 * Sin esto la unica forma de empezar es craftear las semillas, que se siente a
 * placeholder para un cultivo. La tabla de destinos y la pool son iguales en
 * los dos loaders; lo que cambia es como se enganchan: Fabric tiene
 * {@code LootTableEvents}, NeoForge usa un global loot modifier.
 */
public final class VillageLoot {

    private VillageLoot() {
    }

    /** Las casas de aldea donde puede aparecer. */
    public static final Set<ResourceLocation> TARGETS = Set.of(
            ResourceLocation.withDefaultNamespace("chests/village/village_plains_house"),
            ResourceLocation.withDefaultNamespace("chests/village/village_savanna_house"),
            ResourceLocation.withDefaultNamespace("chests/village/village_taiga_house"),
            ResourceLocation.withDefaultNamespace("chests/village/village_snowy_house"),
            ResourceLocation.withDefaultNamespace("chests/village/village_desert_house"));

    /** Una de cada tres casas, con dos a cuatro semillas. */
    public static LootPool.Builder pool(ItemLike seed) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(0.35F))
                .add(LootItem.lootTableItem(seed)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F))));
    }
}
