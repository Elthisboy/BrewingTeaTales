package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.compat.NeoClientCompat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/** Lo que solo existe en el cliente. */
@Mod(value = BrewingTeaTales.MOD_ID, dist = Dist.CLIENT)
public class BrewingTeaTalesNeoForgeClient {

    public BrewingTeaTalesNeoForgeClient(IEventBus modEventBus) {
        NeoClientCompat.renderers(modEventBus);
    }
}
