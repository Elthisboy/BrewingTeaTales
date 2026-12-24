package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.blocks.ModBlocks;
import com.elthisboy.brewingteatales.content.ModCompostables;
import com.elthisboy.brewingteatales.items.ModCreativeModeTab;
import com.elthisboy.brewingteatales.items.ModItems;
import com.elthisboy.brewingteatales.village.ModVillagers;
import com.elthisboy.brewingteatales.village.TeaTrades;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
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
        NeoForge.EVENT_BUS.addListener(BrewingTeaTalesNeoForge::villagerTrades);
        NeoForge.EVENT_BUS.addListener(BrewingTeaTalesNeoForge::wandererTrades);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModRegistries.shareWithCommon();
            registerCompostables();
        });
    }

    private static void registerCompostables() {
        ModCompostables.CHANCES.forEach((path, chance) -> {
            Item item = BuiltInRegistries.ITEM.get(BrewingTeaTales.id(path));
            ComposterBlock.COMPOSTABLES.put(item, chance.floatValue());
        });
    }

    private static void villagerTrades(VillagerTradesEvent event) {
        if (!event.getType().equals(ModRegistries.TEA_MASTER.get())) {
            return;
        }
        TeaTrades.teaMaster().forEach((level, listings) ->
                event.getTrades().get(level.intValue()).addAll(List.of(listings)));
    }

    private static void wandererTrades(WandererTradesEvent event) {
        event.getGenericTrades().addAll(TeaTrades.wanderingTrader());
    }
}
