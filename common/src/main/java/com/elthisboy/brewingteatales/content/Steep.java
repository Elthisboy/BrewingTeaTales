package com.elthisboy.brewingteatales.content;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

/**
 * Cuanto se dejo reposar un te en la mesa de infusion.
 *
 * Solo cambia cuanto duran los efectos: apurarlo o olvidarselo se paga, y
 * servirlo en su punto rinde mas que la taza de siempre.
 */
public enum Steep implements StringRepresentable {

    WEAK("weak", 50),
    PERFECT("perfect", 150),
    STRONG("strong", 75);

    public static final Codec<Steep> CODEC = StringRepresentable.fromEnum(Steep::values);

    public static final StreamCodec<ByteBuf, Steep> STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> values()[i], Enum::ordinal);

    private final String name;
    private final int percent;

    Steep(String name, int percent) {
        this.name = name;
        this.percent = percent;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** Clave de traduccion del nombre resultante, ej. "Te verde en su punto". */
    public String nameKey() {
        return "steep_" + name;
    }

    /** Senal del comparador: cuanto mas reposo, mas fuerte. */
    public int signal() {
        return 5 * (ordinal() + 1);
    }

    private MobEffectInstance stretch(MobEffectInstance effect) {
        return new MobEffectInstance(effect.getEffect(),
                Math.max(1, effect.getDuration() * percent / 100), effect.getAmplifier());
    }

    /** Marca una bebida recien servida y le ajusta los efectos. */
    public ItemStack applyTo(ItemStack drink) {
        FoodProperties food = drink.get(DataComponents.FOOD);
        if (food == null) {
            return drink;
        }
        // Con el Builder y no con new PossibleEffect: ver Sweetener
        FoodProperties.Builder effects = new FoodProperties.Builder();
        for (FoodProperties.PossibleEffect possible : food.effects()) {
            effects.effect(stretch(possible.effect()), possible.probability());
        }
        drink.set(ModComponents.steep, this);
        drink.set(DataComponents.FOOD, new FoodProperties(food.nutrition(), food.saturation(), food.canAlwaysEat(),
                food.eatSeconds(), food.usingConvertsTo(), effects.build().effects()));
        return drink;
    }
}
