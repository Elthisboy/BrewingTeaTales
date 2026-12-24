package com.elthisboy.brewingteatales.village;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

/**
 * El aldeano tea master.
 *
 * Trabaja en una mesita de te ({@code tea_stand}): un aldeano sin oficio que
 * encuentre una sin dueño se dedica al te. Los trueques estan en
 * {@link TeaTrades}; el registro lo hace cada loader.
 */
public final class ModVillagers {

    private ModVillagers() {
    }

    /** Id compartido por el oficio y por su lugar de trabajo. */
    public static final String TEA_MASTER = "tea_master";

    public static final ResourceKey<PoiType> TEA_MASTER_POI =
            ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, BrewingTeaTales.id(TEA_MASTER));

    public static final ResourceKey<VillagerProfession> TEA_MASTER_PROFESSION =
            ResourceKey.create(Registries.VILLAGER_PROFESSION, BrewingTeaTales.id(TEA_MASTER));

    /** Lo completa el loader al registrar. */
    public static VillagerProfession teaMaster;
}
