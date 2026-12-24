package com.elthisboy.brewingteatales.content;

import net.minecraft.world.food.FoodProperties;

/**
 * Una bebida del mod. Es la unica descripcion que existe de cada te o latte:
 * de aca salen el registro, la comida, las traducciones, los tags, los modelos
 * y las recetas. Agregar una bebida es agregar una fila a {@link TeaCatalog}.
 *
 * @param id        path del item, ej. {@code green_tea}
 * @param name      nombre en ingles para el datagen de traducciones
 * @param nameEs    nombre en castellano
 * @param cup       recipiente, define que item vacio vuelve al inventario
 * @param food      nutricion y efectos
 * @param hasBag    si se prepara desde una bolsita {@code bag_<id>}
 * @param placeable si ademas se puede apoyar como bloque decorativo
 */
public record DrinkDef(
        String id,
        String name,
        String nameEs,
        Cup cup,
        FoodProperties food,
        boolean hasBag,
        boolean placeable
) {

    /** Path del item bolsita. Solo tiene sentido si {@link #hasBag()}. */
    public String bagId() {
        return "bag_" + id;
    }

    /** Nombre en ingles de la bolsita. */
    public String bagName() {
        return "Bag " + name;
    }

    /** Nombre en castellano de la bolsita. */
    public String bagNameEs() {
        return "Saquito de " + nameEs.toLowerCase(java.util.Locale.ROOT);
    }

    /** Path del bloque decorativo. Solo tiene sentido si {@link #placeable()}. */
    public String blockId() {
        return id + "_block";
    }
}
