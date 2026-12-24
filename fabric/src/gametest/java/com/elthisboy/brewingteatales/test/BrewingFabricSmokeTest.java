package com.elthisboy.brewingteatales.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Prueba en el juego para Fabric (solo desarrollo): ./gradlew :fabric:runClientTest */
public final class BrewingFabricSmokeTest implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientTestScript script = new ClientTestScript("", FabricLoader.getInstance()::isModLoaded);
        ClientTickEvents.END_CLIENT_TICK.register(script::tick);
    }
}
