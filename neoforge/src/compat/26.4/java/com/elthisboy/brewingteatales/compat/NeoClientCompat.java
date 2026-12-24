package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.ModRegistries;
import com.elthisboy.brewingteatales.client.TeaTrayRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

/** Lo del cliente que cambia entre versiones de 26.x. Esta copia: 26.4. */
public final class NeoClientCompat {

    private NeoClientCompat() {
    }

    public static void renderers(IEventBus modEventBus) {
        var renderers = DependentDeferredRegister.createBlockEntityRenderers(BrewingTeaTales.MOD_ID);
        renderers.registerRenderer(ModRegistries.TEA_TRAY, TeaTrayRenderer::new);
        renderers.register(modEventBus);
    }
}
