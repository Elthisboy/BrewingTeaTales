package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.ModRegistries;
import com.elthisboy.brewingteatales.client.TeaTrayRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Lo del cliente que cambia entre versiones de 26.x. Esta copia: 26.1. */
public final class NeoClientCompat {

    private NeoClientCompat() {
    }

    public static void renderers(IEventBus modEventBus) {
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(ModRegistries.TEA_TRAY.get(), TeaTrayRenderer::new));
    }
}
