package com.elthisboy.brewingteatales;

import com.elthisboy.brewingteatales.blocks.ModBlocks;
import com.elthisboy.brewingteatales.content.ModComponents;
import com.elthisboy.brewingteatales.content.Sweetener;
import com.elthisboy.brewingteatales.recipe.SweetenRecipe;
import com.elthisboy.brewingteatales.sound.ModSounds;
import com.elthisboy.brewingteatales.village.ModVillagers;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;
import java.util.function.Supplier;

/**
 * Todo lo que no son bloques ni items: sonidos, data components, el serializer
 * de la receta de endulzado y el aldeano tea master.
 *
 * Cada uno se copia despues al campo estatico de la clase de common que lo
 * necesita, en {@code BrewingTeaTalesNeoForge#commonSetup}.
 */
public final class ModRegistries {

    private ModRegistries() {
    }

    // -------------------------------------------------------------------------
    // Sonidos
    // -------------------------------------------------------------------------

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, BrewingTeaTales.MOD_ID);

    public static final Supplier<SoundEvent> SIP = sound(ModSounds.SIP);
    public static final Supplier<SoundEvent> POUR = sound(ModSounds.POUR);

    private static Supplier<SoundEvent> sound(String name) {
        Identifier id = BrewingTeaTales.id(name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    // -------------------------------------------------------------------------
    // Data components
    // -------------------------------------------------------------------------

    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, BrewingTeaTales.MOD_ID);

    public static final Supplier<DataComponentType<Sweetener>> SWEETENER =
            COMPONENTS.register(ModComponents.SWEETENER,
                    () -> DataComponentType.<Sweetener>builder()
                            .persistent(Sweetener.CODEC)
                            .networkSynchronized(Sweetener.STREAM_CODEC)
                            .build());

    public static final Supplier<DataComponentType<com.elthisboy.brewingteatales.content.Steep>> STEEP =
            COMPONENTS.register(ModComponents.STEEP,
                    () -> DataComponentType.<com.elthisboy.brewingteatales.content.Steep>builder()
                            .persistent(com.elthisboy.brewingteatales.content.Steep.CODEC)
                            .networkSynchronized(com.elthisboy.brewingteatales.content.Steep.STREAM_CODEC)
                            .build());

    public static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, BrewingTeaTales.MOD_ID);

    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity>> TEA_TRAY =
            BLOCK_ENTITIES.register("tea_tray", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(
                    com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity::new, Set.of(ModBlocks.TEA_TRAY.get())));

    // -------------------------------------------------------------------------
    // Recetas
    // -------------------------------------------------------------------------

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, BrewingTeaTales.MOD_ID);

    public static final Supplier<RecipeSerializer<SweetenRecipe>> SWEETEN =
            RECIPE_SERIALIZERS.register("sweeten", SweetenRecipe::createSerializer);

    // -------------------------------------------------------------------------
    // Aldeano
    // -------------------------------------------------------------------------

    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, BrewingTeaTales.MOD_ID);

    public static final DeferredHolder<PoiType, PoiType> TEA_MASTER_POI =
            POI_TYPES.register(ModVillagers.TEA_MASTER,
                    () -> new PoiType(Set.copyOf(ModBlocks.TEA_STAND.get().getStateDefinition().getPossibleStates()), 1, 1));

    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(Registries.VILLAGER_PROFESSION, BrewingTeaTales.MOD_ID);

    public static final DeferredHolder<VillagerProfession, VillagerProfession> TEA_MASTER =
            PROFESSIONS.register(ModVillagers.TEA_MASTER,
                    () -> new VillagerProfession(
                            net.minecraft.network.chat.Component.translatable("entity.minecraft.villager." + ModVillagers.TEA_MASTER),
                            holder -> holder.is(ModVillagers.TEA_MASTER_POI),
                            holder -> holder.is(ModVillagers.TEA_MASTER_POI),
                            ImmutableSet.of(),
                            ImmutableSet.of(),
                            SoundEvents.VILLAGER_WORK_FARMER,
                            ModVillagers.tradeSets()));

    // -------------------------------------------------------------------------

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
        COMPONENTS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        POI_TYPES.register(modEventBus);
        PROFESSIONS.register(modEventBus);
    }

    /** Le pasa a common los registros que necesita y no puede hacer solo. */
    public static void shareWithCommon() {
        ModSounds.sip = SIP.get();
        ModSounds.pour = POUR.get();
        ModComponents.sweetener = SWEETENER.get();
        ModComponents.steep = STEEP.get();
        com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity.type = TEA_TRAY.get();
        SweetenRecipe.SERIALIZER = SWEETEN.get();
        ModVillagers.teaMaster = TEA_MASTER.get();
    }
}
