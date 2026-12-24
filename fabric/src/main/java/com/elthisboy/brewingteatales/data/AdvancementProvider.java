package com.elthisboy.brewingteatales.data;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.FoodDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.init.BlockInit;
import com.elthisboy.brewingteatales.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Los logros del mod.
 *
 * Van encadenados siguiendo como se aprende a usarlo: primero la planta,
 * despues la primera taza, y de ahi se abren las tres ramas que tiene el mod
 * — probar todos los tes, los lattes, y encontrar al aldeano.
 */
public class AdvancementProvider extends FabricAdvancementProvider {

    public AdvancementProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> consumer) {

        AdvancementHolder root = Advancement.Builder.advancement()
                .display(
                        ItemInit.TEA_LEAVES,
                        title("root"), description("root"),
                        ResourceLocation.withDefaultNamespace("textures/gui/advancements/backgrounds/stone.png"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion("has_seed", has(ItemInit.TEA_SEED, ItemInit.TEA_LEAVES))
                .save(consumer, id("root"));

        AdvancementHolder harvest = child(consumer, root, ItemInit.TEA_LEAVES, "harvest",
                AdvancementType.TASK, has(ItemInit.TEA_LEAVES));

        AdvancementHolder bag = child(consumer, harvest, ItemInit.bagTea(), "first_bag",
                AdvancementType.TASK, has(ItemInit.bagTea()));

        AdvancementHolder brew = child(consumer, bag, ItemInit.drink(TeaCatalog.GREEN_TEA), "first_tea",
                AdvancementType.TASK, has(everyDrinkableTea()));

        // Rama larga: los once tes. Un criterio por te, y sin requirements
        // alternativos hay que cumplirlos todos.
        Advancement.Builder sommelierBuilder = Advancement.Builder.advancement()
                .parent(brew)
                .display(ItemInit.drink(TeaCatalog.GALAXY_TEA), title("sommelier"), description("sommelier"),
                        null, AdvancementType.CHALLENGE, true, true, false);
        for (DrinkDef tea : TeaCatalog.TEAS) {
            sommelierBuilder.addCriterion(tea.id(), has(ItemInit.drink(tea)));
        }
        AdvancementHolder sommelier = sommelierBuilder.save(consumer, id("sommelier"));

        // Rama de la leche
        child(consumer, brew, ItemInit.drink(TeaCatalog.MATCHA_LATTE), "latte",
                AdvancementType.TASK, has(ItemInit.drink(TeaCatalog.MATCHA_LATTE),
                        ItemInit.drink(TeaCatalog.CHAI_LATTE), ItemInit.drink(TeaCatalog.BOBA_TEA),
                        ItemInit.drink(TeaCatalog.MOCHA), ItemInit.drink(TeaCatalog.PUMPKIN_SPICE_LATTE)));

        // Rama del aldeano: la mesita y lo que solo el vende
        AdvancementHolder stand = child(consumer, brew, ItemInit.TEA_STAND, "tea_stand",
                AdvancementType.TASK, has(ItemInit.TEA_STAND));

        child(consumer, stand, ItemInit.COFFEE_BEANS, "coffee",
                AdvancementType.GOAL, has(ItemInit.drink(TeaCatalog.ICED_COFFEE), ItemInit.drink(TeaCatalog.COFFEE),
                        ItemInit.drink(TeaCatalog.MOCHA)));

        // Endulzar y las facturas: la mesa servida
        Advancement.Builder teaTime = Advancement.Builder.advancement()
                .parent(brew)
                .display(ItemInit.pastry(TeaCatalog.CROISSANT), title("tea_time"), description("tea_time"),
                        null, AdvancementType.GOAL, true, true, false);
        for (FoodDef pastry : TeaCatalog.PASTRIES) {
            teaTime.addCriterion(pastry.id(), has(ItemInit.pastry(pastry)));
        }
        teaTime.save(consumer, id("tea_time"));

        child(consumer, sommelier, BlockInit.drinkBlock(TeaCatalog.GREEN_TEA), "collector",
                AdvancementType.CHALLENGE, has(ItemInit.bag(TeaCatalog.GALAXY_TEA)));
    }

    // -------------------------------------------------------------------------

    private AdvancementHolder child(Consumer<AdvancementHolder> consumer, AdvancementHolder parent,
                                    ItemLike icon, String name, AdvancementType type,
                                    Criterion<InventoryChangeTrigger.TriggerInstance> criterion) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, title(name), description(name), null, type, true, true, false)
                .addCriterion("requirement", criterion)
                .save(consumer, id(name));
    }

    /** Tener cualquiera de estos items alcanza. */
    private static Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike... items) {
        // Un solo predicado con todos: pasados sueltos, vanilla los pide todos juntos
        return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items));
    }

    private static ItemLike[] everyDrinkableTea() {
        return TeaCatalog.TEAS.stream().map(ItemInit::drink).toArray(ItemLike[]::new);
    }

    private static Component title(String name) {
        return Component.translatable("advancements." + BrewingTeaTales.MOD_ID + "." + name + ".title");
    }

    private static Component description(String name) {
        return Component.translatable("advancements." + BrewingTeaTales.MOD_ID + "." + name + ".description");
    }

    private static String id(String name) {
        return BrewingTeaTales.id(name).toString();
    }
}
