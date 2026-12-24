package com.elthisboy.brewingteatales.content;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;

import java.util.List;

/** Nutricion mas efectos. Desde 1.21.2 los efectos ya no viven en FoodProperties. */
public record Meal(FoodProperties food, List<MobEffectInstance> effects) {
}
