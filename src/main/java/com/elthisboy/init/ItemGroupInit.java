package com.elthisboy.init;

import com.elthisboy.BrewingTeaTales;
import com.elthisboy.data.provider.BrewingTeaTalesItemTagProvider;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

import java.util.Optional;

public class ItemGroupInit {
    public static final Text BREWING_TEA_TALES_TEXT = Text.translatable("itemGroup."+ BrewingTeaTales.MOD_ID+ ".titleGroup");

    public static final ItemGroup BREWING_TEA_TALES_GROUP = register("brewing_tea_talaes_group", FabricItemGroup.builder()
            .displayName(BREWING_TEA_TALES_TEXT)
            .icon(ItemInit.GREEN_TEA::getDefaultStack)
            .entries((displayContext, entries) -> Registries.ITEM.getIds()
                    .stream()
                    .filter(key -> key.getNamespace().equals(BrewingTeaTales.MOD_ID))
                    .map(Registries.ITEM::getOrEmpty)
                    .map(Optional::orElseThrow)
                    .sorted((item1, item2) -> {
                        // Obtener tags para ambos ítems
                        boolean item1HasTag = item1.getRegistryEntry().isIn(BrewingTeaTalesItemTagProvider.TEA_ITEMS);
                        boolean item2HasTag = item2.getRegistryEntry().isIn(BrewingTeaTalesItemTagProvider.BAG_ITEMS);

                        // Priorizar por tag (primero los que tienen el tag)
                        if (item1HasTag && !item2HasTag) return -1;
                        if (!item1HasTag && item2HasTag) return 1;

                        // Ordenar alfabéticamente como fallback
                        return Registries.ITEM.getId(item1).getPath().compareTo(Registries.ITEM.getId(item2).getPath());
                    })
                    .forEach(entries::add))
            .build());

    public static <T extends ItemGroup> T register(String name, T itemGroup){
        return Registry.register(Registries.ITEM_GROUP, BrewingTeaTales.id(name), itemGroup);
    }

    public static void load() {}
}
