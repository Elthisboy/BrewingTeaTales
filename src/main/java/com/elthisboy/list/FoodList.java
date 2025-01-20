package com.elthisboy.list;

import com.elthisboy.BrewingTeaTales;
import com.elthisboy.init.ItemInit;
import net.minecraft.component.type.FoodComponent;

public class FoodList {

    public static final FoodComponent TEA_GENERIC = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
            .usingConvertsTo(ItemInit.GLASS_CUP)
            .build();

    public static final FoodComponent GREEN_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
            .usingConvertsTo(ItemInit.GLASS_CUP)
            .build();

    public static final FoodComponent MATCHA_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(3)
            .saturationModifier(0.2F)
            .alwaysEdible()
            .usingConvertsTo(ItemInit.GLASS_CUP)
            .build();

    public static final FoodComponent CHAI_LATTE_COMPONENT = new FoodComponent.Builder()
            .nutrition(3)
            .saturationModifier(0.2F)
            .alwaysEdible()
            .usingConvertsTo(ItemInit.GLASS_CUP)
            .build();
}

