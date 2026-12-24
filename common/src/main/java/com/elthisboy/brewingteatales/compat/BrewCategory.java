package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.Brewing;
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
import net.minecraft.world.item.ItemStack;

/**
 * Como se prepara una bebida.
 *
 * No es una receta de mesa y por eso hace falta esta categoria: se apoya la
 * taza, se le pone la bolsita o el ingrediente, la leche si lleva, y se termina
 * con la tetera hirviendo — o con hielo, si es fria.
 *
 * Los pasos salen de {@link CupRecipes}, que los saca del catalogo.
 */
public class BrewCategory implements IRecipeCategory<CupRecipes.Brew> {

    public static final RecipeType<CupRecipes.Brew> TYPE =
            new RecipeType<>(BrewingTeaTales.id("brewing"), CupRecipes.Brew.class);

    /** Cuatro casillas de entrada, la flecha y el resultado. */
    private static final int WIDTH = 132;
    private static final int HEIGHT = 36;
    private static final int ROW = 10;
    private static final int ARROW_X = 86;

    private final IDrawableStatic arrow;
    private final IDrawable icon;

    public BrewCategory(IGuiHelper helper) {
        this.arrow = helper.getRecipeArrow();
        this.icon = helper.createDrawableItemLike(Brewing.hotKettle());
    }

    @Override
    public RecipeType<CupRecipes.Brew> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei." + BrewingTeaTales.MOD_ID + ".brewing");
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
    public void setRecipe(IRecipeLayoutBuilder builder, CupRecipes.Brew brew, IFocusGroup focuses) {
        int x = 2;
        x = input(builder, brew.cup(), x);
        x = input(builder, brew.starter(), x);
        // Las que no llevan leche no dejan el hueco: los pasos se corren
        x = input(builder, brew.milk(), x);
        input(builder, brew.finisher(), x);

        builder.addSlot(RecipeIngredientRole.OUTPUT, 110, ROW)
                .setOutputSlotBackground()
                .addItemStack(brew.result());
    }

    /** Una casilla, si hay algo que poner. Devuelve donde va la siguiente. */
    private static int input(IRecipeLayoutBuilder builder, ItemStack stack, int x) {
        if (stack.isEmpty()) {
            return x;
        }
        builder.addSlot(RecipeIngredientRole.INPUT, x, ROW)
                .setStandardSlotBackground()
                .addItemStack(stack);
        return x + 20;
    }

    @Override
    public void draw(CupRecipes.Brew brew, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, ARROW_X, ROW);
    }
}
