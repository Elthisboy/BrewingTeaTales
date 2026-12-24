package com.elthisboy.brewingteatales.content;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Que se puede preparar en una taza y con que se empieza.
 *
 * Casi todo se deduce del catalogo por el nombre: la bolsita de un te se llama
 * {@code bag_<id>} y el te {@code <id>}. Las bebidas que no salen de una
 * bolsita — el boba, los lattes y el cafe — arrancan con su ingrediente
 * principal, y esas si estan listadas aca porque el nombre no alcanza.
 */
public final class Brewing {

    private Brewing() {
    }

    private static final String BAG_PREFIX = "bag_";

    /**
     * Bebidas que no tienen bolsita: con que ingrediente se empiezan y si
     * ademas piden leche antes de servir.
     */
    private static final Map<String, Starter> STARTERS = starters();

    private record Starter(String itemId, boolean needsMilk) {
    }

    private static Map<String, Starter> starters() {
        Map<String, Starter> map = new LinkedHashMap<>();
        map.put(TeaCatalog.BOBA_TEA.id(), new Starter("brewingteatales:tapioca_pearl", true));
        map.put(TeaCatalog.MATCHA_LATTE.id(), new Starter("brewingteatales:matcha_powder", true));
        // El chai latte usa el arbusto seco, como en su receta de siempre: la
        // bolsita comun quedo para el te comun.
        map.put(TeaCatalog.CHAI_LATTE.id(), new Starter("minecraft:dead_bush", true));
        map.put(TeaCatalog.ICED_COFFEE.id(), new Starter("brewingteatales:coffee_beans", true));
        map.put(TeaCatalog.COFFEE.id(), new Starter("brewingteatales:ground_coffee", false));
        map.put(TeaCatalog.MOCHA.id(), new Starter("minecraft:cocoa_beans", true));
        map.put(TeaCatalog.PUMPKIN_SPICE_LATTE.id(), new Starter("minecraft:pumpkin_pie", true));
        return Map.copyOf(map);
    }

    /**
     * La bebida que se empieza con este item, sea una bolsita o el ingrediente
     * de una bebida sin bolsita.
     */
    public static Optional<DrinkDef> fromStarter(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());

        // Primero las que no salen de bolsita: su ingrediente puede ser de
        // vanilla, asi que se compara el id entero.
        for (Map.Entry<String, Starter> entry : STARTERS.entrySet()) {
            if (entry.getValue().itemId().equals(id.toString())) {
                return byId(entry.getKey());
            }
        }

        if (!id.getNamespace().equals(BrewingTeaTales.MOD_ID) || !id.getPath().startsWith(BAG_PREFIX)) {
            return Optional.empty();
        }
        return byId(id.getPath().substring(BAG_PREFIX.length()));
    }

    /**
     * Si esta bebida arranca con una bolsita de verdad.
     *
     * Las que no — boba, lattes y cafe — empiezan con un ingrediente suelto, y
     * por eso su taza no dibuja la tirita colgando.
     */
    public static boolean hasBag(DrinkDef drink) {
        return !STARTERS.containsKey(drink.id());
    }

    /** Si esta bebida pide leche antes de que se le pueda servir el agua. */
    public static boolean needsMilk(DrinkDef drink) {
        Starter starter = STARTERS.get(drink.id());
        return starter != null && starter.needsMilk();
    }

    /**
     * Si esta bebida es fria: se arma en vaso alto y se termina con hielo en
     * vez de con el agua de la tetera.
     *
     * Sale del recipiente y no de una lista aparte, porque el vaso alto existe
     * justamente para eso: no hay bebida fria en taza ni caliente en vaso alto.
     */
    public static boolean isCold(DrinkDef drink) {
        return drink.cup() == Cup.TALL_GLASS;
    }

    /**
     * Si esta bebida se puede empezar en este recipiente.
     *
     * El vaso alto y las bebidas frias van juntos y de a pares: el cafe helado
     * no se puede empezar en una taza, y en el vaso alto no entra ningun te.
     * Sin esta guarda, un te empezado en vaso alto llegaria a
     * {@link #waterCup(Cup)} pidiendo un agua que no existe.
     */
    public static boolean canBrewIn(DrinkDef drink, Cup cup) {
        return isCold(drink) == (cup == Cup.TALL_GLASS);
    }

    /** El item con el que se empieza esta bebida, para devolverlo si se levanta a medias. */
    public static Item starterItem(DrinkDef drink) {
        Starter starter = STARTERS.get(drink.id());
        if (starter == null) {
            return item(drink.bagId());
        }
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(starter.itemId()));
    }

    /** El item de una bebida ya preparada. */
    public static Item drinkItem(DrinkDef drink) {
        return item(drink.id());
    }

    /** La tetera vacia, para devolverla cuando se termina el agua. */
    public static Item emptyKettle() {
        return item("kettle");
    }

    /** La tetera con agua fria. */
    public static Item waterKettle() {
        return item("kettle_water");
    }

    /** La tetera hirviendo, que es la que sirve el agua. */
    public static Item hotKettle() {
        return item("kettle_hot");
    }

    /**
     * El recipiente con agua que corresponde a cada taza.
     *
     * Va con switch exhaustivo y sin {@code default} a proposito: si algun dia
     * se agrega un recipiente, el compilador obliga a decidir que agua le toca
     * en vez de devolver la del vidrio por descarte.
     */
    public static Item waterCup(Cup cup) {
        return switch (cup) {
            case CERAMIC -> item("water_mug");
            case GLASS -> item("water_glass_mug");
            // El vaso alto es para bebidas frias: no se le echa agua de la
            // tetera, asi que no existe un water_tall_glass. Si esto llega a
            // tirar, el que fallo es el guardia de CupBlock, no esto.
            case TALL_GLASS -> throw new IllegalArgumentException(
                    "el vaso alto no lleva agua: " + cup);
        };
    }

    /** El recipiente vacio de un tipo de taza. */
    public static Item emptyCup(Cup cup) {
        return item(cup.emptyItemId());
    }

    /** La bebida del catalogo con este id. */
    public static Optional<DrinkDef> byId(String drinkId) {
        return TeaCatalog.DRINKS.stream().filter(drink -> drink.id().equals(drinkId)).findFirst();
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.get(BrewingTeaTales.id(path));
    }
}
