package com.elthisboy.brewingteatales.content;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Tags del mod. Los nombres son los de siempre para no romper datapacks
 * que ya los usen.
 */
public final class ModTags {

    private ModTags() {
    }

    /** Todo lo que se toma, mas los vasos. */
    public static final TagKey<Item> TEA_ITEMS = item("tea_items");

    /** Las bolsitas, llenas y vacia. */
    public static final TagKey<Item> BAG_ITEMS = item("bag_items");

    /** Ingredientes intermedios: hojas, polvo de matcha, tapioca. */
    public static final TagKey<Item> INGREDIENTS_ITEMS = item("ingredients_items");

    /** Las facturas. */
    public static final TagKey<Item> FOOD_ITEMS = item("food_items");

    /** Lo que se puede poner sobre la bandeja. */
    public static final TagKey<Item> TRAY_ITEMS = item("tea_tray_items");

    /** Tazas que un tinte convierte en taza de porcelana, incluidas las ya pintadas. */
    public static final TagKey<Item> PAINTABLE_CUPS = item("paintable_cups");

    private static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, BrewingTeaTales.id(path));
    }
}
