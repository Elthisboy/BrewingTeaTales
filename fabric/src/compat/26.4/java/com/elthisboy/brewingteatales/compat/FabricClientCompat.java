package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity;
import com.elthisboy.brewingteatales.client.TeaTrayRenderer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Lo del cliente que cambia entre versiones de 26.x. Esta copia: 26.4. */
public final class FabricClientCompat {

    private FabricClientCompat() {
    }

    public static void renderers() {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BrewingTeaTales.id("tea_tray"),
                (BlockEntityRendererProvider<TeaTrayBlockEntity, TeaTrayRenderer.State>) TeaTrayRenderer::new);
    }
}
