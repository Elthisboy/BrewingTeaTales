package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.init.BlockInit;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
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
            BlockRenderLayerMap.INSTANCE.putBlock(cup, RenderType.translucent());
        }

        // El resto solo necesita recortar lo transparente
        for (Block block : new Block[]{BlockInit.TEA_CROP, BlockInit.COFFEE_CROP, BlockInit.KETTLE, BlockInit.TEA_STAND, BlockInit.TEA_HEARTH, BlockInit.INFUSION_TABLE}) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
        }
    }
}
