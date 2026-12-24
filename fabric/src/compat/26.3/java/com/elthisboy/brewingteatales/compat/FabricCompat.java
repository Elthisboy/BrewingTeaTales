package com.elthisboy.brewingteatales.compat;

import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/** Lo que cambia en Fabric API entre versiones de 26.x. Esta copia: 26.3. */
public final class FabricCompat {

    private FabricCompat() {
    }

    /** Punto de interes (puesto de trabajo de aldeano). */
    public static void registerPoi(Identifier id, int maxTickets, int validRange, Block block) {
        PoiHelper.register(id, maxTickets, validRange, block);
    }
}
