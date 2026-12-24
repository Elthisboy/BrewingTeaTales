package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.compat.FabricClientCompat;
import net.fabricmc.api.ClientModInitializer;

/** Lo que solo existe en el cliente. Las capas de dibujo ya salen de cada textura. */
public class BrewingTeaTalesClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricClientCompat.renderers();
    }
}
