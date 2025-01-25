package com.elthisboy.data.provider;

import com.elthisboy.BrewingTeaTales;
import com.elthisboy.init.BlockInit;
import com.elthisboy.init.ItemGroupInit;
import com.elthisboy.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class BrewingTeaTalesLanguageProvider extends FabricLanguageProvider {
    public BrewingTeaTalesLanguageProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }
    private static void addText(@NotNull TranslationBuilder builder, @NotNull Text text, @NotNull String value){
        if(text.getContent() instanceof TranslatableTextContent translatableTextContent){
            builder.add(translatableTextContent.getKey(), value);
        }else{
            BrewingTeaTales.LOGGER.warn("Failded to add translation for text {}", text.getString());
        }
    }

    @Override
    public void generateTranslations(RegistryWrapper.WrapperLookup wrapperLookup, TranslationBuilder translationBuilder) {

        addText(translationBuilder, ItemGroupInit.BREWING_TEA_TALES_TEXT, "Brewing Tea Tales Mod");

        //.................................................ITEMS................................................


        translationBuilder.add(ItemInit.WATER_GLASS_MUG,"Water glass mug");


        translationBuilder.add(ItemInit.MUG,"Mug");
        translationBuilder.add(ItemInit.GLASS_MUG,"Glass Mug");

        translationBuilder.add(ItemInit.BAG_TEA,"Bag Tea");
        translationBuilder.add(ItemInit.BAG_EMPTY,"Bag Empty");

        translationBuilder.add(ItemInit.TEA_SEED,"Tea Seed");
        translationBuilder.add(ItemInit.TEA_LEAVES,"Tea Leaves");


        //.................................................TEA_AND_BAG................................................

        translationBuilder.add(ItemInit.GREEN_TEA,"Green Tea");
        translationBuilder.add(ItemInit.BAG_GREEN_TEA,"Bag Green tea");


        translationBuilder.add(ItemInit.TAPIOCA_PEARL,"Tapioca Pearl");
        translationBuilder.add(ItemInit.BOBA_TEA,"Boba Tea");


        translationBuilder.add(ItemInit.BUTTERFLY_PEA_TEA,"Butterfly Pea Tea");
        translationBuilder.add(ItemInit.BAG_BUTTERFLY_PEA_TEA, "Bag Butterfly Pea Tea");

        translationBuilder.add(ItemInit.CHAI_TEA,"Chai Tea");
        translationBuilder.add(ItemInit.BAG_CHAI_TEA, "Bag Chai Tea");

        translationBuilder.add(ItemInit.CHAMOMILE_TEA,"Chamomile Tea");
        translationBuilder.add(ItemInit.BAG_CHAMOMILE_TEA, "Bag Chamomile Tea");

        translationBuilder.add(ItemInit.BLACK_TEA,"Black Tea");
        translationBuilder.add(ItemInit.BAG_BLACK_TEA, "Bag Black Tea");

        translationBuilder.add(ItemInit.EARL_GREY_TEA,"Earl Grey tea");
        translationBuilder.add(ItemInit.BAG_EARL_GREY_TEA, "Bag Earl Grey Tea");

        translationBuilder.add(ItemInit.GALAXY_TEA,"Galaxy Tea");
        translationBuilder.add(ItemInit.BAG_GALAXY_TEA, "Bag Galaxy Tea");

        translationBuilder.add(ItemInit.HIBISCUS_FLOWER_TEA,"Hibiscus Flower Tea");
        translationBuilder.add(ItemInit.BAG_HIBISCUS_FLOWER_TEA, "Bag Hibiscus Flower Tea");

        translationBuilder.add(ItemInit.MATCHA_TEA,"Matcha Tea");
        translationBuilder.add(ItemInit.BAG_MATCHA_TEA, "Bag Matcha Tea");
        translationBuilder.add(ItemInit.MATCHA_POWDER, "Matcha Powder");


        translationBuilder.add(ItemInit.CINNAMON_TEA,"Cinnamon Tea");
        translationBuilder.add(ItemInit.BAG_CINNAMON_TEA,"Bag Cinnamon Tea");



        //..........................................................latte...................................................


        translationBuilder.add(ItemInit.MATCHA_LATTE,"Matcha latte");
        translationBuilder.add(ItemInit.CHAI_LATTE,"Chai latte");

        //..........................................................COFFEE...................................................

        //translationBuilder.add(ItemInit.ICED_COFFEE,"Iced Coffee");

        //..........................................................FOOD...................................................

        translationBuilder.add(ItemInit.CROISSANT,"Croissant");

        translationBuilder.add(ItemInit.PIECE_OF_CAKE,"Piece of Cake");
        translationBuilder.add(ItemInit.DONUT,"Donut");
        translationBuilder.add(ItemInit.BROWNIE,"Brownie");

        //..........................................................BLOCK...................................................
        //translationBuilder.add(BlockInit.TEST1,"Test 1");
        translationBuilder.add(BlockInit.TEA_CROP,"Tea crop");



    }
}
