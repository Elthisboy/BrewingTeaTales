package com.elthisboy;

import com.elthisboy.data.provider.BrewingTeaTalesBlockTableProvider;
import com.elthisboy.data.provider.BrewingTeaTalesLanguageProvider;
import com.elthisboy.data.provider.BrewingTeaTalesProvider;
import com.elthisboy.data.provider.BrewingTeaTalesBlockTagProvider;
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


    }
}
