package com.elthisboy.brewingteatales.content;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

import java.util.ArrayList;
import java.util.List;

/** Puente entre {@link Meal} y los componentes de comida de 1.21.11 (FOOD + CONSUMABLE). */
public final class Meals {

    private Meals() {
    }

    /** Propiedades de item de una bebida: se bebe, con sus efectos. */
    public static Item.Properties drink(Item.Properties properties, Meal meal) {
        return properties.food(meal.food(), consumable(meal.effects()));
    }

    public static Consumable consumable(List<MobEffectInstance> effects) {
        Consumable.Builder builder = Consumable.builder()
                .consumeSeconds(1.6F)
                .animation(ItemUseAnimation.DRINK)
                .sound(SoundEvents.GENERIC_DRINK);
        if (!effects.isEmpty()) {
            builder.onConsume(new ApplyStatusEffectsConsumeEffect(effects));
        }
        return builder.build();
    }

    /** Los efectos que da esta pila al beberla. */
    public static List<MobEffectInstance> effectsOf(ItemStack stack) {
        List<MobEffectInstance> out = new ArrayList<>();
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            for (ConsumeEffect effect : consumable.onConsumeEffects()) {
                if (effect instanceof ApplyStatusEffectsConsumeEffect apply) {
                    out.addAll(apply.effects());
                }
            }
        }
        return out;
    }

    public static void setEffects(ItemStack stack, List<MobEffectInstance> effects) {
        stack.set(DataComponents.CONSUMABLE, consumable(effects));
    }
}
