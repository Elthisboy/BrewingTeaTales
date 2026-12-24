package com.elthisboy.brewingteatales.content;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;

import java.util.List;

/**
 * Lo que se le puede agregar a una bebida para cambiarla.
 *
 * No genera items nuevos: viaja en un data component sobre el propio te, asi
 * que el menu creativo sigue teniendo una entrada por bebida y no tres.
 */
public enum Sweetener implements StringRepresentable {

    /** Sin endulzar. Solo lo usa el blockstate de la taza. */
    NONE("none", ""),

    /** Miel: llena mas, los efectos quedan igual. */
    HONEY("honey", "with_honey"),

    /** Azucar: el efecto sube un nivel pero dura la mitad. */
    SUGAR("sugar", "with_sugar");

    public static final Codec<Sweetener> CODEC = StringRepresentable.fromEnum(Sweetener::values);

    public static final StreamCodec<ByteBuf, Sweetener> STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> values()[i], Enum::ordinal);

    private final String name;
    private final String nameKey;

    Sweetener(String name, String nameKey) {
        this.name = name;
        this.nameKey = nameKey;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** Clave de traduccion del nombre resultante, ej. "Te verde con miel". */
    public String nameKey() {
        return nameKey;
    }

    /** Si efectivamente endulza algo. */
    public boolean isSome() {
        return this != NONE;
    }

    /** La comida que resulta de agregarle esto a una bebida. */
    public FoodProperties apply(FoodProperties base) {
        return switch (this) {
            case NONE -> base;
            case HONEY -> new FoodProperties(
                    base.nutrition() + 2,
                    base.saturation() + 1.2F,
                    base.canAlwaysEat(),
                    base.eatSeconds(),
                    base.usingConvertsTo(),
                    base.effects());
            case SUGAR -> new FoodProperties(
                    base.nutrition(),
                    base.saturation(),
                    base.canAlwaysEat(),
                    base.eatSeconds(),
                    base.usingConvertsTo(),
                    concentrate(base.effects()));
        };
    }

    /**
     * Un nivel mas, la mitad de tiempo.
     *
     * La lista se arma con el Builder y no con {@code new PossibleEffect(...)}
     * a proposito: NeoForge parchea ese record para que el efecto llegue por un
     * Supplier, asi que el constructor no tiene la misma firma que en vanilla y
     * el modulo common no compilaria contra los dos. El Builder si es igual.
     */
    private static List<FoodProperties.PossibleEffect> concentrate(List<FoodProperties.PossibleEffect> effects) {
        FoodProperties.Builder builder = new FoodProperties.Builder();
        for (FoodProperties.PossibleEffect possible : effects) {
            MobEffectInstance effect = possible.effect();
            builder.effect(
                    new MobEffectInstance(
                            effect.getEffect(),
                            Math.max(1, effect.getDuration() / 2),
                            effect.getAmplifier() + 1),
                    possible.probability());
        }
        return builder.build().effects();
    }
}
