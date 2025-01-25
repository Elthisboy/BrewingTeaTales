package com.elthisboy.data.provider;

import com.elthisboy.BrewingTeaTales;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import com.elthisboy.init.ItemInit;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.concurrent.CompletableFuture;

public class BrewingTeaTalesItemTagProvider extends FabricTagProvider<Item> {
    // Constructor requerido por addProvider
    public BrewingTeaTalesItemTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, RegistryKeys.ITEM, registriesFuture);
    }

    public static final TagKey<Item> TEA_ITEMS = TagKey.of(RegistryKeys.ITEM, BrewingTeaTales.id("tea_items"));
    public static final TagKey<Item> BAG_ITEMS = TagKey.of(RegistryKeys.ITEM, BrewingTeaTales.id("bag_items"));
    public static final TagKey<Item> INGREDIENTS_ITEMS = TagKey.of(RegistryKeys.ITEM, BrewingTeaTales.id("ingredients_items"));
    public static final TagKey<Item> FOOD_ITEMS = TagKey.of(RegistryKeys.ITEM, BrewingTeaTales.id("food_items"));

    @Override
    protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
        //..........................................................INGREDIENTS_ITEMS...................................................

        getOrCreateTagBuilder(INGREDIENTS_ITEMS)
                .add(ItemInit.TAPIOCA_PEARL)
                .add(ItemInit.TEA_LEAVES)
                .add(ItemInit.MATCHA_POWDER);

        //..........................................................TEA_ITEMS...................................................

        getOrCreateTagBuilder(TEA_ITEMS)
                .add(ItemInit.GREEN_TEA)
                .add(ItemInit.BOBA_TEA)
                .add(ItemInit.BUTTERFLY_PEA_TEA)
                .add(ItemInit.CHAI_TEA)
                .add(ItemInit.CHAMOMILE_TEA)
                .add(ItemInit.BLACK_TEA)
                .add(ItemInit.EARL_GREY_TEA)
                .add(ItemInit.GALAXY_TEA)
                .add(ItemInit.HIBISCUS_FLOWER_TEA)
                .add(ItemInit.CINNAMON_TEA)
                .add(ItemInit.MATCHA_TEA)
                .add(ItemInit.WATER_GLASS_MUG)
                .add(ItemInit.GLASS_MUG);

        //..........................................................BAG_ITEMS...................................................

        getOrCreateTagBuilder(BAG_ITEMS)
                .add(ItemInit.BAG_EMPTY)
                .add(ItemInit.BAG_TEA)
                .add(ItemInit.BAG_GREEN_TEA)
                .add(ItemInit.BAG_BUTTERFLY_PEA_TEA)
                .add(ItemInit.BAG_CHAI_TEA)
                .add(ItemInit.BAG_CHAMOMILE_TEA)
                .add(ItemInit.BAG_BLACK_TEA)
                .add(ItemInit.BAG_EARL_GREY_TEA)
                .add(ItemInit.BAG_GALAXY_TEA)
                .add(ItemInit.BAG_HIBISCUS_FLOWER_TEA)
                .add(ItemInit.BAG_CINNAMON_TEA)
                .add(ItemInit.BAG_MATCHA_TEA);
        //..........................................................COFFEE...................................................


        //..........................................................FOOD...................................................

        getOrCreateTagBuilder(FOOD_ITEMS)
                .add(ItemInit.CROISSANT)
                .add(ItemInit.PIECE_OF_CAKE)
                .add(ItemInit.BROWNIE)
                .add(ItemInit.DONUT);




    }
}
//Green tea
//Bobba tea
//Butterfly pea tea
//Chai tea
//Chamomile tea
//Black tea
//Earl grey tea
//Galaxy tea
//Hibiscus flower tea
//Cinnamon tea
//Matcha tea
