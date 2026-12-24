package com.elthisboy.brewingteatales.init;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ItemGroupInit {

    private ItemGroupInit() {
    }

    public static final CreativeModeTab BREWING_TEA_TALES = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            BrewingTeaTales.id("main"),
            FabricCreativeModeTab.builder()
                    .title(Component.translatable(BrewingTeaTales.ITEM_GROUP_KEY))
                    .icon(() -> new ItemStack(ItemInit.drink(TeaCatalog.GREEN_TEA)))
                    // El orden sale de ItemInit, no de recorrer el registro entero
                    .displayItems((context, entries) -> ItemInit.creativeOrder().forEach(entries::accept))
                    .build());

    /** Fuerza la carga de la clase, y con ella el registro. */
    public static void load() {
    }
}
