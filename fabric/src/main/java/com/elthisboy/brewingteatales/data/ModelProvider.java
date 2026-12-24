package com.elthisboy.brewingteatales.data;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.blocks.CupBlock;
import com.elthisboy.brewingteatales.blocks.DrinkCupBlock;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.init.BlockInit;
import com.elthisboy.brewingteatales.init.ItemInit;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Map;
import java.util.Set;

/**
 * Modelos.
 *
 * Las tazas salen de tres modelos padre — vacia, con la bolsita puesta y
 * servida — asi que lo unico propio de cada bebida es su textura y el sprite de
 * su bolsita. Todo se genera desde el catalogo: agregar una bebida no pide
 * escribir ningun JSON.
 */
public class ModelProvider extends FabricModelProvider {

    private static final ResourceLocation CUP_EMPTY = BrewingTeaTales.id("block/cup_empty");
    private static final ResourceLocation CUP_BAG = BrewingTeaTales.id("block/cup_bag");
    private static final ResourceLocation CUP_INGREDIENT = BrewingTeaTales.id("block/cup_ingredient");
    private static final ResourceLocation CUP_MILK = BrewingTeaTales.id("block/cup_milk");

    // El vaso alto es otra forma, asi que repite la familia entera de modelos.
    // El unico que no tiene equivalente es el de la bolsita: en vaso alto no va
    // ninguna bebida que salga de un saquito.
    private static final ResourceLocation TALL_EMPTY = BrewingTeaTales.id("block/tall_glass_empty");
    private static final ResourceLocation TALL_LIQUID = BrewingTeaTales.id("block/tall_glass_liquid");
    private static final ResourceLocation TALL_FILLED = BrewingTeaTales.id("block/tall_glass_filled");
    private static final ResourceLocation TALL_INGREDIENT = BrewingTeaTales.id("block/tall_glass_ingredient");
    private static final ResourceLocation TALL_MILK = BrewingTeaTales.id("block/tall_glass_milk");

    /**
     * Ingredientes cuya textura no esta en {@code item/}.
     *
     * El arbusto seco es un bloque: su item hereda del modelo de bloque y no
     * tiene sprite propio, asi que hay que apuntar al de verdad.
     */
    private static final Map<ResourceLocation, ResourceLocation> STARTER_TEXTURES = Map.of(
            ResourceLocation.withDefaultNamespace("dead_bush"),
            ResourceLocation.withDefaultNamespace("block/dead_bush"));
    private static final ResourceLocation CUP_FILLED = BrewingTeaTales.id("block/cup_filled");

    public ModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        emptyCup(generators, BlockInit.MUG_BLOCK, "mug_block", CUP_EMPTY, CUP_FILLED, true);
        emptyCup(generators, BlockInit.GLASS_MUG_BLOCK, "glass_mug_block", CUP_EMPTY, CUP_FILLED, true);
        emptyCup(generators, BlockInit.TALL_GLASS_BLOCK, "tall_glass_block", TALL_EMPTY, TALL_LIQUID, false);

        for (DrinkDef drink : TeaCatalog.DRINKS) {
            drinkCup(generators, BlockInit.drinkBlock(drink), drink);
        }
        // tea_crop, tea_stand y kettle van a mano: son una planta y dos muebles.
    }

    /**
     * Una taza sin bebida todavia. Puede estar vacia, con agua, con leche o con
     * las dos: el orden en que se arma un te no importa.
     *
     * @param takesWater si acepta el agua de la tetera. El vaso alto no: es
     *                   para bebidas frias, asi que las dos combinaciones con
     *                   agua no ocurren nunca. {@code PropertyDispatch} las
     *                   pide igual, pero apuntarlas a los modelos sin agua
     *                   evita generar dos texturas que nadie va a ver.
     */
    private void emptyCup(BlockModelGenerators generators, Block block, String name,
                          ResourceLocation emptyParent, ResourceLocation filledParent, boolean takesWater) {
        ResourceLocation empty = cupModel(generators, name, emptyParent, texture(name), null);
        ResourceLocation milk = fill(generators, name, "milk", filledParent);
        ResourceLocation water = takesWater ? fill(generators, name, "water", filledParent) : empty;
        ResourceLocation both = takesWater ? fill(generators, name, "both", filledParent) : milk;

        generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block)
                .with(PropertyDispatch.properties(CupBlock.WATER, CupBlock.MILK)
                        .select(false, false, model(empty))
                        .select(true, false, model(water))
                        .select(false, true, model(milk))
                        .select(true, true, model(both)))
                .with(facing()));
    }

    /** La taza con algo adentro pero sin bebida: solo cambia la textura. */
    private ResourceLocation fill(BlockModelGenerators generators, String cup, String what,
                                  ResourceLocation parent) {
        String name = cup + "_" + what;
        return cupModel(generators, name, parent, texture(name), null);
    }

    /** Los tres momentos por los que pasa una bebida dentro de un recipiente. */
    private record CupModels(ResourceLocation waiting, ResourceLocation milk, ResourceLocation served) {
    }

    /**
     * Una taza con bebida: esperando, con la leche puesta o ya servida, en cada
     * recipiente. Que tenga hielo o endulzante no cambia como se ve.
     *
     * Cada bebida existe en un solo lado: las calientes en taza y vaso comun,
     * la fria en vaso alto. {@code CupBlock} no deja empezarlas en el otro, asi
     * que las combinaciones cruzadas no ocurren; {@code PropertyDispatch} las
     * exige igual, y apuntarlas a los modelos que si existen es lo que evita
     * generar una familia entera de modelos y texturas muertos.
     */
    private void drinkCup(BlockModelGenerators generators, Block block, DrinkDef drink) {
        // El ingrediente puede ser de vanilla (el chai latte usa dead bush), asi
        // que la textura conserva su propio namespace.
        ResourceLocation starter = BuiltInRegistries.ITEM.getKey(Brewing.starterItem(drink));
        ResourceLocation bagSprite = STARTER_TEXTURES.getOrDefault(starter, starter.withPrefix("item/"));

        CupModels ceramic;
        CupModels glass;
        CupModels tall;
        if (Brewing.isCold(drink)) {
            tall = tallModels(generators, drink, bagSprite);
            ceramic = tall;
            glass = tall;
        } else {
            ceramic = cupModels(generators, drink, bagSprite, "ceramic", "mug_block");
            glass = cupModels(generators, drink, bagSprite, "glass", "glass_mug_block");
            tall = glass;
        }

        generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block)
                .with(PropertyDispatch.properties(DrinkCupBlock.CUP, DrinkCupBlock.FILLED, DrinkCupBlock.MILK)
                        .select(Cup.CERAMIC, false, false, model(ceramic.waiting()))
                        .select(Cup.CERAMIC, false, true, model(ceramic.milk()))
                        .select(Cup.CERAMIC, true, false, model(ceramic.served()))
                        .select(Cup.CERAMIC, true, true, model(ceramic.served()))
                        .select(Cup.GLASS, false, false, model(glass.waiting()))
                        .select(Cup.GLASS, false, true, model(glass.milk()))
                        .select(Cup.GLASS, true, false, model(glass.served()))
                        .select(Cup.GLASS, true, true, model(glass.served()))
                        .select(Cup.TALL_GLASS, false, false, model(tall.waiting()))
                        .select(Cup.TALL_GLASS, false, true, model(tall.milk()))
                        .select(Cup.TALL_GLASS, true, false, model(tall.served()))
                        .select(Cup.TALL_GLASS, true, true, model(tall.served())))
                .with(facing()));
    }

    /**
     * Los modelos de una bebida caliente en una de las dos tazas comunes.
     *
     * @param cup    sufijo del modelo y de la textura servida ({@code ceramic} / {@code glass})
     * @param empty  textura del recipiente vacio, la que se ve mientras espera
     */
    private CupModels cupModels(BlockModelGenerators generators, DrinkDef drink, ResourceLocation bagSprite,
                                String cup, String empty) {
        // Solo las que arrancan con bolsita llevan la tirita colgando
        ResourceLocation parent = Brewing.hasBag(drink) ? CUP_BAG : CUP_INGREDIENT;

        ResourceLocation waiting = cupModel(generators, drink.id() + "_" + cup + "_bag", parent,
                texture(empty), bagSprite);
        ResourceLocation served = cupModel(generators, drink.id() + "_" + cup, CUP_FILLED,
                texture(drink.id() + "_" + cup), null);

        // Con leche cambia el dibujo: se ve la leche y el ingrediente flotando.
        // Las que no la llevan nunca llegan a ese estado, asi que se quedan en
        // el modelo de siempre.
        ResourceLocation milk = Brewing.needsMilk(drink)
                ? cupModel(generators, drink.id() + "_" + cup + "_milk", CUP_MILK, texture(empty), bagSprite)
                : waiting;
        return new CupModels(waiting, milk, served);
    }

    /** Lo mismo para una bebida fria, que solo existe en vaso alto. */
    private CupModels tallModels(BlockModelGenerators generators, DrinkDef drink, ResourceLocation bagSprite) {
        ResourceLocation waiting = cupModel(generators, drink.id() + "_tall_glass_bag", TALL_INGREDIENT,
                texture("tall_glass_block"), bagSprite);
        ResourceLocation served = cupModel(generators, drink.id() + "_tall_glass", TALL_FILLED,
                texture(drink.id() + "_tall_glass"), null);
        ResourceLocation milk = Brewing.needsMilk(drink)
                ? cupModel(generators, drink.id() + "_tall_glass_milk", TALL_MILK,
                        texture("tall_glass_block"), bagSprite)
                : waiting;
        return new CupModels(waiting, milk, served);
    }

    private static Variant model(ResourceLocation model) {
        return Variant.variant().with(VariantProperties.MODEL, model);
    }

    /** Escribe un modelo que hereda de un padre y solo le cambia las texturas. */
    private ResourceLocation cupModel(BlockModelGenerators generators, String name, ResourceLocation parent,
                                      String cupTexture, ResourceLocation bagTexture) {
        ResourceLocation model = BrewingTeaTales.id("block/" + name);
        generators.modelOutput.accept(model, () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", parent.toString());
            JsonObject textures = new JsonObject();
            textures.addProperty("cup", cupTexture);
            textures.addProperty("particle", cupTexture);
            if (bagTexture != null) {
                textures.addProperty("bag", bagTexture.toString());
            }
            json.add("textures", textures);
            return json;
        });
        return model;
    }

    private static String texture(String name) {
        return BrewingTeaTales.id("block/" + name).toString();
    }

    /** Gira el modelo segun hacia donde mira. Uno nuevo por taza: no se reusa. */
    private static PropertyDispatch facing() {
        return PropertyDispatch.property(BlockStateProperties.HORIZONTAL_FACING)
                .select(Direction.NORTH, Variant.variant())
                .select(Direction.EAST, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))
                .select(Direction.SOUTH, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
                .select(Direction.WEST, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270));
    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        // Las bebidas van aparte: llevan dos sprites y un override
        Set<Item> drinks = TeaCatalog.DRINKS.stream()
                .map(ItemInit::drink)
                .collect(java.util.stream.Collectors.toSet());

        for (Item item : ItemInit.all()) {
            if (HANDWRITTEN.contains(item) || drinks.contains(item) || ItemInit.teacups().contains(item)) {
                continue;
            }
            generators.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
        for (DrinkDef drink : TeaCatalog.DRINKS) {
            if (Brewing.isCold(drink)) {
                // El vaso alto no tiene recipiente alterno: la bebida fria se
                // sirve siempre ahi. Sin las dos tazas para elegir, el override
                // por custom_model_data no tiene a que apuntar.
                ResourceLocation only = BrewingTeaTales.id("item/" + drink.id());
                generators.output.accept(only, () -> flatItem(only));
                continue;
            }
            altCupModel(generators, drink);
        }
    }

    /**
     * El modelo alternativo de una bebida, para cuando se sirvio en la otra
     * taza. Se elige con {@code custom_model_data}, que es lo unico que 1.21.1
     * deja usar como predicado desde un componente.
     */
    private void altCupModel(ItemModelGenerators generators, DrinkDef drink) {
        ResourceLocation alt = BrewingTeaTales.id("item/" + drink.id() + "_alt");
        generators.output.accept(alt, () -> flatItem(alt));

        ResourceLocation base = BrewingTeaTales.id("item/" + drink.id());
        generators.output.accept(base, () -> {
            JsonObject json = flatItem(base);
            JsonObject predicate = new JsonObject();
            predicate.addProperty("custom_model_data", 1);
            JsonObject override = new JsonObject();
            override.add("predicate", predicate);
            override.addProperty("model", alt.toString());
            JsonArray overrides = new JsonArray();
            overrides.add(override);
            json.add("overrides", overrides);
            return json;
        });
    }

    private static JsonObject flatItem(ResourceLocation texture) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", "minecraft:item/generated");
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", texture.toString());
        json.add("textures", textures);
        return json;
    }

    /**
     * Los items cuyo modelo esta escrito a mano.
     *
     * Los muebles y las tres teteras, que se ven en 3D y heredan del modelo del
     * bloque. Todo lo demas — incluidas las tazas y las bebidas — se ve como su
     * sprite plano cuando esta en la mano o en el inventario.
     */
    private static final Set<Item> HANDWRITTEN = Set.of(
            ItemInit.TEA_STAND, ItemInit.TEA_HEARTH, ItemInit.INFUSION_TABLE, ItemInit.TEA_TRAY, ItemInit.KETTLE, ItemInit.KETTLE_WATER, ItemInit.KETTLE_HOT);
}
