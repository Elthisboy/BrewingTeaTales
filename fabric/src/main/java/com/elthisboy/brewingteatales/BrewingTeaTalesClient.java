package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.init.BlockInit;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;

/**
 * NeoForge lee el {@code render_type} del propio JSON del modelo; Fabric no
 * tiene equivalente, asi que de este lado hay que declararlo a mano.
 *
 * Ninguno puede quedar afuera: la capa por defecto es {@code solid}, que no
 * sabe de transparencias, y cualquier modelo con textura calada se dibuja mal.
 */
@Environment(EnvType.CLIENT)
public class BrewingTeaTalesClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Las tazas llevan vidrio, que necesita mezclarse con lo de atras
        for (Block cup : BlockInit.cups()) {
            BlockRenderLayerMap.putBlock(cup, ChunkSectionLayer.TRANSLUCENT);
        }

        for (Block cup : BlockInit.teacups()) {
            BlockRenderLayerMap.putBlock(cup, ChunkSectionLayer.CUTOUT);
        }
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(
                com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity.type, com.elthisboy.brewingteatales.client.TeaTrayRenderer::new);

        // El resto solo necesita recortar lo transparente
        for (Block block : new Block[]{BlockInit.TEA_CROP, BlockInit.COFFEE_CROP, BlockInit.KETTLE, BlockInit.TEA_STAND, BlockInit.TEA_HEARTH, BlockInit.INFUSION_TABLE, BlockInit.TEA_TRAY}) {
            BlockRenderLayerMap.putBlock(block, ChunkSectionLayer.CUTOUT);
        }
    }
}
