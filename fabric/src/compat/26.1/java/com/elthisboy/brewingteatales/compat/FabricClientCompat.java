package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity;
import com.elthisboy.brewingteatales.client.TeaTrayRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/** Lo del cliente que cambia entre versiones de 26.x. Esta copia: 26.1. */
public final class FabricClientCompat {

    private FabricClientCompat() {
    }

    public static void renderers() {
        BlockEntityRenderers.register(TeaTrayBlockEntity.type, TeaTrayRenderer::new);
    }
}
