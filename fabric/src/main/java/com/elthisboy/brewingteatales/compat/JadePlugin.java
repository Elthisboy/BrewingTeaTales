package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.blocks.CupBlock;
import com.elthisboy.brewingteatales.blocks.DrinkCupBlock;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Muestra el estado de la taza que estas apuntando.
 *
 * Que decir lo sabe {@link CupInfo}, que vive en common; aca solo esta el
 * enganche con Jade, que es lo unico que cambia entre loaders. En Fabric ademas
 * hay que declarar el entrypoint {@code "jade"} en {@code fabric.mod.json}: la
 * anotacion sola no alcanza de este lado.
 */
@WailaPlugin
public class JadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        // Todo el estado esta en el blockstate, asi que alcanza con el
        // componente de cliente: no hay nada que pedirle al servidor.
        registration.registerBlockComponent(CupProvider.INSTANCE, CupBlock.class);
        registration.registerBlockComponent(CupProvider.INSTANCE, DrinkCupBlock.class);
        registration.registerBlockComponent(CupProvider.INSTANCE,
                com.elthisboy.brewingteatales.blocks.InfusionTableBlock.class);
    }

    /**
     * El proveedor.
     *
     * Jade le arma una opcion de config a cada uno, y **exige la traduccion**
     * {@code config.jade.plugin_brewingteatales.cup} o tira {@code AssertionError}
     * al cargar. Por eso hay uno solo para las dos clases de taza.
     */
    public enum CupProvider implements IBlockComponentProvider {
        INSTANCE;

        private static final ResourceLocation UID = BrewingTeaTales.id("cup");

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CupInfo.lines(accessor.getBlockState()).forEach(tooltip::add);
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }
}
