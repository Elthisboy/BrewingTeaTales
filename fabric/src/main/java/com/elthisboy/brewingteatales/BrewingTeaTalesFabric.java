package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.content.ModCompostables;
import com.elthisboy.brewingteatales.init.BlockInit;
import com.elthisboy.brewingteatales.init.ItemGroupInit;
import com.elthisboy.brewingteatales.init.ItemInit;
import com.elthisboy.brewingteatales.init.RegistryInit;
import com.elthisboy.brewingteatales.loot.VillageLoot;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public class BrewingTeaTalesFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        BlockInit.load();
        ItemInit.load();
        RegistryInit.load();
        ItemGroupInit.load();

        RegistryInit.registerTrades();
        registerCompostables();
        registerVillageLoot();
    }

    private void registerCompostables() {
        ModCompostables.CHANCES.forEach((path, chance) -> {
            Item item = BuiltInRegistries.ITEM.getValue(BrewingTeaTales.id(path));
            CompostingChanceRegistry.INSTANCE.add(item, chance);
        });
    }

    /** Semillas de te en los cofres de las casas de aldea. */
    private void registerVillageLoot() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (source.isBuiltin() && VillageLoot.TARGETS.contains(key.identifier())) {
                tableBuilder.withPool(VillageLoot.pool(ItemInit.TEA_SEED));
            }
        });
    }
}
