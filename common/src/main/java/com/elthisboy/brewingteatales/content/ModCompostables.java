package com.elthisboy.brewingteatales.content;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lo que se puede tirar a la compostera, con su probabilidad de subir un nivel.
 *
 * La tabla vive aca y cada loader la aplica con su API: Fabric tiene
 * {@code CompostingChanceRegistry}, NeoForge escribe en {@code COMPOSTABLES}.
 * Los valores siguen la escala de vanilla: 0.30 hoja suelta, 0.65 verdura,
 * 0.85 comida hecha.
 */
public final class ModCompostables {

    private ModCompostables() {
    }

    /** Registra la tabla en la compostera; en el hilo principal, con los items ya registrados. */
    public static void register() {
        CHANCES.forEach((path, chance) -> com.elthisboy.brewingteatales.compat.Mc.addCompostable(
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(
                        com.elthisboy.brewingteatales.BrewingTeaTales.id(path)), chance));
    }

    /** Probabilidad de un item del mod, o null si no se composta. */
    public static Float chanceOf(String path) {
        return CHANCES.get(path);
    }

    /** Path del item dentro del mod, y su chance. */
    public static final Map<String, Float> CHANCES = build();

    private static Map<String, Float> build() {
        Map<String, Float> chances = new LinkedHashMap<>();

        chances.put("tea_seed", 0.30F);
        chances.put("tea_leaves", 0.30F);
        chances.put("matcha_powder", 0.50F);
        chances.put("tapioca_pearl", 0.50F);
        chances.put("coffee_beans", 0.50F);
        chances.put("ground_coffee", 0.50F);

        // Las bolsitas son papel con hoja adentro; la vacia vale menos
        chances.put("bag_empty", 0.30F);
        chances.put("bag_tea", 0.50F);
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (drink.hasBag()) {
                chances.put(drink.bagId(), 0.50F);
            }
        }

        for (FoodDef pastry : TeaCatalog.PASTRIES) {
            chances.put(pastry.id(), 0.85F);
        }

        return Map.copyOf(chances);
    }
}
