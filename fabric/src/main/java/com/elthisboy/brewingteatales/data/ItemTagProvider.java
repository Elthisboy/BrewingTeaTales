package com.elthisboy.brewingteatales.data;

import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.FoodDef;
import com.elthisboy.brewingteatales.content.ModTags;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.concurrent.CompletableFuture;

public class ItemTagProvider extends FabricTagProvider<Item> {

    public ItemTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Registries.ITEM, registries);
    }

    // Tags convencionales: el namespace 'c' es el que miran los demas mods
    // (Farmer's Delight, Create, EMI/JEI) para reconocer contenido ajeno.
    private static final TagKey<Item> C_FOODS = convention("foods");
    private static final TagKey<Item> C_DRINKS = convention("drinks");
    private static final TagKey<Item> C_CROPS = convention("crops");
    private static final TagKey<Item> C_SEEDS = convention("seeds");

    private static TagKey<Item> convention(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        FabricTagBuilder teas = getOrCreateTagBuilder(ModTags.TEA_ITEMS)
                .add(ItemInit.GLASS_MUG)
                .add(ItemInit.WATER_GLASS_MUG)
                .add(ItemInit.MUG)
                .add(ItemInit.TALL_GLASS);

        FabricTagBuilder bags = getOrCreateTagBuilder(ModTags.BAG_ITEMS)
                .add(ItemInit.BAG_EMPTY)
                .add(ItemInit.bagTea());

        FabricTagBuilder foods = getOrCreateTagBuilder(C_FOODS);
        FabricTagBuilder drinks = getOrCreateTagBuilder(C_DRINKS)
                .add(ItemInit.WATER_GLASS_MUG);

        for (DrinkDef drink : TeaCatalog.DRINKS) {
            teas.add(ItemInit.drink(drink));
            drinks.add(ItemInit.drink(drink));
            foods.add(ItemInit.drink(drink));
            if (drink.hasBag()) {
                bags.add(ItemInit.bag(drink));
            }
        }

        getOrCreateTagBuilder(ModTags.INGREDIENTS_ITEMS)
                .add(ItemInit.TEA_LEAVES)
                .add(ItemInit.MATCHA_POWDER)
                .add(ItemInit.TAPIOCA_PEARL)
                .add(ItemInit.COFFEE_BEANS)
                .add(ItemInit.GROUND_COFFEE);

        FabricTagBuilder pastries = getOrCreateTagBuilder(ModTags.FOOD_ITEMS);
        for (FoodDef pastry : TeaCatalog.PASTRIES) {
            pastries.add(ItemInit.pastry(pastry));
            foods.add(ItemInit.pastry(pastry));
        }

        getOrCreateTagBuilder(C_CROPS).add(ItemInit.TEA_LEAVES);
        getOrCreateTagBuilder(convention("crops/tea")).add(ItemInit.TEA_LEAVES);
        getOrCreateTagBuilder(C_CROPS).add(ItemInit.COFFEE_BEANS);
        getOrCreateTagBuilder(convention("crops/coffee")).add(ItemInit.COFFEE_BEANS);
        getOrCreateTagBuilder(C_SEEDS).add(ItemInit.COFFEE_BEANS);
        getOrCreateTagBuilder(convention("seeds/coffee")).add(ItemInit.COFFEE_BEANS);
        getOrCreateTagBuilder(C_SEEDS).add(ItemInit.TEA_SEED);
        getOrCreateTagBuilder(convention("seeds/tea")).add(ItemInit.TEA_SEED);
    }
}
