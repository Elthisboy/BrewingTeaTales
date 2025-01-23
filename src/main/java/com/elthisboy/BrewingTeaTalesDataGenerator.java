package com.elthisboy;

import com.elthisboy.data.provider.*;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class BrewingTeaTalesDataGenerator implements DataGeneratorEntrypoint  {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(BrewingTeaTalesProvider::new);
        pack.addProvider(BrewingTeaTalesLanguageProvider::new);
        pack.addProvider(BrewingTeaTalesBlockTableProvider::new);
        pack.addProvider(BrewingTeaTalesBlockTagProvider::new);
        pack.addProvider(BrewingTeaTalesRecipeProvider::new);
        pack.addProvider(BrewingTeaTalesItemTagProvider::new);

    }
}
