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

    private static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, BrewingTeaTales.id(path));
    }
}
