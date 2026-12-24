package com.elthisboy.brewingteatales.content;

import net.minecraft.world.food.FoodProperties;

/**
 * Un item comestible simple: no tiene recipiente, ni bolsita, ni bloque.
 * Las facturas de la mesa de te.
 *
 * @param id     path del item, ej. {@code croissant}
 * @param name   nombre en ingles para el datagen de traducciones
 * @param nameEs nombre en castellano
 * @param food   nutricion y efectos
 */
public record FoodDef(String id, String name, String nameEs, FoodProperties food) {
}
