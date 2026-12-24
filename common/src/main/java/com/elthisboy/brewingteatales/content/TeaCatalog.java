package com.elthisboy.brewingteatales.content;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

import java.util.List;
import java.util.stream.Stream;

/**
 * La tabla de contenido del mod.
 *
 * Todo lo repetitivo se genera a partir de aca: el registro de items en los dos
 * loaders, las traducciones, los tags, los modelos y las recetas. Para agregar
 * un te nuevo alcanza con una fila mas y su textura.
 */
public final class TeaCatalog {

    private TeaCatalog() {
    }

    // -------------------------------------------------------------------------
    // Duraciones, en ticks. 20 ticks = 1 segundo.
    // -------------------------------------------------------------------------

    private static final int SHORT = 30 * 20;
    private static final int MEDIUM = 60 * 20;
    private static final int LONG = 120 * 20;

    // -------------------------------------------------------------------------
    // Perfiles de comida
    // -------------------------------------------------------------------------

    private static FoodProperties.Builder profile(int nutrition, float saturation) {
        return new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturation)
                .alwaysEdible();
    }

    private static FoodProperties build(FoodProperties.Builder builder, MobEffectInstance... effects) {
        for (MobEffectInstance effect : effects) {
            builder.effect(effect, 1.0F);
        }
        return builder.build();
    }

    /** Base de los tes: livianos, se toman en cualquier momento. */
    private static FoodProperties teaFood(MobEffectInstance... effects) {
        return build(profile(2, 0.1F), effects);
    }

    /** Base de las bebidas con leche: alimentan como una comida. */
    private static FoodProperties creamyFood(MobEffectInstance... effects) {
        return build(profile(4, 0.3F), effects);
    }

    /** Agua sola: no alimenta pero se puede tomar con el hambre llena. */
    public static final FoodProperties WATER = profile(0, 0.0F).build();

    /**
     * El vaso con agua. No esta en {@link #DRINKS} porque no se prepara ni se
     * apoya, pero es una bebida y le corresponde su linea de sabor.
     */
    public static final DrinkDef WATER_DRINK =
            new DrinkDef("water_glass_mug", "Glass of Water", "Vaso con agua", Cup.GLASS, WATER, false, false);

    // -------------------------------------------------------------------------
    // Tes
    // -------------------------------------------------------------------------

    /** Te con bolsita, servido en vaso de vidrio. El caso normal. */
    private static DrinkDef tea(String id, String name, String nameEs, FoodProperties food) {
        return new DrinkDef(id, name, nameEs, Cup.GLASS, food, true, true);
    }

    /** El te de todos los dias: no hace nada, solo es te. */
    public static final DrinkDef TEA = tea("tea", "Tea", "Té", teaFood());

    public static final DrinkDef GREEN_TEA = tea("green_tea", "Green Tea", "Té verde",
            teaFood(new MobEffectInstance(MobEffects.HEALTH_BOOST, LONG, 0)));

    public static final DrinkDef MATCHA_TEA = tea("matcha_tea", "Matcha Tea", "Té matcha",
            teaFood(new MobEffectInstance(MobEffects.REGENERATION, SHORT, 0)));

    public static final DrinkDef CHAI_TEA = tea("chai_tea", "Chai Tea", "Té chai",
            teaFood(new MobEffectInstance(MobEffects.DAMAGE_BOOST, MEDIUM, 0)));

    public static final DrinkDef EARL_GREY_TEA = tea("earl_grey_tea", "Earl Grey Tea", "Té Earl Grey",
            teaFood(new MobEffectInstance(MobEffects.NIGHT_VISION, LONG, 0)));

    public static final DrinkDef CHAMOMILE_TEA = tea("chamomile_tea", "Chamomile Tea", "Té de manzanilla",
            teaFood(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, LONG, 0)));

    public static final DrinkDef BLACK_TEA = tea("black_tea", "Black Tea", "Té negro",
            teaFood(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, LONG, 0)));

    public static final DrinkDef CINNAMON_TEA = tea("cinnamon_tea", "Cinnamon Tea", "Té de canela",
            teaFood(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MEDIUM, 0)));

    public static final DrinkDef HIBISCUS_FLOWER_TEA = tea("hibiscus_flower_tea", "Hibiscus Flower Tea", "Té de hibisco",
            teaFood(new MobEffectInstance(MobEffects.HEAL, 1, 0)));

    public static final DrinkDef BUTTERFLY_PEA_TEA = tea("butterfly_pea_tea", "Butterfly Pea Tea", "Té de flor de mariposa",
            teaFood(new MobEffectInstance(MobEffects.SLOW_FALLING, MEDIUM, 0)));

    public static final DrinkDef GALAXY_TEA = tea("galaxy_tea", "Galaxy Tea", "Té galaxia",
            teaFood(new MobEffectInstance(MobEffects.JUMP, LONG, 1),
                    new MobEffectInstance(MobEffects.DIG_SPEED, LONG, 0),
                    new MobEffectInstance(MobEffects.HEALTH_BOOST, LONG, 1)));

    public static final DrinkDef JASMINE_TEA = tea("jasmine_tea", "Jasmine Tea", "Té de jazmín",
            teaFood(new MobEffectInstance(MobEffects.LUCK, LONG, 0)));

    public static final DrinkDef MINT_TEA = tea("mint_tea", "Mint Tea", "Té de menta",
            teaFood(new MobEffectInstance(MobEffects.WATER_BREATHING, LONG, 0)));

    public static final DrinkDef ROOIBOS_TEA = tea("rooibos_tea", "Rooibos Tea", "Té rooibos",
            teaFood(new MobEffectInstance(MobEffects.ABSORPTION, LONG, 0)));

    public static final DrinkDef YERBA_MATE_TEA = tea("yerba_mate_tea", "Yerba Mate Tea", "Té de yerba mate",
            teaFood(new MobEffectInstance(MobEffects.DIG_SPEED, LONG, 0),
                    new MobEffectInstance(MobEffects.SATURATION, 1, 0)));

    public static final DrinkDef PUERH_TEA = tea("puerh_tea", "Pu-erh Tea", "Té pu-erh",
            teaFood(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, LONG, 0)));

    /** Boba: no sale de una bolsita, se arma con perlas de tapioca y leche. */
    public static final DrinkDef BOBA_TEA = new DrinkDef("boba_tea", "Boba Tea", "Té boba", Cup.GLASS,
            creamyFood(new MobEffectInstance(MobEffects.ABSORPTION, LONG, 1)), false, true);

    public static final List<DrinkDef> TEAS = List.of(
            TEA, GREEN_TEA, MATCHA_TEA, CHAI_TEA, EARL_GREY_TEA, CHAMOMILE_TEA, BLACK_TEA,
            CINNAMON_TEA, HIBISCUS_FLOWER_TEA, BUTTERFLY_PEA_TEA, GALAXY_TEA,
            JASMINE_TEA, MINT_TEA, ROOIBOS_TEA, YERBA_MATE_TEA, PUERH_TEA, BOBA_TEA);

    // -------------------------------------------------------------------------
    // Lattes: taza de ceramica, sin bolsita
    // -------------------------------------------------------------------------

    private static DrinkDef latte(String id, String name, String nameEs, FoodProperties food) {
        return new DrinkDef(id, name, nameEs, Cup.CERAMIC, food, false, true);
    }

    public static final DrinkDef MATCHA_LATTE = latte("matcha_latte", "Matcha Latte", "Latte de matcha",
            creamyFood(new MobEffectInstance(MobEffects.REGENERATION, SHORT, 0),
                    new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, LONG, 0)));

    public static final DrinkDef CHAI_LATTE = latte("chai_latte", "Chai Latte", "Latte de chai",
            creamyFood(new MobEffectInstance(MobEffects.DAMAGE_BOOST, LONG, 0),
                    new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MEDIUM, 0)));

    public static final DrinkDef MOCHA = latte("mocha", "Mocha", "Moca",
            creamyFood(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MEDIUM, 0),
                    new MobEffectInstance(MobEffects.ABSORPTION, LONG, 0)));

    public static final DrinkDef PUMPKIN_SPICE_LATTE = latte("pumpkin_spice_latte", "Pumpkin Spice Latte",
            "Latte de calabaza y especias",
            creamyFood(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, LONG, 0),
                    new MobEffectInstance(MobEffects.HEALTH_BOOST, LONG, 0)));

    public static final List<DrinkDef> LATTES = List.of(MATCHA_LATTE, CHAI_LATTE, MOCHA, PUMPKIN_SPICE_LATTE);

    // -------------------------------------------------------------------------
    // Cafe: el grano no se cultiva, lo vende el aldeano tea master
    // -------------------------------------------------------------------------

    /** La unica bebida fria: va en vaso alto y se termina con hielo, no con la tetera. */
    public static final DrinkDef ICED_COFFEE = new DrinkDef("iced_coffee", "Iced Coffee", "Café helado", Cup.TALL_GLASS,
            creamyFood(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MEDIUM, 1),
                    new MobEffectInstance(MobEffects.DIG_SPEED, MEDIUM, 0)), false, true);

    /** El cafe de la taza: granos molidos y agua hirviendo, sin leche. */
    public static final DrinkDef COFFEE = new DrinkDef("coffee", "Coffee", "Café", Cup.CERAMIC,
            teaFood(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, LONG, 0),
                    new MobEffectInstance(MobEffects.DIG_SPEED, MEDIUM, 0)), false, true);

    public static final List<DrinkDef> COFFEES = List.of(COFFEE, ICED_COFFEE);

    /** Todo lo que se toma: lo que recorren el registro y los modelos. */
    public static final List<DrinkDef> DRINKS =
            Stream.of(TEAS, LATTES, COFFEES).flatMap(List::stream).toList();

    /** La bebida con ese id. Falla fuerte: un id que no existe es un bug. */
    public static DrinkDef byId(String id) {
        return DRINKS.stream()
                .filter(drink -> drink.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no hay ninguna bebida con id " + id));
    }

    // -------------------------------------------------------------------------
    // Facturas
    // -------------------------------------------------------------------------

    private static final FoodProperties PASTRY = profile(4, 0.3F).build();

    public static final FoodDef CROISSANT = new FoodDef("croissant", "Croissant", "Cruasán", PASTRY);
    public static final FoodDef PIECE_OF_CAKE = new FoodDef("piece_of_cake", "Piece of Cake", "Porción de torta", PASTRY);
    public static final FoodDef DONUT = new FoodDef("donut", "Donut", "Rosquilla", PASTRY);
    public static final FoodDef BROWNIE = new FoodDef("brownie", "Brownie", "Brownie", PASTRY);

    public static final FoodDef SCONE = new FoodDef("scone", "Scone", "Scone", PASTRY);
    public static final FoodDef MACARON = new FoodDef("macaron", "Macaron", "Macarrón", PASTRY);
    public static final FoodDef BISCOTTI = new FoodDef("biscotti", "Biscotti", "Biscotti", PASTRY);

    public static final List<FoodDef> PASTRIES =
            List.of(CROISSANT, PIECE_OF_CAKE, DONUT, BROWNIE, SCONE, MACARON, BISCOTTI);
}
