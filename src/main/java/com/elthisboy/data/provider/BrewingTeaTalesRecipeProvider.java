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
        //MUG
        ShapedRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.MUG,2)
                .input('G', Items.QUARTZ)
                .pattern("G G")
                .pattern("G G")
                .pattern(" G ")
                .criterion(FabricRecipeProvider.hasItem(Items.QUARTZ), conditionsFromItem(Items.QUARTZ))
                .criterion(FabricRecipeProvider.hasItem(Items.GLASS_PANE), conditionsFromItem(Items.GLASS_PANE))
                .offerTo(recipeExporter);



        //GLASS CUP
        ShapedRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.GLASS_MUG,2)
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
                .input(ItemInit.WATER_GLASS_MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_GREEN_TEA), conditionsFromItem(ItemInit.BAG_GREEN_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .offerTo(recipeExporter);


        //BAG CHAMOMILE TEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_CHAMOMILE_TEA,1)
                .input(ItemInit.BAG_TEA)
                .input(Items.OXEYE_DAISY)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .criterion(FabricRecipeProvider.hasItem(Items.OXEYE_DAISY), conditionsFromItem(Items.OXEYE_DAISY))
                .offerTo(recipeExporter);

        //CHAMOMILE TEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.CHAMOMILE_TEA,1)
                .input(ItemInit.BAG_CHAMOMILE_TEA)
                .input(ItemInit.WATER_GLASS_MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_CHAMOMILE_TEA), conditionsFromItem(ItemInit.BAG_CHAMOMILE_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .offerTo(recipeExporter);


        //BAG butterfly pea tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_BUTTERFLY_PEA_TEA,1)
                .input(ItemInit.BAG_TEA)
                .input(Items.ALLIUM)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .criterion(FabricRecipeProvider.hasItem(Items.ALLIUM), conditionsFromItem(Items.ALLIUM))
                .offerTo(recipeExporter);

        //butterfly pea tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BUTTERFLY_PEA_TEA,1)
                .input(ItemInit.BAG_BUTTERFLY_PEA_TEA)
                .input(ItemInit.WATER_GLASS_MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_BUTTERFLY_PEA_TEA), conditionsFromItem(ItemInit.BAG_BUTTERFLY_PEA_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .offerTo(recipeExporter);



        //BAG BLACK tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_BLACK_TEA,1)
                .input(ItemInit.BAG_TEA)
                .input(Items.BLACK_DYE)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .criterion(FabricRecipeProvider.hasItem(Items.BLACK_DYE), conditionsFromItem(Items.BLACK_DYE))
                .offerTo(recipeExporter);

        //BLACK tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BLACK_TEA,1)
                .input(ItemInit.BAG_BLACK_TEA)
                .input(ItemInit.WATER_GLASS_MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_BLACK_TEA), conditionsFromItem(ItemInit.BAG_BLACK_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .offerTo(recipeExporter);
        //BAG Galaxy tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_GALAXY_TEA,1)
                .input(ItemInit.BAG_TEA)
                .input(Items.LAPIS_LAZULI)
                .input(Items.ENDER_PEARL)
                .input(Items.PINK_DYE)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .criterion(FabricRecipeProvider.hasItem(Items.LAPIS_LAZULI), conditionsFromItem(Items.LAPIS_LAZULI))
                .criterion(FabricRecipeProvider.hasItem(Items.ENDER_PEARL), conditionsFromItem(Items.ENDER_PEARL))
                .criterion(FabricRecipeProvider.hasItem(Items.PINK_DYE), conditionsFromItem(Items.PINK_DYE))
                .offerTo(recipeExporter);

        //Galaxy tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.GALAXY_TEA,1)
                .input(ItemInit.BAG_GALAXY_TEA)
                .input(ItemInit.WATER_GLASS_MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_GALAXY_TEA), conditionsFromItem(ItemInit.BAG_GALAXY_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .offerTo(recipeExporter);


        //BAG EARL tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_EARL_GREY_TEA,1)
                .input(ItemInit.BAG_BLACK_TEA)
                .input(Items.GRAY_DYE)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_BLACK_TEA), conditionsFromItem(ItemInit.BAG_BLACK_TEA))
                .criterion(FabricRecipeProvider.hasItem(Items.GRAY_DYE), conditionsFromItem(Items.GRAY_DYE))
                .offerTo(recipeExporter);

        //EARL tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.EARL_GREY_TEA,1)
                .input(ItemInit.BAG_EARL_GREY_TEA)
                .input(ItemInit.WATER_GLASS_MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_EARL_GREY_TEA), conditionsFromItem(ItemInit.BAG_EARL_GREY_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .offerTo(recipeExporter);


        //BAG HIBISCUS tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_HIBISCUS_FLOWER_TEA,1)
                .input(ItemInit.BAG_TEA)
                .input(Items.POPPY)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .criterion(FabricRecipeProvider.hasItem(Items.POPPY), conditionsFromItem(Items.POPPY))
                .offerTo(recipeExporter);

        //HIBISCUS tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.HIBISCUS_FLOWER_TEA,1)
                .input(ItemInit.BAG_HIBISCUS_FLOWER_TEA)
                .input(ItemInit.WATER_GLASS_MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_HIBISCUS_FLOWER_TEA), conditionsFromItem(ItemInit.BAG_HIBISCUS_FLOWER_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .offerTo(recipeExporter);

        //BAG CHAI tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_CHAI_TEA,1)
                .input(ItemInit.BAG_TEA)
                .input(Items.DEAD_BUSH)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .criterion(FabricRecipeProvider.hasItem(Items.DEAD_BUSH), conditionsFromItem(Items.DEAD_BUSH))
                .offerTo(recipeExporter);

        //CHAI tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.CHAI_TEA,1)
                .input(ItemInit.BAG_CHAI_TEA)
                .input(ItemInit.WATER_GLASS_MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_CHAI_TEA), conditionsFromItem(ItemInit.BAG_CHAI_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .offerTo(recipeExporter);

        //tapioca pearl
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.TAPIOCA_PEARL,3)
                .input(Items.BLACK_DYE)
                .input(Items.WHEAT)
                .criterion(FabricRecipeProvider.hasItem(Items.WHEAT), conditionsFromItem(Items.WHEAT))
                .criterion(FabricRecipeProvider.hasItem(Items.BLACK_DYE), conditionsFromItem(Items.BLACK_DYE))
                .offerTo(recipeExporter);



        //boba tea
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BOBA_TEA,1)
                .input(Items.MILK_BUCKET)
                .input(ItemInit.TAPIOCA_PEARL)
                .input(ItemInit.WATER_GLASS_MUG)
                .input(ItemInit.BAG_TEA)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.TAPIOCA_PEARL), conditionsFromItem(ItemInit.TAPIOCA_PEARL))
                .criterion(FabricRecipeProvider.hasItem(Items.MILK_BUCKET), conditionsFromItem(Items.MILK_BUCKET))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .offerTo(recipeExporter);



        //matcha POWDER
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.MATCHA_POWDER,1)
                .input(Items.SHORT_GRASS)
                .input(Items.SHORT_GRASS)
                .criterion(FabricRecipeProvider.hasItem(Items.SHORT_GRASS), conditionsFromItem(Items.SHORT_GRASS))
                .criterion(FabricRecipeProvider.hasItem(Items.SHORT_GRASS), conditionsFromItem(Items.SHORT_GRASS))
                .offerTo(recipeExporter);



        //BAG matcha TEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_MATCHA_TEA,1)
                .input(ItemInit.BAG_TEA)
                .input(ItemInit.MATCHA_POWDER)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.MATCHA_POWDER), conditionsFromItem(ItemInit.MATCHA_POWDER))
                .offerTo(recipeExporter);

        //matcha TEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.MATCHA_TEA,1)
                .input(ItemInit.WATER_GLASS_MUG)
                .input(ItemInit.BAG_MATCHA_TEA)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_MATCHA_TEA), conditionsFromItem(ItemInit.BAG_MATCHA_TEA))
                .offerTo(recipeExporter);


        //BAG CINNAMON TEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BAG_CINNAMON_TEA,1)
                .input(ItemInit.BAG_TEA)
                .input(Items.BROWN_DYE)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_TEA), conditionsFromItem(ItemInit.BAG_TEA))
                .criterion(FabricRecipeProvider.hasItem(Items.BLACK_DYE), conditionsFromItem(Items.BLACK_DYE))
                .offerTo(recipeExporter);

        //CINNAMON TEA
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.CINNAMON_TEA,1)
                .input(ItemInit.BAG_CINNAMON_TEA)
                .input(ItemInit.WATER_GLASS_MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.BAG_CINNAMON_TEA), conditionsFromItem(ItemInit.BAG_CINNAMON_TEA))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.WATER_GLASS_MUG), conditionsFromItem(ItemInit.WATER_GLASS_MUG))
                .offerTo(recipeExporter);


        //..........................................................latte...................................................


        //matcha latte
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.MATCHA_LATTE,1)
                .input(ItemInit.MATCHA_POWDER)
                .input(Items.MILK_BUCKET)
                .input(ItemInit.MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.MATCHA_POWDER), conditionsFromItem(ItemInit.MATCHA_POWDER))
                .criterion(FabricRecipeProvider.hasItem(Items.MILK_BUCKET), conditionsFromItem(Items.MILK_BUCKET))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.MUG), conditionsFromItem(ItemInit.MUG))
                .offerTo(recipeExporter);

        //chai latte
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.CHAI_LATTE,1)
                .input(Items.DEAD_BUSH)
                .input(Items.MILK_BUCKET)
                .input(ItemInit.MUG)
                .criterion(FabricRecipeProvider.hasItem(ItemInit.MATCHA_POWDER), conditionsFromItem(ItemInit.MATCHA_POWDER))
                .criterion(FabricRecipeProvider.hasItem(Items.MILK_BUCKET), conditionsFromItem(Items.MILK_BUCKET))
                .criterion(FabricRecipeProvider.hasItem(ItemInit.MUG), conditionsFromItem(ItemInit.MUG))
                .offerTo(recipeExporter);

        //..........................................................FOOD...................................................
        //Brownie
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.BROWNIE,3)
                .input(Items.WHEAT)
                .input(Items.SUGAR)
                .input(Items.EGG)
                .input(Items.COCOA_BEANS)
                .criterion(FabricRecipeProvider.hasItem(Items.WHEAT), conditionsFromItem(Items.WHEAT))
                .criterion(FabricRecipeProvider.hasItem(Items.EGG), conditionsFromItem(Items.EGG))
                .criterion(FabricRecipeProvider.hasItem(Items.COCOA_BEANS), conditionsFromItem(Items.COCOA_BEANS))
                .criterion(FabricRecipeProvider.hasItem(Items.SUGAR), conditionsFromItem(Items.SUGAR))
                .offerTo(recipeExporter);


        //piece of cake
        ShapelessRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.PIECE_OF_CAKE,6)
                .input(Items.CAKE)
                .criterion(FabricRecipeProvider.hasItem(Items.CAKE), conditionsFromItem(Items.CAKE))
                .offerTo(recipeExporter);

        //donut
        ShapedRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.DONUT,6)
                .input('E', Items.EGG)
                .input('M', Items.MILK_BUCKET)
                .input('W', Items.WHEAT)
                .input('S', Items.SUGAR)
                .input('P', Items.PINK_DYE)
                .pattern("EWP")
                .pattern("W W")
                .pattern("SWM")
                .criterion(FabricRecipeProvider.hasItem(Items.PINK_DYE), conditionsFromItem(Items.PINK_DYE))
                .criterion(FabricRecipeProvider.hasItem(Items.EGG), conditionsFromItem(Items.EGG))
                .criterion(FabricRecipeProvider.hasItem(Items.MILK_BUCKET), conditionsFromItem(Items.MILK_BUCKET))
                .criterion(FabricRecipeProvider.hasItem(Items.WHEAT), conditionsFromItem(Items.WHEAT))
                .criterion(FabricRecipeProvider.hasItem(Items.SUGAR), conditionsFromItem(Items.SUGAR))
                .offerTo(recipeExporter);
        //Crossaint
        ShapedRecipeJsonBuilder.create(RecipeCategory.FOOD, ItemInit.CROISSANT,2)
                .input('W', Items.WHEAT)
                .input('S', Items.SUGAR)
                .pattern(" W ")
                .pattern("WSW")
                .pattern("   ")
                .criterion(FabricRecipeProvider.hasItem(Items.WHEAT), conditionsFromItem(Items.WHEAT))
                .criterion(FabricRecipeProvider.hasItem(Items.SUGAR), conditionsFromItem(Items.SUGAR))
                .offerTo(recipeExporter);

    }
}
