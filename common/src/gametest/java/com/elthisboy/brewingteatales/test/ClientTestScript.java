package com.elthisboy.brewingteatales.test;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.FoodDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

/**
 * Prueba en el juego de 1.21.1 (solo desarrollo), la misma para los dos loaders.
 * Abre (o crea, plano y en creativo) el mundo {@link #WORLD}, corre
 * {@link BrewingChecks}, comprueba modelos y traducciones en el cliente, saca
 * capturas, escribe brewingteatales_gametest.txt y cierra el juego.
 */
public final class ClientTestScript {

    public static final String WORLD = "BrewingTest";

    private final String prefix;
    private final Predicate<String> modLoaded;
    private final List<String> results = new CopyOnWriteArrayList<>();
    private int ticks = -1;
    private int waiting;
    private int failures;
    private boolean opened;

    public ClientTestScript(String prefix, Predicate<String> modLoaded) {
        this.prefix = prefix;
        this.modLoaded = modLoaded;
    }

    public void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            if (!opened && mc.screen instanceof TitleScreen) {
                opened = true;
                openOrCreate(mc);
            }
            if (++waiting % 100 == 0 && waiting >= 3600) {
                check("game reaches the world", false, String.valueOf(mc.screen));
                finish(mc);
            }
            return;
        }
        ticks++;
        // Sin foco la ventana abre el menu de pausa y tapa las capturas.
        mc.options.pauseOnLostFocus = false;
        if (mc.screen != null && ticks > 20 && ticks != 70) {
            mc.setScreen(null);
        }
        MinecraftServer server = mc.getSingleplayerServer();
        switch (ticks) {
            case 60 -> server.execute(() -> {
                for (String command : List.of("time set noon", "gamerule doDaylightCycle false",
                        "weather clear", "gamemode creative @a", "fill -3 99 -3 20 99 14 minecraft:grass_block",
                        "fill -3 100 -3 20 110 14 minecraft:air")) {
                    run(server, command);
                }
                BrewingChecks.run(server, this::check);
                BrewingChecks.buildScene(server);
                run(server, "tp @p 9.5 103.2 -1.5 0 30");
            });
            case 70 -> clientChecks(mc);
            case 100 -> look(mc, 0F, 30F);
            case 260 -> shot(mc, "scene");
            case 262 -> server.execute(() -> run(server, "tp @p 9.5 103.2 14.5 180 32"));
            case 266 -> look(mc, 180F, 32F);
            case 300 -> shot(mc, "crops");
            case 302 -> server.execute(() -> run(server, "tp @p 25.5 101 -2.2 0 14"));
            case 306 -> look(mc, 0F, 14F);
            case 340 -> shot(mc, "hearth");
            case 342 -> server.execute(() -> run(server, "tp @p 37.5 101 -1.6 0 22"));
            case 346 -> look(mc, 0F, 22F);
            case 380 -> shot(mc, "infusion");
            case 382 -> server.execute(() -> run(server, "tp @p 52.5 101.2 -1.5 0 42"));
            case 386 -> look(mc, 0F, 42F);
            case 420 -> shot(mc, "teaware");
            case 425 -> finish(mc);
            default -> { }
        }
    }

    /** Modelo y nombre de cada item y bloque del mod, tal como los ve el cliente. */
    private void clientChecks(Minecraft mc) {
        List<String> noModel = new ArrayList<>();
        List<String> noName = new ArrayList<>();
        var missing = mc.getModelManager().getItemModel(BrewingTeaTales.id("__no_such_model__"));
        for (Item item : BuiltInRegistries.ITEM) {
            var key = BuiltInRegistries.ITEM.getKey(item);
            if (!key.getNamespace().equals(BrewingTeaTales.MOD_ID)) {
                continue;
            }
            if (mc.getModelManager().getItemModel(new ItemStack(item).get(net.minecraft.core.component.DataComponents.ITEM_MODEL)) == missing) {
                noModel.add(key.getPath());
            }
            if (!I18n.exists(item.getDescriptionId())) {
                noName.add(key.getPath());
            }
        }
        for (Block block : BuiltInRegistries.BLOCK) {
            var key = BuiltInRegistries.BLOCK.getKey(block);
            if (!key.getNamespace().equals(BrewingTeaTales.MOD_ID)) {
                continue;
            }
            if (mc.getBlockRenderer().getBlockModelShaper().getBlockModel(block.defaultBlockState()) == missing) {
                noModel.add("block:" + key.getPath());
            }
        }
        check("every item and block has a model", noModel.isEmpty(), noModel.toString());
        List<String> flat = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            String tray = com.elthisboy.brewingteatales.client.TeaTrayRenderer.standing(new ItemStack(item));
            if (tray != null && mc.getResourceManager()
                    .getResource(BrewingTeaTales.id("items/tray/" + tray + ".json")).isEmpty()) {
                flat.add(tray);
            }
        }
        check("every cup stands on the tray", flat.isEmpty(), flat.toString());
        check("every item has an English name", noName.isEmpty(), noName.toString());
        List<String> noLore = new ArrayList<>();
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (!I18n.exists("tooltip." + BrewingTeaTales.MOD_ID + "." + drink.id())
                    && !I18n.exists("item." + BrewingTeaTales.MOD_ID + "." + drink.id() + ".lore")) {
                noLore.add(drink.id());
            }
        }
        BrewingTeaTales.LOGGER.info("[brewing-test] drinks without lore key (informational): {}", noLore);
        for (FoodDef pastry : TeaCatalog.PASTRIES) {
            if (!I18n.exists("item." + BrewingTeaTales.MOD_ID + "." + pastry.id())) {
                check("pastry name " + pastry.id(), false, "missing");
            }
        }
    }

    private static void openOrCreate(Minecraft mc) {
        if (mc.getLevelSource().levelExists(WORLD)) {
            mc.createWorldOpenFlows().openWorld(WORLD, () -> { });
            return;
        }
        GameRules rules = new GameRules(FeatureFlags.DEFAULT_FLAGS);
        rules.set(GameRules.ADVANCE_TIME, false, null);
        rules.set(GameRules.SPAWN_MOBS, false, null);
        LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                rules, WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(0L, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET)
                        .getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                new TitleScreen());
    }

    private static void look(Minecraft mc, float yaw, float pitch) {
        mc.player.setYRot(yaw);
        mc.player.setXRot(pitch);
    }

    private void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, "brewingteatales_" + prefix + name + ".png", mc.getMainRenderTarget(), 1, msg -> { });
    }

    private void finish(Minecraft mc) {
        try {
            Files.write(Path.of("brewingteatales_gametest.txt"), results);
        } catch (java.io.IOException e) {
            BrewingTeaTales.LOGGER.error("could not write test results", e);
        }
        BrewingTeaTales.LOGGER.info("[brewing-test] DONE {} failure(s)", failures);
        mc.stop();
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    private void check(String name, boolean ok, String detail) {
        if (!ok) {
            failures++;
        }
        results.add((ok ? "PASS " : "FAIL ") + name + " (" + detail + ")");
        BrewingTeaTales.LOGGER.info("[brewing-test] {} {} ({})", ok ? "PASS" : "FAIL", name, detail);
    }
}
