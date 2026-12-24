package com.elthisboy.brewingteatales;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Datos del mod que no dependen de ningun loader.
 */
public final class BrewingTeaTales {

    public static final String MOD_ID = "brewingteatales";

    public static final Logger LOGGER = LoggerFactory.getLogger("Brewing Tea Tales");

    /** Clave de traduccion del grupo del menu creativo. */
    public static final String ITEM_GROUP_KEY = "itemGroup." + MOD_ID;

    private BrewingTeaTales() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
