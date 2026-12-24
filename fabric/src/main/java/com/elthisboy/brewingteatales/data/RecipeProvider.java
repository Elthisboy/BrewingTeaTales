package com.elthisboy.brewingteatales.data;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.init.ItemInit;
import com.elthisboy.brewingteatales.recipe.SweetenRecipe;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

/**
 * Recetas.
 *
 * Aca solo hay lo que de verdad se arma en una mesa: las bolsitas, los
 * recipientes, las facturas, los muebles y el hervido de la tetera.
 *
 * **Las bebidas no estan.** Prepararlas es fisico — taza puesta, bolsita,
 * servir — y meter ademas un atajo en la mesa saltearia todo el sistema de la
 * tetera. Los pasos se los muestra al jugador la categoria propia de JEI, que
 * los saca del catalogo (ver {@code compat/BrewCategory}).
 *
 * La receta de bolsita se repite once veces, asi que sale de {@link #bag} y
 * cada te ocupa una linea en vez de veinte.
 */
public class RecipeProvider extends FabricRecipeProvider {

    public RecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void buildRecipes(RecipeOutput out) {
        containers(out);
        farming(out);

        // Cada bolsita: la base mas lo que le da el sabor
        bag(out, TeaCatalog.GREEN_TEA, ItemInit.bagTea(), Items.SHORT_GRASS);
        bag(out, TeaCatalog.CHAMOMILE_TEA, ItemInit.bagTea(), Items.OXEYE_DAISY);
        bag(out, TeaCatalog.BUTTERFLY_PEA_TEA, ItemInit.bagTea(), Items.ALLIUM);
        bag(out, TeaCatalog.HIBISCUS_FLOWER_TEA, ItemInit.bagTea(), Items.POPPY);
        bag(out, TeaCatalog.CHAI_TEA, ItemInit.bagTea(), Items.DEAD_BUSH);
        bag(out, TeaCatalog.BLACK_TEA, ItemInit.bagTea(), Items.BLACK_DYE);
        bag(out, TeaCatalog.CINNAMON_TEA, ItemInit.bagTea(), Items.BROWN_DYE);
        bag(out, TeaCatalog.MATCHA_TEA, ItemInit.bagTea(), ItemInit.MATCHA_POWDER);
        // El galaxia pide algo del End: es el te premium del mod
        bag(out, TeaCatalog.GALAXY_TEA, ItemInit.bagTea(), Items.CHORUS_FRUIT, Items.ENDER_PEARL, Items.LAPIS_LAZULI);
        bag(out, TeaCatalog.JASMINE_TEA, ItemInit.bagTea(), Items.LILY_OF_THE_VALLEY);
        bag(out, TeaCatalog.MINT_TEA, ItemInit.bagTea(), Items.FERN);
        bag(out, TeaCatalog.ROOIBOS_TEA, ItemInit.bagTea(), Items.RED_DYE);
        bag(out, TeaCatalog.YERBA_MATE_TEA, ItemInit.bagTea(), Items.LIME_DYE);
        bag(out, TeaCatalog.PUERH_TEA, ItemInit.bag(TeaCatalog.BLACK_TEA), Items.BROWN_MUSHROOM);
        // El Earl Grey se hace sobre el te negro, no sobre el te base
        bag(out, TeaCatalog.EARL_GREY_TEA, ItemInit.bag(TeaCatalog.BLACK_TEA), Items.GRAY_DYE);

        // Ninguna bebida se arma en la mesa de trabajo. Se apoya la taza, se le
        // pone la bolsita o el ingrediente y se sirve: la mesa se saltearia todo
        // el sistema de la tetera, que es de lo que se trata el mod.
        //
        // Como eso deja de ser una receta, tampoco aparece solo en el libro ni
        // en JEI: los pasos los muestra la categoria propia que arma
        // `compat/BrewCategory` desde el catalogo.

        pastries(out);
        furniture(out);
        boiling(out);

        // Endulzar con miel o azucar. Es una receta especial porque el
        // resultado depende de que bebida se puso, no de una tabla fija.
        SpecialRecipeBuilder.special(SweetenRecipe::new)
                .save(out, BrewingTeaTales.id("sweeten").toString());
    }

    // -------------------------------------------------------------------------
    // Recetas repetidas
    // -------------------------------------------------------------------------

    /** Bolsita de un te: una bolsita base mas los ingredientes que le dan sabor. */
    private void bag(RecipeOutput out, DrinkDef tea, ItemLike base, ItemLike... flavour) {
        ItemLike[] inputs = new ItemLike[flavour.length + 1];
        inputs[0] = base;
        System.arraycopy(flavour, 0, inputs, 1, flavour.length);
        shapeless(out, ItemInit.bag(tea), 1, inputs);
    }

    // -------------------------------------------------------------------------
    // Recipientes y cultivo
    // -------------------------------------------------------------------------

    private void containers(RecipeOutput out) {
        cupShape(out, ItemInit.MUG, Items.QUARTZ);
        cupShape(out, ItemInit.GLASS_MUG, Items.GLASS_PANE);

        // El vaso alto: la misma idea que el vaso comun pero sin el hueco del
        // asa, asi que sale mas caro y da lo mismo.
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ItemInit.TALL_GLASS, 2)
                .define('#', Items.GLASS_PANE)
                .pattern("# #")
                .pattern("# #")
                .pattern("###")
                .unlockedBy(getHasName(Items.GLASS_PANE), has(Items.GLASS_PANE))
                .save(out);

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ItemInit.BAG_EMPTY, 3)
                .define('P', Items.PAPER)
                .define('S', Items.STRING)
                .pattern("  S")
                .pattern("PP ")
                .pattern("PP ")
                .unlockedBy(getHasName(Items.PAPER), has(Items.PAPER))
                .save(out);

        shapeless(out, ItemInit.bagTea(), 1, ItemInit.BAG_EMPTY, ItemInit.TEA_LEAVES);
    }

    /** Las dos tazas se arman con la misma forma, cambia el material. */
    private void cupShape(RecipeOutput out, ItemLike result, ItemLike material) {
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, result, 2)
                .define('#', material)
                .pattern("# #")
                .pattern("# #")
                .pattern(" # ")
                .unlockedBy(getHasName(material), has(material))
                .save(out);
    }

    private void farming(RecipeOutput out) {
        shapeless(out, ItemInit.TEA_SEED, 2, Items.WHEAT_SEEDS, Items.WHEAT_SEEDS);
        shapeless(out, ItemInit.MATCHA_POWDER, 1, Items.SHORT_GRASS, Items.SHORT_GRASS);
        shapeless(out, ItemInit.TAPIOCA_PEARL, 3, Items.WHEAT, Items.BLACK_DYE);
        // Moler los granos: la base del cafe de taza
        shapeless(out, ItemInit.GROUND_COFFEE, 1, ItemInit.COFFEE_BEANS, ItemInit.COFFEE_BEANS);
    }

    // -------------------------------------------------------------------------
    // Facturas
    // -------------------------------------------------------------------------

    private void pastries(RecipeOutput out) {
        shapeless(out, ItemInit.pastry(TeaCatalog.BROWNIE), 3,
                Items.WHEAT, Items.SUGAR, Items.EGG, Items.COCOA_BEANS);

        shapeless(out, ItemInit.pastry(TeaCatalog.PIECE_OF_CAKE), 6, Items.CAKE);

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ItemInit.pastry(TeaCatalog.DONUT), 6)
                .define('E', Items.EGG)
                .define('M', Items.MILK_BUCKET)
                .define('W', Items.WHEAT)
                .define('S', Items.SUGAR)
                .define('P', Items.PINK_DYE)
                .pattern("EWP")
                .pattern("W W")
                .pattern("SWM")
                .unlockedBy(getHasName(Items.SUGAR), has(Items.SUGAR))
                .save(out);

        shapeless(out, ItemInit.pastry(TeaCatalog.SCONE), 3,
                Items.WHEAT, Items.WHEAT, Items.SUGAR, Items.SWEET_BERRIES);
        shapeless(out, ItemInit.pastry(TeaCatalog.MACARON), 4,
                Items.SUGAR, Items.EGG, Items.PINK_DYE);
        shapeless(out, ItemInit.pastry(TeaCatalog.BISCOTTI), 3,
                Items.WHEAT, Items.SUGAR, Items.EGG, ItemInit.COFFEE_BEANS);

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ItemInit.pastry(TeaCatalog.CROISSANT), 2)
                .define('W', Items.WHEAT)
                .define('S', Items.SUGAR)
                .pattern(" W ")
                .pattern("WSW")
                .unlockedBy(getHasName(Items.WHEAT), has(Items.WHEAT))
                .save(out);
    }

    // -------------------------------------------------------------------------
    // Hervir el agua de la tetera
    // -------------------------------------------------------------------------

    /**
     * La tetera con agua entra al fuego y sale hervida. Sirve cualquier cosa
     * que cocine; la fogata tarda mas, como con la comida.
     */
    private void boiling(RecipeOutput out) {
        Ingredient water = Ingredient.of(ItemInit.KETTLE_WATER);
        String unlock = getHasName(ItemInit.KETTLE_WATER);

        SimpleCookingRecipeBuilder
                .smelting(water, RecipeCategory.MISC, ItemInit.KETTLE_HOT, 0.0F, 200)
                .unlockedBy(unlock, has(ItemInit.KETTLE_WATER))
                .save(out, BrewingTeaTales.id("kettle_hot_from_smelting").toString());

        SimpleCookingRecipeBuilder
                .smoking(water, RecipeCategory.MISC, ItemInit.KETTLE_HOT, 0.0F, 100)
                .unlockedBy(unlock, has(ItemInit.KETTLE_WATER))
                .save(out, BrewingTeaTales.id("kettle_hot_from_smoking").toString());

        SimpleCookingRecipeBuilder
                .campfireCooking(water, RecipeCategory.MISC, ItemInit.KETTLE_HOT, 0.0F, 600)
                .unlockedBy(unlock, has(ItemInit.KETTLE_WATER))
                .save(out, BrewingTeaTales.id("kettle_hot_from_campfire").toString());
    }

    // -------------------------------------------------------------------------
    // Mobiliario
    // -------------------------------------------------------------------------

    private void furniture(RecipeOutput out) {
        // La tetera: cobre para que aguante el fuego
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ItemInit.KETTLE)
                .define('C', Items.COPPER_INGOT)
                .define('B', Items.BUCKET)
                .pattern(" C ")
                .pattern("C C")
                .pattern("CBC")
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                .save(out);

        // El fogon: ladrillo, una parrilla y con que prenderlo
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ItemInit.TEA_HEARTH)
                .define('B', Items.BRICK)
                .define('I', Items.IRON_INGOT)
                .define('C', ItemTags.COALS)
                .pattern("BIB")
                .pattern("BCB")
                .pattern("BBB")
                .unlockedBy(getHasName(ItemInit.KETTLE), has(ItemInit.KETTLE))
                .save(out);

        // La mesa de infusion: una tetera de vidrio sobre una esterilla de bambu
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ItemInit.INFUSION_TABLE)
                .define('G', Items.GLASS)
                .define('B', Items.BAMBOO)
                .define('W', ItemTags.PLANKS)
                .define('S', Items.STICK)
                .pattern("BGB")
                .pattern("WWW")
                .pattern("S S")
                .unlockedBy(getHasName(ItemInit.KETTLE), has(ItemInit.KETTLE))
                .save(out);

        // La bandeja: tablas y dos manijas
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ItemInit.TEA_TRAY)
                .define('N', Items.GOLD_NUGGET)
                .define('W', ItemTags.PLANKS)
                .pattern("N N")
                .pattern("WWW")
                .unlockedBy(getHasName(ItemInit.MUG), has(ItemInit.MUG))
                .save(out);

        // Las tazas de porcelana: una taza y un tinte; una ya pintada se repinta
        for (String color : com.elthisboy.brewingteatales.blocks.TeacupBlock.COLORS) {
            net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ItemInit.teacup(color))
                    .requires(com.elthisboy.brewingteatales.content.ModTags.PAINTABLE_CUPS)
                    .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                            net.minecraft.resources.ResourceLocation.withDefaultNamespace(color + "_dye")))
                    .group("teacup")
                    .unlockedBy(getHasName(ItemInit.MUG), has(ItemInit.MUG))
                    .save(out);
        }

        // La mesita de te: el lugar de trabajo del aldeano tea master
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ItemInit.TEA_STAND)
                .define('C', ItemInit.MUG)
                .define('W', ItemTags.PLANKS)
                .define('S', Items.WHITE_WOOL)
                .pattern(" C ")
                .pattern("SSS")
                .pattern("W W")
                .unlockedBy(getHasName(ItemInit.MUG), has(ItemInit.MUG))
                .save(out);
    }

    // -------------------------------------------------------------------------

    /**
     * Receta sin forma. El desbloqueo sale del primer ingrediente, que es
     * siempre el mas especifico de la receta.
     */
    private void shapeless(RecipeOutput out, ItemLike result, int count, ItemLike... inputs) {
        ShapelessRecipeBuilder builder = ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, result, count);
        for (ItemLike input : inputs) {
            builder.requires(input);
        }
        builder.unlockedBy(getHasName(inputs[0]), has(inputs[0])).save(out);
    }
}
