package com.elthisboy.brewingteatales.data;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.FoodDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.init.BlockInit;
import com.elthisboy.brewingteatales.init.ItemInit;
import com.elthisboy.brewingteatales.items.Drinking;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/**
 * Traducciones.
 *
 * Los nombres de bebidas y facturas salen del catalogo, asi que agregar un te
 * lo traduce en todos los idiomas de una. Solo lo que no esta en el catalogo
 * — interfaz, logros, subtitulos — se escribe aca, una vez por idioma.
 */
public class LanguageProvider extends FabricLanguageProvider {

    /** De donde sale el nombre de cada cosa en este idioma. */
    private final Function<DrinkDef, String> drinkName;
    private final Function<DrinkDef, String> bagName;
    private final Function<FoodDef, String> pastryName;
    private final Map<String, String> lore;
    private final Map<String, String> extras;

    private LanguageProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries,
                             String locale,
                             Function<DrinkDef, String> drinkName,
                             Function<DrinkDef, String> bagName,
                             Function<FoodDef, String> pastryName,
                             Map<String, String> lore,
                             Map<String, String> extras) {
        super(output, locale, registries);
        this.drinkName = drinkName;
        this.bagName = bagName;
        this.pastryName = pastryName;
        this.lore = lore;
        this.extras = extras;
    }

    public static LanguageProvider english(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        return new LanguageProvider(output, registries, "en_us",
                DrinkDef::name, DrinkDef::bagName, FoodDef::name, LORE_EN, ENGLISH);
    }

    public static LanguageProvider spanish(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                           String locale, Map<String, String> overrides) {
        Map<String, String> extras = merge(SPANISH, overrides);
        return new LanguageProvider(output, registries, locale,
                drink -> extras.getOrDefault("name." + drink.id(), drink.nameEs()),
                drink -> extras.getOrDefault("bag." + drink.id(), drink.bagNameEs()),
                pastry -> extras.getOrDefault("name." + pastry.id(), pastry.nameEs()),
                LORE_ES, extras);
    }

    private static Map<String, String> merge(Map<String, String> base, Map<String, String> overrides) {
        return java.util.stream.Stream.concat(base.entrySet().stream(), overrides.entrySet().stream())
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> b,
                        java.util.LinkedHashMap::new));
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            builder.add(ItemInit.drink(drink), drinkName.apply(drink));
            builder.add(Drinking.loreKey(drink), lore.get(drink.id()));
            if (drink.hasBag()) {
                builder.add(ItemInit.bag(drink), bagName.apply(drink));
            }
            if (drink.placeable()) {
                builder.add(BlockInit.drinkBlock(drink), drinkName.apply(drink));
            }
        }
        builder.add(Drinking.loreKey(TeaCatalog.WATER_DRINK), lore.get(TeaCatalog.WATER_DRINK.id()));

        for (FoodDef pastry : TeaCatalog.PASTRIES) {
            builder.add(ItemInit.pastry(pastry), pastryName.apply(pastry));
        }

        // Las claves que empiezan con "name."/"bag." ya se usaron arriba
        extras.forEach((key, value) -> {
            if (!key.startsWith("name.") && !key.startsWith("bag.")) {
                builder.add(key, value);
            }
        });
    }

    // -------------------------------------------------------------------------

    private static String item(String path) {
        return "item." + BrewingTeaTales.MOD_ID + "." + path;
    }

    private static String block(String path) {
        return "block." + BrewingTeaTales.MOD_ID + "." + path;
    }

    private static String advancement(String name, String part) {
        return "advancements." + BrewingTeaTales.MOD_ID + "." + name + "." + part;
    }

    private static final Map<String, String> ENGLISH = Map.ofEntries(
            Map.entry(BrewingTeaTales.ITEM_GROUP_KEY, "Brewing Tea Tales"),

            Map.entry(item("glass_mug"), "Glass Mug"),
            Map.entry(item("water_glass_mug"), "Glass of Water"),
            Map.entry(item("water_mug"), "Mug of Water"),
            Map.entry(item("bag_empty"), "Empty Tea Bag"),
            Map.entry(item("tea_seed"), "Tea Seeds"),
            Map.entry(item("tea_leaves"), "Tea Leaves"),
            Map.entry(item("matcha_powder"), "Matcha Powder"),
            Map.entry(item("tapioca_pearl"), "Tapioca Pearls"),
            Map.entry(item("coffee_beans"), "Coffee Beans"),
            Map.entry(item("ground_coffee"), "Ground Coffee"),
            Map.entry(block("coffee_crop"), "Coffee Plant"),
            Map.entry(item("mug"), "Mug"),
            Map.entry(item("tall_glass"), "Tall Glass"),
            Map.entry(block("tall_glass_block"), "Tall Glass"),

            Map.entry(item("with_honey"), "Honeyed %s"),
            Map.entry(item("with_sugar"), "Sweetened %s"),

            Map.entry(block("mug_block"), "Mug"),
            Map.entry(block("glass_mug_block"), "Glass Mug"),
            Map.entry(block("tea_crop"), "Tea Crop"),
            Map.entry(block("tea_stand"), "Tea Stand"),
            Map.entry(block("tea_hearth"), "Tea Hearth"),
            Map.entry("book.brewingteatales.name", "The Tea Table Companion"),
            Map.entry("book.brewingteatales.landing", "Put the kettle on. Here is how to brew every cup, grow what goes in it and set the table."),
            Map.entry("block.brewingteatales.tea_tray", "Tea Tray"),
            Map.entry("block.brewingteatales.white_teacup", "White Teacup"),
            Map.entry("block.brewingteatales.orange_teacup", "Orange Teacup"),
            Map.entry("block.brewingteatales.magenta_teacup", "Magenta Teacup"),
            Map.entry("block.brewingteatales.light_blue_teacup", "Light Blue Teacup"),
            Map.entry("block.brewingteatales.yellow_teacup", "Yellow Teacup"),
            Map.entry("block.brewingteatales.lime_teacup", "Lime Teacup"),
            Map.entry("block.brewingteatales.pink_teacup", "Pink Teacup"),
            Map.entry("block.brewingteatales.gray_teacup", "Gray Teacup"),
            Map.entry("block.brewingteatales.light_gray_teacup", "Light Gray Teacup"),
            Map.entry("block.brewingteatales.cyan_teacup", "Cyan Teacup"),
            Map.entry("block.brewingteatales.purple_teacup", "Purple Teacup"),
            Map.entry("block.brewingteatales.blue_teacup", "Blue Teacup"),
            Map.entry("block.brewingteatales.brown_teacup", "Brown Teacup"),
            Map.entry("block.brewingteatales.green_teacup", "Green Teacup"),
            Map.entry("block.brewingteatales.red_teacup", "Red Teacup"),
            Map.entry("block.brewingteatales.black_teacup", "Black Teacup"),
            Map.entry("block.brewingteatales.infusion_table", "Infusion Table"),
            Map.entry("item.brewingteatales.steep_weak", "Weak %s"),
            Map.entry("item.brewingteatales.steep_perfect", "Perfect %s"),
            Map.entry("item.brewingteatales.steep_strong", "Over-Steeped %s"),
            Map.entry("message.brewingteatales.needs_hot_water", "Pour in boiling water from the kettle first"),
            Map.entry("message.brewingteatales.steeped_drink", "A steeped cup is for drinking, not for setting down"),
            Map.entry("jade.brewingteatales.infusion.empty", "Needs boiling water from the kettle"),
            Map.entry("jade.brewingteatales.infusion.water", "Hot water: %s/3. Add a tea bag"),
            Map.entry("jade.brewingteatales.infusion.weak", "%s: still weak (cups: %s)"),
            Map.entry("jade.brewingteatales.infusion.perfect", "%s: just right, serve it! (cups: %s)"),
            Map.entry("jade.brewingteatales.infusion.strong", "%s: over-steeped (cups: %s)"),
            Map.entry(block("kettle"), "Kettle"),
            Map.entry(item("kettle"), "Kettle"),
            Map.entry(item("kettle_water"), "Kettle of Water"),
            Map.entry(item("kettle_hot"), "Kettle of Boiling Water"),
            Map.entry(item("kettle.servings"), "%s of %s cups left"),
            Map.entry(item("kettle.lore"), "Right-click water to fill it."),
            Map.entry(item("kettle_water.lore"), "Set it on a lit tea hearth, or cook it in a furnace, smoker or campfire."),
            Map.entry(item("kettle_hot.lore"), "Pour it over a cup with a tea bag in it."),
            Map.entry("message.brewingteatales.needs_milk", "This one needs milk first"),
            Map.entry("message.brewingteatales.cold_only", "The tall glass is for cold drinks"),

            Map.entry("entity.minecraft.villager.tea_master", "Tea Master"),

            Map.entry("subtitles.brewingteatales.sip", "Sipping"),
            Map.entry("subtitles.brewingteatales.pour", "Tea poured"),

            // Jade. Las dos claves config.* no son decorativas: si falta
            // alguna, Jade tira AssertionError al cargar.
            Map.entry("config.jade.plugin_brewingteatales", "Brewing Tea Tales"),
            Map.entry("config.jade.plugin_brewingteatales.cup", "Cup Contents"),
            Map.entry("jade.brewingteatales.ready", "Ready to drink"),
            Map.entry("jade.brewingteatales.missing", "Still needs: %s"),
            Map.entry("jade.brewingteatales.needs.milk", "milk"),
            Map.entry("jade.brewingteatales.needs.ice", "ice"),
            Map.entry("jade.brewingteatales.needs.water", "boiling water"),
            Map.entry("jade.brewingteatales.holds.empty", "Empty"),
            Map.entry("jade.brewingteatales.holds.water", "Water"),
            Map.entry("jade.brewingteatales.holds.milk", "Milk"),
            Map.entry("jade.brewingteatales.holds.both", "Water and milk"),

            // JEI: los titulos de las dos categorias propias
            Map.entry("jei.brewingteatales.brewing", "Preparing a Cup"),
            Map.entry("jei.brewingteatales.sweetening", "Sweetening"),

            Map.entry(advancement("root", "title"), "Brewing Tea Tales"),
            Map.entry(advancement("root", "description"), "Get tea seeds and plant them"),
            Map.entry(advancement("harvest", "title"), "Fresh Leaves"),
            Map.entry(advancement("harvest", "description"), "Right-click a grown tea crop to pick its leaves"),
            Map.entry(advancement("first_bag", "title"), "In the Bag"),
            Map.entry(advancement("first_bag", "description"), "Fill a paper bag with tea leaves"),
            Map.entry(advancement("first_tea", "title"), "Tea Time"),
            Map.entry(advancement("first_tea", "description"), "Brew your first cup"),
            Map.entry(advancement("sommelier", "title"), "Tea Sommelier"),
            Map.entry(advancement("sommelier", "description"), "Brew every single tea"),
            Map.entry(advancement("latte", "title"), "With Milk, Please"),
            Map.entry(advancement("latte", "description"), "Make a latte or a boba tea"),
            Map.entry(advancement("tea_stand", "title"), "Open for Business"),
            Map.entry(advancement("tea_stand", "description"), "Build a tea stand and let a villager take the job"),
            Map.entry(advancement("coffee", "title"), "The Other Drink"),
            Map.entry(advancement("coffee", "description"), "Plant coffee beans and brew a cup of coffee"),
            Map.entry(advancement("tea_time", "title"), "The Whole Table"),
            Map.entry(advancement("tea_time", "description"), "Bake every pastry, from croissants to biscotti"),
            Map.entry(advancement("collector", "title"), "Written in the Stars"),
            Map.entry(advancement("collector", "description"), "Get a galaxy tea bag")
    );

    private static final Map<String, String> SPANISH = Map.ofEntries(
            Map.entry(BrewingTeaTales.ITEM_GROUP_KEY, "Brewing Tea Tales"),

            Map.entry(item("glass_mug"), "Vaso de vidrio"),
            Map.entry(item("water_glass_mug"), "Vaso con agua"),
            Map.entry(item("water_mug"), "Taza con agua"),
            Map.entry(item("mug"), "Taza"),
            Map.entry(item("tall_glass"), "Vaso alto"),
            Map.entry(block("tall_glass_block"), "Vaso alto"),
            Map.entry(item("bag_empty"), "Saquito vacío"),
            Map.entry(item("tea_seed"), "Semillas de té"),
            Map.entry(item("tea_leaves"), "Hojas de té"),
            Map.entry(item("matcha_powder"), "Matcha en polvo"),
            Map.entry(item("tapioca_pearl"), "Perlas de tapioca"),
            Map.entry(item("coffee_beans"), "Granos de café"),
            Map.entry(item("ground_coffee"), "Café molido"),
            Map.entry(block("coffee_crop"), "Cafeto"),

            Map.entry(item("with_honey"), "%s con miel"),
            Map.entry(item("with_sugar"), "%s endulzado"),

            Map.entry(block("mug_block"), "Taza"),
            Map.entry(block("glass_mug_block"), "Vaso de vidrio"),
            Map.entry(block("tea_crop"), "Planta de té"),
            Map.entry(block("tea_stand"), "Mesita de té"),
            Map.entry(block("tea_hearth"), "Fogón de té"),
            Map.entry("book.brewingteatales.name", "El compañero de la mesa de té"),
            Map.entry("book.brewingteatales.landing", "Poné la tetera. Acá está cómo preparar cada taza, plantar lo que lleva y armar la mesa."),
            Map.entry("block.brewingteatales.tea_tray", "Bandeja de té"),
            Map.entry("block.brewingteatales.white_teacup", "Taza de porcelana blanca"),
            Map.entry("block.brewingteatales.orange_teacup", "Taza de porcelana naranja"),
            Map.entry("block.brewingteatales.magenta_teacup", "Taza de porcelana magenta"),
            Map.entry("block.brewingteatales.light_blue_teacup", "Taza de porcelana celeste"),
            Map.entry("block.brewingteatales.yellow_teacup", "Taza de porcelana amarilla"),
            Map.entry("block.brewingteatales.lime_teacup", "Taza de porcelana lima"),
            Map.entry("block.brewingteatales.pink_teacup", "Taza de porcelana rosa"),
            Map.entry("block.brewingteatales.gray_teacup", "Taza de porcelana gris"),
            Map.entry("block.brewingteatales.light_gray_teacup", "Taza de porcelana gris claro"),
            Map.entry("block.brewingteatales.cyan_teacup", "Taza de porcelana cian"),
            Map.entry("block.brewingteatales.purple_teacup", "Taza de porcelana violeta"),
            Map.entry("block.brewingteatales.blue_teacup", "Taza de porcelana azul"),
            Map.entry("block.brewingteatales.brown_teacup", "Taza de porcelana marrón"),
            Map.entry("block.brewingteatales.green_teacup", "Taza de porcelana verde"),
            Map.entry("block.brewingteatales.red_teacup", "Taza de porcelana roja"),
            Map.entry("block.brewingteatales.black_teacup", "Taza de porcelana negra"),
            Map.entry("block.brewingteatales.infusion_table", "Mesa de infusión"),
            Map.entry("item.brewingteatales.steep_weak", "%s (flojo)"),
            Map.entry("item.brewingteatales.steep_perfect", "%s (en su punto)"),
            Map.entry("item.brewingteatales.steep_strong", "%s (pasado)"),
            Map.entry("message.brewingteatales.needs_hot_water", "Primero va el agua hirviendo de la tetera"),
            Map.entry("message.brewingteatales.steeped_drink", "Una taza infusionada es para tomar, no para apoyar"),
            Map.entry("jade.brewingteatales.infusion.empty", "Le falta agua hirviendo de la tetera"),
            Map.entry("jade.brewingteatales.infusion.water", "Agua caliente: %s/3. Ponele un saquito"),
            Map.entry("jade.brewingteatales.infusion.weak", "%s: todavía flojo (tazas: %s)"),
            Map.entry("jade.brewingteatales.infusion.perfect", "%s: en su punto, ¡a servir! (tazas: %s)"),
            Map.entry("jade.brewingteatales.infusion.strong", "%s: pasado (tazas: %s)"),
            Map.entry(block("kettle"), "Tetera"),
            Map.entry(item("kettle"), "Tetera"),
            Map.entry(item("kettle_water"), "Tetera con agua"),
            Map.entry(item("kettle_hot"), "Tetera con agua hirviendo"),
            Map.entry(item("kettle.servings"), "Le quedan %s de %s tazas"),
            Map.entry(item("kettle.lore"), "Click derecho en agua para llenarla."),
            Map.entry(item("kettle_water.lore"), "Ponela sobre un fogón prendido, o cocinala en un horno, ahumador o fogata."),
            Map.entry(item("kettle_hot.lore"), "Servila sobre una taza con una bolsita adentro."),
            Map.entry("message.brewingteatales.needs_milk", "Esta lleva leche primero"),
            Map.entry("message.brewingteatales.cold_only", "El vaso alto es para bebidas frías"),

            Map.entry("entity.minecraft.villager.tea_master", "Maestro del té"),

            Map.entry("subtitles.brewingteatales.sip", "Sorbo"),
            Map.entry("subtitles.brewingteatales.pour", "Té servido"),

            // Jade. Las dos claves config.* no son decorativas: si falta
            // alguna, Jade tira AssertionError al cargar.
            Map.entry("config.jade.plugin_brewingteatales", "Brewing Tea Tales"),
            Map.entry("config.jade.plugin_brewingteatales.cup", "Contenido de la taza"),
            Map.entry("jade.brewingteatales.ready", "Lista para tomar"),
            Map.entry("jade.brewingteatales.missing", "Le falta: %s"),
            Map.entry("jade.brewingteatales.needs.milk", "leche"),
            Map.entry("jade.brewingteatales.needs.ice", "hielo"),
            Map.entry("jade.brewingteatales.needs.water", "agua hirviendo"),
            Map.entry("jade.brewingteatales.holds.empty", "Vacía"),
            Map.entry("jade.brewingteatales.holds.water", "Agua"),
            Map.entry("jade.brewingteatales.holds.milk", "Leche"),
            Map.entry("jade.brewingteatales.holds.both", "Agua y leche"),

            // JEI: los titulos de las dos categorias propias
            Map.entry("jei.brewingteatales.brewing", "Preparar una taza"),
            Map.entry("jei.brewingteatales.sweetening", "Endulzar"),

            Map.entry(advancement("root", "title"), "Brewing Tea Tales"),
            Map.entry(advancement("root", "description"), "Conseguí semillas de té y plantalas"),
            Map.entry(advancement("harvest", "title"), "Hojas frescas"),
            Map.entry(advancement("harvest", "description"), "Click derecho a una planta madura para juntar sus hojas"),
            Map.entry(advancement("first_bag", "title"), "Al saquito"),
            Map.entry(advancement("first_bag", "description"), "Llená un saquito de papel con hojas de té"),
            Map.entry(advancement("first_tea", "title"), "La hora del té"),
            Map.entry(advancement("first_tea", "description"), "Preparate la primera taza"),
            Map.entry(advancement("sommelier", "title"), "Sommelier de té"),
            Map.entry(advancement("sommelier", "description"), "Prepará todos los tés que hay"),
            Map.entry(advancement("latte", "title"), "Con leche, por favor"),
            Map.entry(advancement("latte", "description"), "Hacé un latte o un té boba"),
            Map.entry(advancement("tea_stand", "title"), "Abrimos"),
            Map.entry(advancement("tea_stand", "description"), "Armá una mesita de té y dejá que un aldeano la tome"),
            Map.entry(advancement("coffee", "title"), "La otra bebida"),
            Map.entry(advancement("coffee", "description"), "Plantá granos de café y prepará una taza"),
            Map.entry(advancement("tea_time", "title"), "La mesa servida"),
            Map.entry(advancement("tea_time", "description"), "Horneá todas las facturas"),
            Map.entry(advancement("collector", "title"), "Escrito en las estrellas"),
            Map.entry(advancement("collector", "description"), "Conseguí un saquito de té galaxia")
    );

    /**
     * La linea de sabor de cada bebida. Es lo que la diferencia de las demas
     * cuando el efecto solo no alcanza para contar de que se trata.
     */
    private static final Map<String, String> LORE_EN = Map.ofEntries(
            Map.entry("water_glass_mug", "Just water. Everything starts here."),
            Map.entry("tea", "Just tea. Strong, dark, and honest."),
            Map.entry("green_tea", "Light and grassy. The everyday cup."),
            Map.entry("matcha_tea", "Stone-ground leaf. Bright and bracing."),
            Map.entry("chai_tea", "Black tea and warm spice."),
            Map.entry("earl_grey_tea", "Bergamot. Smells like a rainy afternoon."),
            Map.entry("chamomile_tea", "Flowers steeped slow. Nothing hurries here."),
            Map.entry("black_tea", "Strong enough to stand a spoon in."),
            Map.entry("cinnamon_tea", "Sweet heat, all the way down."),
            Map.entry("hibiscus_flower_tea", "Tart and red as a sunset."),
            Map.entry("butterfly_pea_tea", "Blue, until you add lemon."),
            Map.entry("galaxy_tea", "Somebody stirred the night sky into it."),
            Map.entry("boba_tea", "Chewy pearls at the bottom. Use a wide straw."),
            Map.entry("matcha_latte", "Half milk, half meadow."),
            Map.entry("chai_latte", "Spice and steam in a ceramic mug."),
            Map.entry("iced_coffee", "Not tea. Nobody has to know."),
            Map.entry("jasmine_tea", "Floral and lucky. Smells like a garden at dusk."),
            Map.entry("mint_tea", "Cool and clean. Breathe in, breathe out."),
            Map.entry("rooibos_tea", "Red bush, no bitterness. Sweet and earthy."),
            Map.entry("yerba_mate_tea", "Shared in circles. Wakes you up gently."),
            Map.entry("puerh_tea", "Aged, earthy and deep. Gets better with time."),
            Map.entry("coffee", "Black, hot and honest. The morning, in a mug."),
            Map.entry("mocha", "Cocoa, coffee and milk. Dessert disguised as breakfast."),
            Map.entry("pumpkin_spice_latte", "Autumn, poured into a mug.")
    );

    private static final Map<String, String> LORE_ES = Map.ofEntries(
            Map.entry("water_glass_mug", "Agua nomás. Todo empieza acá."),
            Map.entry("tea", "Té nomás. Cargado, oscuro y sin vueltas."),
            Map.entry("green_tea", "Liviano y herbal. La taza de todos los días."),
            Map.entry("matcha_tea", "Hoja molida en piedra. Intenso y despierto."),
            Map.entry("chai_tea", "Té negro con especias tibias."),
            Map.entry("earl_grey_tea", "Bergamota. Huele a tarde de lluvia."),
            Map.entry("chamomile_tea", "Flores en reposo. Acá no se apura nadie."),
            Map.entry("black_tea", "Tan cargado que la cuchara queda parada."),
            Map.entry("cinnamon_tea", "Dulce y con calorcito hasta el final."),
            Map.entry("hibiscus_flower_tea", "Ácido y rojo como un atardecer."),
            Map.entry("butterfly_pea_tea", "Azul, hasta que le ponés limón."),
            Map.entry("galaxy_tea", "Alguien le revolvió el cielo nocturno adentro."),
            Map.entry("boba_tea", "Perlas masticables en el fondo. Pedí pajita ancha."),
            Map.entry("matcha_latte", "Mitad leche, mitad pradera."),
            Map.entry("chai_latte", "Especias y vapor en taza de cerámica."),
            Map.entry("iced_coffee", "No es té. No hace falta que nadie se entere."),
            Map.entry("jasmine_tea", "Floral y con suerte. Huele a jardín al atardecer."),
            Map.entry("mint_tea", "Fresco y limpio. Inhalá, exhalá."),
            Map.entry("rooibos_tea", "Arbusto rojo, sin amargor. Dulce y terroso."),
            Map.entry("yerba_mate_tea", "Se comparte en ronda. Despierta de a poco."),
            Map.entry("puerh_tea", "Añejo, terroso y profundo. Mejora con el tiempo."),
            Map.entry("coffee", "Negro, caliente y sin vueltas. La mañana en una taza."),
            Map.entry("mocha", "Cacao, café y leche. Postre disfrazado de desayuno."),
            Map.entry("pumpkin_spice_latte", "El otoño, servido en una taza.")
    );

    /** Lo que se dice distinto de este lado del charco. */
    public static final Map<String, String> RIOPLATENSE = Map.of(
            "name.croissant", "Medialuna",
            "name.donut", "Dona",
            "name.piece_of_cake", "Porción de torta",
            item("tapioca_pearl"), "Perlas de tapioca"
    );

    public static final Map<String, String> NEUTRAL = Map.of();
}
