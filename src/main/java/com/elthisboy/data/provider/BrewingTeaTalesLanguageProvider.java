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
        translationBuilder.add(ItemInit.WATER_GLASS_CUP,"Water glass cup");
        translationBuilder.add(ItemInit.CUP,"Cup");
        translationBuilder.add(ItemInit.GLASS_CUP,"Glass cup");

        translationBuilder.add(ItemInit.BAG_TEA,"Bag tea");
        translationBuilder.add(ItemInit.BAG_EMPTY,"Bag Empty");

        translationBuilder.add(ItemInit.TEA_SEED,"Tea seed");
        translationBuilder.add(ItemInit.TEA_LEAVES,"Tea leaves");




        translationBuilder.add(ItemInit.GREEN_TEA,"Green tea");
        translationBuilder.add(ItemInit.BAG_GREEN_TEA,"Bag green tea");



        translationBuilder.add(ItemInit.TAPIOCA_PEARL,"Tapioca pearl");
        translationBuilder.add(ItemInit.BOBA_TEA,"Boba tea");


        translationBuilder.add(ItemInit.BUTTERFLY_PEA_TEA,"Butterfly pea tea");
        translationBuilder.add(ItemInit.BAG_BUTTERFLY_PEA_TEA, "Bag Butterfly Pea Tea");

        translationBuilder.add(ItemInit.CHAI_TEA,"Chai tea");
        translationBuilder.add(ItemInit.BAG_CHAI_TEA, "Bag Chai Tea");

        translationBuilder.add(ItemInit.CHAMOMILE_TEA,"Chamomile tea");
        translationBuilder.add(ItemInit.BAG_CHAMOMILE_TEA, "Bag Chamomile Tea");

        translationBuilder.add(ItemInit.BLACK_TEA,"Black tea");
        translationBuilder.add(ItemInit.BAG_BLACK_TEA, "Bag Black Tea");

        translationBuilder.add(ItemInit.EARL_GREY_TEA,"Earl grey tea");
        translationBuilder.add(ItemInit.BAG_EARL_GREY_TEA, "Bag Earl Grey Tea");

        translationBuilder.add(ItemInit.GALAXY_TEA,"Galaxy tea");
        translationBuilder.add(ItemInit.BAG_GALAXY_TEA, "Bag Galaxy Tea");

        translationBuilder.add(ItemInit.HIBISCUS_FLOWER_TEA,"Hibiscus flower tea");
        translationBuilder.add(ItemInit.BAG_HIBISCUS_FLOWER_TEA, "Bag Hibiscus Flower Tea");

        translationBuilder.add(ItemInit.MATCHA_TEA,"Matcha tea");
        translationBuilder.add(ItemInit.BAG_MATCHA_TEA, "Bag Matcha Tea");
        translationBuilder.add(ItemInit.MATCHA_POWDER, "Matcha Powder");


        translationBuilder.add(ItemInit.CINNAMON_TEA,"Cinnamon tea");
        translationBuilder.add(ItemInit.BAG_CINNAMON_TEA,"Bag Cinnamon tea");






        translationBuilder.add(ItemInit.MATCHA_LATTE,"Matcha latte");
        translationBuilder.add(ItemInit.CHAI_LATTE,"Chai latte");

        //translationBuilder.add(BlockInit.TEST1,"Test 1");
        translationBuilder.add(BlockInit.TEA_CROP,"Tea crop");

        addText(translationBuilder, ItemGroupInit.BREWING_TEA_TALES_TEXT, "Brewing Tea Tales Mod");


    }
}
