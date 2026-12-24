package com.elthisboy.brewingteatales.content;

import net.minecraft.core.component.DataComponentType;

/**
 * Los data components propios del mod.
 *
 * El campo lo completa cada loader al registrar: common no conoce ni el
 * Registry de Fabric ni el DeferredRegister de NeoForge, pero si necesita el
 * tipo para leer y escribir el componente.
 */
public final class ModComponents {

    private ModComponents() {
    }

    /** Id tal como se registra. */
    public static final String SWEETENER = "sweetener";

    public static final String STEEP = "steep";

    /** Lo completa el loader al registrar. */
    public static DataComponentType<Steep> steep;

    /** Lo completa el loader al registrar. */
    public static DataComponentType<Sweetener> sweetener;
}
