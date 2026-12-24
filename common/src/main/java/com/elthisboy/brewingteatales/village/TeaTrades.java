package com.elthisboy.brewingteatales.village;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;

import java.util.List;

/**
 * Los trueques del aldeano tea master y del wandering trader.
 *
 * La tabla esta aca, en common, para que los dos loaders vendan lo mismo al
 * mismo precio: los items se buscan en el registro por su path, asi que no hace
 * falta que common conozca el registro de ningun loader.
 */
public final class TeaTrades {

    private TeaTrades() {
    }

    /** Un item del mod, buscado por su path. */
    private static Item item(String path) {
        return BuiltInRegistries.ITEM.getValue(BrewingTeaTales.id(path));
    }

    /** Las cinco tandas del tea master, una por nivel de oficio. */
    public static Int2ObjectMap<VillagerTrades.ItemListing[]> teaMaster() {
        Int2ObjectMap<VillagerTrades.ItemListing[]> byLevel = new Int2ObjectOpenHashMap<>();

        // Novato: compra la cosecha, vende semillas
        byLevel.put(1, new VillagerTrades.ItemListing[]{
                buy(item("tea_leaves"), 16, 1, 16, 2),
                sell(item("tea_seed"), 4, 1, 16, 1)
        });

        // Aprendiz: el papel de las bolsitas y el grano de cafe
        byLevel.put(2, new VillagerTrades.ItemListing[]{
                buy(item("matcha_powder"), 8, 1, 12, 5),
                sell(item("bag_empty"), 4, 1, 12, 5),
                sell(item("coffee_beans"), 2, 1, 12, 5)
        });

        // Oficial: los recipientes hechos
        byLevel.put(3, new VillagerTrades.ItemListing[]{
                buy(item("tapioca_pearl"), 8, 1, 12, 10),
                sell(item("glass_mug"), 2, 1, 12, 10),
                sell(item("mug"), 2, 1, 12, 10),
                sell(item(TeaCatalog.MINT_TEA.bagId()), 1, 2, 12, 10),
                sell(item(TeaCatalog.YERBA_MATE_TEA.bagId()), 1, 2, 12, 10),
                sell(item(TeaCatalog.SCONE.id()), 3, 1, 12, 10)
        });

        // Expert: las bolsitas que no se consiguen con flores comunes
        byLevel.put(4, new VillagerTrades.ItemListing[]{
                sell(item(TeaCatalog.CHAI_TEA.bagId()), 1, 3, 8, 15),
                sell(item(TeaCatalog.EARL_GREY_TEA.bagId()), 1, 4, 8, 15),
                sell(item(TeaCatalog.JASMINE_TEA.bagId()), 1, 3, 8, 15),
                sell(item(TeaCatalog.ROOIBOS_TEA.bagId()), 1, 3, 8, 15),
                sell(item(TeaCatalog.PUERH_TEA.bagId()), 1, 4, 8, 15)
        });

        // Maestro: la unica forma de conseguir esto sin ir al End
        byLevel.put(5, new VillagerTrades.ItemListing[]{
                sell(item(TeaCatalog.GALAXY_TEA.bagId()), 1, 18, 3, 30)
        });

        return byLevel;
    }

    /** Lo que lleva el wandering trader, para que el te no dependa de encontrar una aldea. */
    public static List<VillagerTrades.ItemListing> wanderingTrader() {
        return List.of(
                sell(item("tea_seed"), 2, 1, 6, 1),
                sell(item("coffee_beans"), 1, 3, 4, 1),
                sell(item(TeaCatalog.JASMINE_TEA.bagId()), 1, 4, 3, 1),
                sell(item(TeaCatalog.PUERH_TEA.bagId()), 1, 5, 3, 1),
                sell(item(TeaCatalog.MACARON.id()), 4, 2, 6, 1),
                sell(item("ground_coffee"), 2, 2, 5, 1)
        );
    }

    // -------------------------------------------------------------------------

    /** El aldeano paga esmeraldas por lo que le llevan. */
    private static VillagerTrades.ItemListing buy(ItemLike wanted, int count, int emeralds, int maxUses, int xp) {
        return new BuyForEmeralds(wanted, count, emeralds, maxUses, xp);
    }

    /** El aldeano entrega algo a cambio de esmeraldas. */
    private static VillagerTrades.ItemListing sell(ItemLike offered, int count, int emeralds, int maxUses, int xp) {
        return new SellForEmeralds(offered, count, emeralds, maxUses, xp);
    }

    private record BuyForEmeralds(ItemLike wanted, int count, int emeralds, int maxUses, int xp)
            implements VillagerTrades.ItemListing {

        @Override
        public MerchantOffer getOffer(net.minecraft.server.level.ServerLevel level, Entity trader, RandomSource random) {
            return new MerchantOffer(new ItemCost(wanted, count),
                    new ItemStack(Items.EMERALD, emeralds), maxUses, xp, 0.05F);
        }
    }

    private record SellForEmeralds(ItemLike offered, int count, int emeralds, int maxUses, int xp)
            implements VillagerTrades.ItemListing {

        @Override
        public MerchantOffer getOffer(net.minecraft.server.level.ServerLevel level, Entity trader, RandomSource random) {
            return new MerchantOffer(new ItemCost(Items.EMERALD, emeralds),
                    new ItemStack(offered, count), maxUses, xp, 0.05F);
        }
    }
}
