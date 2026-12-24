package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.items.ModItems;
import com.elthisboy.brewingteatales.loot.VillageLoot;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Semillas de te en los cofres de aldea.
 *
 * Fabric tiene un evento para esto; NeoForge no, asi que va por un global loot
 * modifier. Las condiciones ({@code loot_modifiers/tea_seeds.json}) filtran a
 * que tablas se aplica; la pool que se agrega es la de {@link VillageLoot},
 * la misma que usa Fabric.
 */
public class ModLoot extends LootModifier {

    public static final MapCodec<ModLoot> CODEC = RecordCodecBuilder.mapCodec(
            instance -> LootModifier.codecStart(instance).apply(instance, ModLoot::new));

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, BrewingTeaTales.MOD_ID);

    public static final Supplier<MapCodec<? extends IGlobalLootModifier>> TEA_SEEDS =
            SERIALIZERS.register("tea_seeds", () -> CODEC);

    /** La pool se arma una sola vez: es igual para todas las tablas. */
    private static LootPool pool;

    public ModLoot(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (pool == null) {
            pool = VillageLoot.pool(ModItems.TEA_SEED.get()).build();
        }
        pool.addRandomItems(loot::add, context);
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
    }
}
