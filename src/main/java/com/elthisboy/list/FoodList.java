package com.elthisboy.list;

import com.elthisboy.BrewingTeaTales;
import com.elthisboy.init.ItemInit;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class FoodList extends ItemInit {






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
            .build();

    //Green tea
    public static final FoodComponent GREEN_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            .build();

    public static final FoodComponent BOBA_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            .build();

    public static final FoodComponent CHAMOMILE_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            .build();

    public static final FoodComponent BLACK_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            .build();

    public static final FoodComponent EARL_GREY_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            .build();
    public static final FoodComponent GALAXY_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            .statusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            .statusEffect(new StatusEffectInstance(StatusEffects.HASTE, 120 * 20, 0), 1.0F) // 15 seconds, level 1


            .build();
    public static final FoodComponent HIBISCUS_FLOWER_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.INSTANT_HEALTH, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            .build();


    public static final FoodComponent CINNAMON_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            .build();
    public static final FoodComponent BUTTERFLY_PEA_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 120 * 20, 0), 2.0F) // 15 seconds, level 1
            .build();

    public static final FoodComponent MATCHA_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 120 * 20, 0), 3.0F) // 15 seconds, level 1
            .build();

    public static final FoodComponent CHAI_TEA_COMPONENT = new FoodComponent.Builder()
            .nutrition(4)
            .saturationModifier(0.1F)
            .alwaysEdible()
//            .usingConvertsTo(ItemInit.GLASS_MUG)
            .statusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 120 * 20, 0), 3.0F) // 15 seconds, level 1
            .build();




    //..........................................................latte...................................................


    public static final FoodComponent MATCHA_LATTE_COMPONENT = new FoodComponent.Builder()
            .nutrition(3)
            .saturationModifier(0.2F)
            .alwaysEdible()
            .statusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 120 * 20, 0), 3.0F) // 15 seconds, level 1
            .statusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 120 * 20, 0), 3.0F) // 15 seconds, level 1
            //.usingConvertsTo(ItemInit.MUG)
            .build();

    public static final FoodComponent CHAI_LATTE_COMPONENT = new FoodComponent.Builder()
            .nutrition(3)
            .saturationModifier(0.2F)
            .alwaysEdible()
            .statusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 120 * 20, 0), 3.0F) // 15 seconds, level 1
            .statusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 120 * 20, 0), 1.0F) // 15 seconds, level 1
            //.usingConvertsTo(ItemInit.MUG)
            .build();

    public static void load(){}
}

