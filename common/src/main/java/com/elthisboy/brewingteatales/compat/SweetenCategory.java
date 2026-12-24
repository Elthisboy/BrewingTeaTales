package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

/**
 * Endulzar una bebida ya servida.
 *
 * {@code SweetenRecipe} es una {@code CustomRecipe}: el resultado depende de
 * que bebida se puso, asi que no hay una tabla fija que mostrar y ni el libro
 * de recetas ni JEI la ven solos. Aca se muestra a mano.
 *
 * Hay una entrada por endulzante, con **todas** las bebidas cicladas adentro,
 * en vez de una entrada por combinacion: son dos fichas en vez de treinta.
 */
public class SweetenCategory implements IRecipeCategory<CupRecipes.Sweetening> {

    public static final RecipeType<CupRecipes.Sweetening> TYPE =
            new RecipeType<>(BrewingTeaTales.id("sweetening"), CupRecipes.Sweetening.class);

    private static final int WIDTH = 92;
    private static final int HEIGHT = 36;
    private static final int ROW = 10;
    private static final int ARROW_X = 46;

    private final IDrawableStatic arrow;
    private final IDrawable icon;

    public SweetenCategory(IGuiHelper helper) {
        this.arrow = helper.getRecipeArrow();
        this.icon = helper.createDrawableItemLike(Items.HONEY_BOTTLE);
    }

    @Override
    public RecipeType<CupRecipes.Sweetening> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei." + BrewingTeaTales.MOD_ID + ".sweetening");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CupRecipes.Sweetening sweetening, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 2, ROW)
                .setStandardSlotBackground()
                .addItemStacks(sweetening.drinks());

        builder.addSlot(RecipeIngredientRole.INPUT, 22, ROW)
                .setStandardSlotBackground()
                .addItemStack(sweetening.sweetener());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 70, ROW)
                .setOutputSlotBackground()
                .addItemStacks(sweetening.results());
    }

    @Override
    public void draw(CupRecipes.Sweetening sweetening, IRecipeSlotsView slots, GuiGraphicsExtractor graphics,
                     double mouseX, double mouseY) {
        arrow.draw(graphics, ARROW_X, ROW);
    }
}
