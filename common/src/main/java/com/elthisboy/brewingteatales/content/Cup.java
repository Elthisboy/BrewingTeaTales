package com.elthisboy.brewingteatales.content;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/**
 * El recipiente en el que se sirve una bebida. Determina que item vacio
 * vuelve al inventario cuando el jugador termina de tomarla.
 */
public enum Cup implements StringRepresentable {

    /** Vaso de vidrio: los tes. */
    GLASS("glass_mug"),

    /** Taza de ceramica: los lattes. */
    CERAMIC("mug"),

    /**
     * Vaso alto sin asa: el cafe helado, y nada mas.
     *
     * A diferencia de los otros dos no es intercambiable — no hay una version
     * "en taza" del cafe helado — asi que no tiene sprite alterno ni acepta el
     * agua de la tetera: es una bebida fria.
     */
    TALL_GLASS("tall_glass");

    public static final Codec<Cup> CODEC = StringRepresentable.fromEnum(Cup::values);

    private final String emptyItemId;

    Cup(String emptyItemId) {
        this.emptyItemId = emptyItemId;
    }

    /** Path del item vacio que devuelve este recipiente. */
    public String emptyItemId() {
        return emptyItemId;
    }

    /** Se usa como propiedad de blockstate: una misma bebida entra en las dos tazas. */
    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
