package com.elthisboy.init;

import com.elthisboy.BrewingTeaTales;
import com.elthisboy.items.DrinkableItem;
import com.elthisboy.items.GlassCupItem;

import com.elthisboy.list.FoodList;
import net.minecraft.item.AliasedBlockItem;
import net.minecraft.item.Item;
import net.minecraft.network.state.PlayStateFactories;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;


//prueba del push

public class ItemInit {
    //Glass cup
    public static final Item GLASS_CUP = register("glass_cup",
            new GlassCupItem(new Item.Settings().maxCount(16)));

    //Glass cup with water
    public static final Item WATER_GLASS_CUP = register("water_glass_cup",
            new DrinkableItem(new Item.Settings().maxCount(1).food(FoodList.WATER_DRINK)));

    //CUP
    public static final Item CUP = register("cup", new Item(new Item.Settings().maxCount(16)));

    //seed tea
    public static final Item TEA_SEED = register("tea_seed",
            new AliasedBlockItem(BlockInit.TEA_CROP, new Item.Settings()));
    //tea leaves
    public static final Item TEA_LEAVES = register("tea_leaves",new Item(new Item.Settings()));



    //bag empty
    public static final Item BAG_EMPTY = register("bag_empty", new Item(new Item.Settings()));

    //bag tea
    public static final Item BAG_TEA = register("bag_tea", new Item(new Item.Settings()));




    //Green bag
    public static final Item BAG_GREEN_TEA = register("bag_green_tea", new Item(new Item.Settings()));

    //Green tea
    public static final Item GREEN_TEA = register("green_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.GREEN_TEA_COMPONENT).maxCount(1)));



    //Matcha bag
    public static final Item BAG_MATCHA_TEA = register("bag_matcha_tea", new Item(new Item.Settings()));

    //Matcha tea
    public static final Item MATCHA_TEA = register("matcha_tea",
          new DrinkableItem(new Item.Settings().food(FoodList.MATCHA_TEA_COMPONENT).maxCount(1)));


    public static final Item MATCHA_POWDER = register("matcha_powder", new Item(new Item.Settings()));
    //Matcha bag
    public static final Item BAG_CHAI_TEA = register("bag_chai_tea", new Item(new Item.Settings()));
    //Chai tea //TEA GENERIC
    public static final Item CHAI_TEA = register("chai_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));

    //bag earl grey tea
    public static final Item BAG_EARL_GREY_TEA = register("bag_earl_grey_tea", new Item(new Item.Settings()));
    //Earl grey //TEA GENERIC
    public static final Item EARL_GREY_TEA = register("earl_grey_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));

    //bag Chamomile tea
    public static final Item BAG_CHAMOMILE_TEA = register("bag_chamomile_tea", new Item(new Item.Settings()));
    //Chamomile tea //TEA GENERIC
    public static final Item CHAMOMILE_TEA = register("chamomile_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));


    //Boba Tapioca  pearl
    public static final Item TAPIOCA_PEARL = register("tapioca_pearl", new Item(new Item.Settings()));

    //Boba tea //TEA GENERIC
    public static final Item BOBA_TEA = register("boba_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));


    public static final Item BAG_HIBISCUS_FLOWER_TEA = register("bag_hibiscus_flower_tea", new Item(new Item.Settings()));
    //Hibiscus flower tea //TEA GENERIC
    public static final Item HIBISCUS_FLOWER_TEA = register("hibiscus_flower_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));


    public static final Item BAG_BLACK_TEA = register("bag_black_tea", new Item(new Item.Settings()));
    //Black tea //TEA GENERIC
    public static final Item BLACK_TEA = register("black_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));


    public static final Item BAG_BUTTERFLY_PEA_TEA = register("bag_butterfly_pea_tea", new Item(new Item.Settings()));
    //Butterfly pea tea //TEA GENERIC
    public static final Item BUTTERFLY_PEA_TEA = register("butterfly_pea_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));


    public static final Item BAG_GALAXY_TEA = register("bag_galaxy_tea", new Item(new Item.Settings()));
    //Galaxy tea //TEA GENERIC
    public static final Item GALAXY_TEA = register("galaxy_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));


    public static final Item BAG_CINNAMON_TEA = register("bag_cinnamon_tea", new Item(new Item.Settings()));
    //Cinnamon tea //TEA GENERIC
    public static final Item CINNAMON_TEA = register("cinnamon_tea",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));




    //Chai latte
    public static final Item CHAI_LATTE = register("chai_latte",
            new DrinkableItem(new Item.Settings().food(FoodList.CHAI_LATTE_COMPONENT).maxCount(1)));

    //Matcha latte
    public static final Item MATCHA_LATTE = register("matcha_latte",
            new DrinkableItem(new Item.Settings().food(FoodList.TEA_GENERIC).maxCount(1)));



    public static <T extends Item> T register(String name, T item){
    return Registry.register(Registries.ITEM, BrewingTeaTales.id(name),item);
}




public static void load(){}

}



//Green tea
//Matcha latte
//Chai latte
//Chai tea
//Earl grey
//Chamomile tea

//Boba tea
//Hibiscus flower tea
//Detox tea
//Butterfly pea tea
//Galaxy tea

//Cinnamon tea