package com.elthisboy.brewingteatales.compat;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootPool;

import java.util.function.Function;

/** Lo que cambia entre versiones de Minecraft 26.x. Esta copia: 26.4. */
public final class Mc {

    private Mc() {
    }

    /** Aviso corto sobre la barra de objetos. */
    public static void overlay(Player player, Component message) {
        player.sendOverlayMessage(message);
    }

    /** Pantalla abierta, o null (pruebas). */
    public static Screen screen(Minecraft mc) {
        return mc.gui.screen();
    }

    /** Cierra la pantalla abierta (pruebas). */
    public static void closeScreen(Minecraft mc) {
        mc.gui.setScreen(null);
    }

    /** Imagen final del juego (capturas de las pruebas). */
    public static RenderTarget mainRenderTarget(Minecraft mc) {
        return mc.gameRenderer.mainRenderTarget();
    }

    /** Si hay traduccion para la clave (pruebas). */
    public static boolean hasLang(String key) {
        return net.minecraft.locale.Language.getInstance().has(key);
    }

    /** Si el bloque se dibuja con el modelo de "falta" (pruebas). */
    public static boolean isMissingBlockModel(Minecraft mc, BlockState state) {
        var models = mc.getModelManager().getBlockStateModelSet();
        return models.get(state) == models.missingModel();
    }

    /** Mundo plano en creativo y pacifico para las pruebas. */
    public static LevelSettings levelSettings(String name) {
        return new LevelSettings(name, GameType.CREATIVE,
                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true,
                WorldDataConfiguration.DEFAULT);
    }

    /** Si el efecto es instantaneo (pruebas). */
    public static boolean isInstant(net.minecraft.world.effect.MobEffect effect) {
        return effect.isInstantaneous();
    }

    /** Da un item al jugador; si no cabe en el inventario, lo tira a sus pies. */
    public static void drop(Player player, ItemStack stack) {
        player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
    }

    /** Codec de bloque para los que se crean solo con sus propiedades. */
    public static <B extends Block> MapCodec<B> blockCodec(Function<BlockBehaviour.Properties, B> factory) {
        return MapCodec.unit(() -> null);
    }

    /** Codec de bloque que nadie usa (las tazas llevan datos propios): desde 26.3 los bloques no tienen codec. */
    public static <B extends Block> MapCodec<B> unusedCodec() {
        return MapCodec.unit(() -> null);
    }

    /** Sonido de bloque de vidrio (en 26.4 son claves de datos, antes SoundType). */
    public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.sounds.BlockSoundSet> GLASS_SOUND =
            net.minecraft.world.level.block.sounds.BlockSoundSets.GLASS;

    /** Al poner la miel en el vaso. */
    public static net.minecraft.sounds.SoundEvent honeyPlace() {
        return net.minecraft.sounds.SoundEvents.HONEY_BLOCK.placeSound().orElseThrow().value();
    }

    /** Bloques que se rompen al empujarlos con un piston (en 26.3 DESTROY pasa a llamarse POPPED). */
    public static final net.minecraft.world.level.material.PushReaction PUSH_BREAKS =
            net.minecraft.world.level.material.PushReaction.POPPED;

    /** Pool de semillas de los cofres de aldea. */
    public static LootPool.Builder seedPool(ItemLike seed, float chance) {
        return LootPool.lootPool()
                .setRolls(net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.exactly(1))
                .when(net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition.randomChance(chance))
                .add(net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(seed)
                        .apply(net.minecraft.world.level.storage.loot.functions.SetItemCountFunction.setCount(
                                net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.between(2, 4))));
    }

    /** Antes de 26.3 el compost era una tabla de ComposterBlock; ahora es un componente del item. */
    public static void addCompostable(Item item, float chance) {
    }

    /** Desde 26.3 el compost es un componente del item: se pone al crearlo. */
    public static Item.Properties compostable(Item.Properties properties, Float chance) {
        if (chance == null) {
            return properties;
        }
        // Los niveles de vanilla: low 30 %, low_medium 50 %, medium 65 %, medium_high 85 %.
        var level = chance >= 0.75F ? net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH
                : chance >= 0.6F ? net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_MEDIUM
                : chance >= 0.4F ? net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_LOW_MEDIUM
                : net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COMPOSTABLE_LOW;
        return properties.compostable(level);
    }
}
