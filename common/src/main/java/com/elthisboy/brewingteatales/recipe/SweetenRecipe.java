package com.elthisboy.brewingteatales.recipe;

import com.elthisboy.brewingteatales.content.ModComponents;
import com.elthisboy.brewingteatales.content.Sweetener;
import com.elthisboy.brewingteatales.items.Drinkable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Endulzar una bebida en la mesa de trabajo.
 *
 * Una bebida cualquiera mas miel o azucar y sale la misma bebida, cambiada:
 * con miel llena mas, con azucar el efecto sube un nivel pero dura la mitad.
 *
 * El cambio viaja en los componentes del item — el nuestro para el nombre, y
 * el FOOD de vanilla para lo que hace al tomarla. Por eso no hacen falta dos
 * items nuevos por bebida: sigue habiendo uno solo y el menu creativo no se
 * llena de variantes.
 */
public class SweetenRecipe extends CustomRecipe {

    /** Lo completa el loader al registrar. */
    public static RecipeSerializer<SweetenRecipe> SERIALIZER;

    public SweetenRecipe(CraftingBookCategory category) {
        super(category);
    }

    /** La bebida que hay en la mesa, o null si no hay exactamente una sin endulzar. */
    @Nullable
    private static ItemStack findDrink(CraftingInput input) {
        ItemStack found = null;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof Drinkable)) continue;
            // Endulzar dos veces no hace nada nuevo y pisaria el primer sabor
            if (stack.has(ModComponents.sweetener)) continue;
            // Sin comida no hay nada que modificar (el vaso de agua, por ejemplo)
            if (!stack.has(DataComponents.FOOD)) continue;

            if (found != null) return null; // dos bebidas: no se sabe cual va
            found = stack;
        }
        return found;
    }

    /** El endulzante que hay en la mesa, o null si no hay exactamente uno. */
    @Nullable
    private static Sweetener findSweetener(CraftingInput input) {
        Sweetener found = null;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;

            Sweetener sweetener;
            if (stack.is(Items.HONEY_BOTTLE)) {
                sweetener = Sweetener.HONEY;
            } else if (stack.is(Items.SUGAR)) {
                sweetener = Sweetener.SUGAR;
            } else {
                continue;
            }

            if (found != null) return null; // dos endulzantes: no se sabe cual gana
            found = sweetener;
        }
        return found;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (findDrink(input) == null || findSweetener(input) == null) {
            return false;
        }

        // Nada mas en la mesa: si sobra algo, esta receta no es la que va
        int used = 0;
        for (int i = 0; i < input.size(); i++) {
            if (!input.getItem(i).isEmpty()) used++;
        }
        return used == 2;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack drink = findDrink(input);
        Sweetener sweetener = findSweetener(input);
        if (drink == null || sweetener == null) {
            return ItemStack.EMPTY;
        }

        FoodProperties food = drink.get(DataComponents.FOOD);
        if (food == null) {
            return ItemStack.EMPTY;
        }

        ItemStack result = drink.copyWithCount(1);
        result.set(ModComponents.sweetener, sweetener);
        result.set(DataComponents.FOOD, sweetener.apply(food));
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<SweetenRecipe> getSerializer() {
        return SERIALIZER;
    }
}
