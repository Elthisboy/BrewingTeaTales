package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.client.TeaTrayRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Lo que solo existe en el cliente. */
@Mod(value = BrewingTeaTales.MOD_ID, dist = Dist.CLIENT)
public class BrewingTeaTalesNeoForgeClient {

    public BrewingTeaTalesNeoForgeClient(IEventBus modEventBus) {
        modEventBus.addListener(BrewingTeaTalesNeoForgeClient::renderers);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistries.TEA_TRAY.get(), TeaTrayRenderer::new);
    }
}
