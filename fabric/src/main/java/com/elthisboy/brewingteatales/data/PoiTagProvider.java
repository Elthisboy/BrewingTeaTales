package com.elthisboy.brewingteatales.data;

import com.elthisboy.brewingteatales.village.ModVillagers;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.ai.village.poi.PoiType;

import java.util.concurrent.CompletableFuture;

/**
 * Sin esto un aldeano sin oficio nunca reclama la mesita: el juego solo mira
 * los lugares de trabajo que estan en {@code acquirable_job_site}.
 */
public class PoiTagProvider extends FabricTagProvider<PoiType> {

    public PoiTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Registries.POINT_OF_INTEREST_TYPE, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        getOrCreateTagBuilder(PoiTypeTags.ACQUIRABLE_JOB_SITE).addOptional(ModVillagers.TEA_MASTER_POI.location());
    }
}
