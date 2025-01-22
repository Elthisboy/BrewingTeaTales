package com.elthisboy.data.provider;

import com.elthisboy.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.data.server.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.MinecartItem;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class BrewingTeaTalesRecipeProvider extends FabricRecipeProvider {
    public BrewingTeaTalesRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public void generate(RecipeExporter recipeExporter) {
        //CUP
        ShapedRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.GLASS_CUP,2)
                .input('G', Items.GLASS_PANE)
                .pattern("G G")
                .pattern("G G")
                .pattern(" G ")
                .criterion(FabricRecipeProvider.hasItem(Items.GLASS_PANE), conditionsFromItem(Items.GLASS_PANE))
                .criterion(FabricRecipeProvider.hasItem(Items.GLASS_PANE), conditionsFromItem(Items.GLASS_PANE))
                .offerTo(recipeExporter);


        //SEEDTEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.TEA_SEED,2)
                .input(Items.WHEAT_SEEDS)
                .input(Items.WHEAT_SEEDS)
                .criterion(FabricRecipeProvider.hasItem(Items.WHEAT_SEEDS), conditionsFromItem(Items.WHEAT_SEEDS))
                .criterion(FabricRecipeProvider.hasItem(Items.WHEAT_SEEDS), conditionsFromItem(Items.WHEAT_SEEDS))
                .offerTo(recipeExporter);

        //BAG_EMPY
        ShapedRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_EMPTY,3)
                .input('P', Items.PAPER)
                .input('S', Items.STRING)
                .pattern("  S")
                .pattern("PP ")
                .pattern("PP ")
                .criterion(FabricRecipeProvider.hasItem(Items.PAPER), conditionsFromItem(Items.PAPER))
                .criterion(FabricRecipeProvider.hasItem(Items.STRING), conditionsFromItem(Items.STRING))
                .offerTo(recipeExporter);
        //BAG TEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_TEA)
                 .input(ItemInit.BAG_EMPTY)
                 .input(ItemInit.TEA_LEAVES)
                 .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_EMPTY), conditionsFromItem(ItemInit.BAG_EMPTY))
                 .criterion(FabricRecipeProvider.hasItem(ItemInit.TEA_LEAVES), conditionsFromItem(ItemInit.TEA_LEAVES))
                 .offerTo(recipeExporter);


        //BAG GREEN TEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_GREEN_TEA,1)
                .input(ItemInit.BAG_TEA)
                .input(Items.SHORT_GRASS)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .criterion(FabricRecipeProvider.hasItem(Items.SHORT_GRASS), conditionsFromItem(Items.SHORT_GRASS))
                .offerTo(recipeExporter);

        //GREEN TEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.GREEN_TEA,1)
                .input(ItemInit.BAG_GREEN_TEA)
                .input(ItemInit.WATER_GLASS_CUP)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_GREEN_TEA), conditionsFromItem(ItemInit.BAG_GREEN_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_CUP), conditionsFromItem(ItemInit.WATER_GLASS_CUP))
                .offerTo(recipeExporter);



    }
}
