package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.data.AdvancementProvider;
import com.elthisboy.brewingteatales.data.BlockLootProvider;
import com.elthisboy.brewingteatales.data.BlockTagProvider;
import com.elthisboy.brewingteatales.data.ItemTagProvider;
import com.elthisboy.brewingteatales.data.LanguageProvider;
import com.elthisboy.brewingteatales.data.ModelProvider;
import com.elthisboy.brewingteatales.data.PoiTagProvider;
import com.elthisboy.brewingteatales.data.RecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * Corre solo desde Fabric y escribe en {@code common/src/generated/resources},
 * asi los dos loaders consumen exactamente los mismos datos.
 *
 * <pre>./gradlew :fabric:runDatagen</pre>
 */
public class BrewingTeaTalesDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();

        pack.addProvider(ModelProvider::new);
        pack.addProvider(BlockLootProvider::new);
        pack.addProvider(BlockTagProvider::new);
        pack.addProvider(ItemTagProvider::new);
        pack.addProvider(PoiTagProvider::new);
        pack.addProvider(RecipeProvider::new);
        pack.addProvider(AdvancementProvider::new);

        pack.addProvider(LanguageProvider::english);
        // Castellano neutro para Espana y Mexico, rioplatense para Argentina
        pack.addProvider((output, registries) ->
                LanguageProvider.spanish(output, registries, "es_es", LanguageProvider.NEUTRAL));
        pack.addProvider((output, registries) ->
                LanguageProvider.spanish(output, registries, "es_mx", LanguageProvider.NEUTRAL));
        pack.addProvider((output, registries) ->
                LanguageProvider.spanish(output, registries, "es_ar", LanguageProvider.RIOPLATENSE));
    }
}
