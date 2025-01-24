package com.elthisboy.list;

import com.elthisboy.BrewingTeaTales;
import com.elthisboy.init.ItemInit;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class FoodList {

    public static final FoodComponent WATER_DRINK = new FoodComponent.Builder()
            .nutrition(0)
            .saturationModifier(0.0F) // No restaura saturación
            .alwaysEdible() // Puede consumirse incluso si el jugador tiene hambre llena
            .build();

    public static final FoodComponent FOOD_GENERIC = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
            .build();

    public static final FoodComponent TEA_GENERIC = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
            .usingConvertsTo(ItemInit.GLASS_MUG)
            .build();

    public static final FoodComponent GREEN_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 15 * 20, 0), 1.0F) // 15 seconds, level 1
            .build();

    public static final FoodComponent MATCHA_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(3)
            .saturationModifier(0.2F)
            .alwaysEdible()
            .usingConvertsTo(ItemInit.GLASS_MUG)
            .build();

    public static final FoodComponent CHAI_LATTE_COMPONENT = new FoodComponent.Builder()
            .nutrition(3)
            .saturationModifier(0.2F)
            .alwaysEdible()
            .usingConvertsTo(ItemInit.GLASS_MUG)
            .build();
}

