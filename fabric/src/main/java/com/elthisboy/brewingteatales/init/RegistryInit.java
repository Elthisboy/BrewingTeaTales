package com.elthisboy.brewingteatales.init;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.ModComponents;
import com.elthisboy.brewingteatales.content.Sweetener;
import com.elthisboy.brewingteatales.recipe.SweetenRecipe;
import com.elthisboy.brewingteatales.sound.ModSounds;
import com.elthisboy.brewingteatales.village.ModVillagers;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

/**
 * Todo lo que no son bloques ni items: sonidos, data components, el serializer
 * de la receta de endulzado y el aldeano tea master.
 *
 * Cada campo se guarda ademas en la clase de common que lo necesita, que es
 * como el codigo compartido llega a usar registros que no puede hacer el mismo.
 */
public final class RegistryInit {

    private RegistryInit() {
    }

    // -------------------------------------------------------------------------
    // Sonidos
    // -------------------------------------------------------------------------

    static {
        ModSounds.sip = registerSound(ModSounds.SIP);
        ModSounds.pour = registerSound(ModSounds.POUR);
    }

    private static SoundEvent registerSound(String name) {
        Identifier id = BrewingTeaTales.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    // -------------------------------------------------------------------------
    // Data components
    // -------------------------------------------------------------------------

    static {
        ModComponents.sweetener = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                BrewingTeaTales.id(ModComponents.SWEETENER),
                DataComponentType.<Sweetener>builder()
                        .persistent(Sweetener.CODEC)
                        .networkSynchronized(Sweetener.STREAM_CODEC)
                        .build());
        com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity.type = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE, BrewingTeaTales.id("tea_tray"),
                net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder
                        .create(com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity::new, BlockInit.TEA_TRAY).build());

        ModComponents.steep = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                BrewingTeaTales.id(ModComponents.STEEP),
                DataComponentType.<com.elthisboy.brewingteatales.content.Steep>builder()
                        .persistent(com.elthisboy.brewingteatales.content.Steep.CODEC)
                        .networkSynchronized(com.elthisboy.brewingteatales.content.Steep.STREAM_CODEC)
                        .build());
    }

    // -------------------------------------------------------------------------
    // Recetas
    // -------------------------------------------------------------------------

    static {
        SweetenRecipe.SERIALIZER = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                BrewingTeaTales.id("sweeten"),
                SweetenRecipe.createSerializer());
    }

    // -------------------------------------------------------------------------
    // Aldeano
    // -------------------------------------------------------------------------

    static {
        com.elthisboy.brewingteatales.compat.FabricCompat.registerPoi(
                ModVillagers.TEA_MASTER_POI.identifier(), 1, 1, BlockInit.TEA_STAND);

        ModVillagers.teaMaster = Registry.register(
                BuiltInRegistries.VILLAGER_PROFESSION,
                ModVillagers.TEA_MASTER_PROFESSION.identifier(),
                new VillagerProfession(
                        net.minecraft.network.chat.Component.translatable("entity.minecraft.villager." + ModVillagers.TEA_MASTER),
                        holder -> holder.is(ModVillagers.TEA_MASTER_POI),
                        holder -> holder.is(ModVillagers.TEA_MASTER_POI),
                        ImmutableSet.of(),
                        ImmutableSet.of(),
                        SoundEvents.VILLAGER_WORK_FARMER,
                        ModVillagers.tradeSets()));
    }

    /** Fuerza la carga de la clase, y con ella el registro. */
    public static void load() {
    }
}
