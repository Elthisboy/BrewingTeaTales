package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.Sweetener;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.items.Drinking;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Las dos cosas que el libro de recetas no puede mostrar solo.
 *
 * Preparar una bebida ya no es una receta de mesa — es apoyar la taza, poner la
 * bolsita y servir — y endulzar es una {@code CustomRecipe}, que nunca aparece
 * en JEI sin un plugin. Las dos se arman aca **desde el catalogo**, no a mano:
 * si se agrega una bebida, aparece sola.
 *
 * Es codigo de common y no del plugin porque no depende de JEI: son listas de
 * {@link ItemStack}. Lo unico que JEI hace con esto es dibujarlo.
 */
public final class CupRecipes {

    private CupRecipes() {
    }

    /**
     * Los pasos de una bebida, en el orden en que el jugador los hace.
     *
     * @param milk     vacio si esta bebida no lleva leche
     * @param finisher lo que la termina: la tetera hirviendo, o el hielo si es fria
     */
    public record Brew(DrinkDef drink, ItemStack cup, ItemStack starter, ItemStack milk,
                       ItemStack finisher, ItemStack result) {
    }

    /**
     * Endulzar: cualquier bebida mas miel o azucar.
     *
     * Las dos listas van parejas y en el mismo orden, asi JEI las cicla juntas
     * y lo que se ve arriba siempre se corresponde con lo de abajo.
     */
    public record Sweetening(ItemStack sweetener, List<ItemStack> drinks, List<ItemStack> results) {
    }

    /** Una preparacion por bebida del catalogo. */
    public static List<Brew> brews() {
        List<Brew> brews = new ArrayList<>();
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            boolean cold = Brewing.isCold(drink);
            brews.add(new Brew(
                    drink,
                    new ItemStack(Brewing.emptyCup(drink.cup())),
                    new ItemStack(Brewing.starterItem(drink)),
                    Brewing.needsMilk(drink) ? new ItemStack(Items.MILK_BUCKET) : ItemStack.EMPTY,
                    new ItemStack(cold ? Items.ICE : Brewing.hotKettle()),
                    new ItemStack(Brewing.drinkItem(drink))));
        }
        return List.copyOf(brews);
    }

    /** Una entrada por endulzante, con todas las bebidas adentro. */
    public static List<Sweetening> sweetenings() {
        List<Sweetening> all = new ArrayList<>();
        for (Sweetener sweetener : Sweetener.values()) {
            if (!sweetener.isSome()) {
                continue;
            }
            List<ItemStack> drinks = new ArrayList<>();
            List<ItemStack> results = new ArrayList<>();
            for (DrinkDef drink : TeaCatalog.DRINKS) {
                drinks.add(new ItemStack(Brewing.drinkItem(drink)));
                // El resultado sale del mismo codigo que corre en la partida,
                // asi que el tooltip muestra los efectos ya cambiados.
                results.add(Drinking.sweeten(new ItemStack(Brewing.drinkItem(drink)), sweetener));
            }
            all.add(new Sweetening(new ItemStack(item(sweetener)), List.copyOf(drinks), List.copyOf(results)));
        }
        return List.copyOf(all);
    }

    /** Con que se endulza. La miel va en frasco y vuelve la botella vacia. */
    private static net.minecraft.world.item.Item item(Sweetener sweetener) {
        return sweetener == Sweetener.HONEY ? Items.HONEY_BOTTLE : Items.SUGAR;
    }
}
