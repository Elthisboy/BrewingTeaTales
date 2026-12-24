package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.blocks.ModBlocks;
import com.elthisboy.brewingteatales.content.ModCompostables;
import com.elthisboy.brewingteatales.items.ModCreativeModeTab;
import com.elthisboy.brewingteatales.items.ModItems;
import com.elthisboy.brewingteatales.village.ModVillagers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.world.level.block.ComposterBlock;

import java.util.List;

@Mod(BrewingTeaTales.MOD_ID)
public class BrewingTeaTalesNeoForge {

    public BrewingTeaTalesNeoForge(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModRegistries.register(modEventBus);
        ModCreativeModeTab.register(modEventBus);
        ModLoot.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModRegistries.shareWithCommon();
            ModCompostables.register();
        });
    }

}
