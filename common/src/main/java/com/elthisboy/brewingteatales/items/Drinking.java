package com.elthisboy.brewingteatales.items;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.ModComponents;
import com.elthisboy.brewingteatales.content.Steep;
import com.elthisboy.brewingteatales.content.Sweetener;
import com.elthisboy.brewingteatales.sound.ModSounds;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * La parte compartida entre {@link DrinkableItem} y {@link DrinkableBlockItem}.
 * Son dos clases porque una tiene que extender {@code BlockItem} y la otra no,
 * asi que lo comun vive aca en vez de duplicarse.
 */
public final class Drinking {

    private Drinking() {
    }

    /**
     * Una bebida servida, sabiendo en que taza fue.
     *
     * Si no es la taza que le toca por catalogo se le marca
     * {@code custom_model_data}, que es lo que hace que el item se dibuje con
     * el otro recipiente y que despues vuelva el recipiente correcto.
     */
    public static ItemStack serve(DrinkDef drink, Cup cup) {
        ItemStack stack = new ItemStack(Brewing.drinkItem(drink));
        if (cup != drink.cup()) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(1));
        }
        return stack;
    }

    /** Aplica un endulzante a una bebida ya servida. */
    public static ItemStack sweeten(ItemStack drink, Sweetener sweetener) {
        FoodProperties food = drink.get(net.minecraft.core.component.DataComponents.FOOD);
        if (!sweetener.isSome() || food == null) {
            return drink;
        }
        drink.set(ModComponents.sweetener, sweetener);
        drink.set(net.minecraft.core.component.DataComponents.FOOD, sweetener.apply(food));
        return drink;
    }

    /** El endulzante que representa este item, si es alguno. */
    public static Sweetener sweetenerOf(ItemStack stack) {
        if (stack.is(net.minecraft.world.item.Items.HONEY_BOTTLE)) {
            return Sweetener.HONEY;
        }
        return stack.is(net.minecraft.world.item.Items.SUGAR) ? Sweetener.SUGAR : Sweetener.NONE;
    }

    /**
     * En que taza esta servida esta bebida.
     *
     * Sin el component va en la suya; con el component va en la alterna. El
     * switch es exhaustivo y sin {@code default} a proposito: la alterna solo
     * tiene sentido entre las dos tazas intercambiables, y un recipiente nuevo
     * tiene que declarar explicitamente cual es la suya. Con un ternario, el
     * que se agregue cae en la rama equivocada sin que nadie se entere, y el
     * jugador termina recibiendo el recipiente que no es al vaciar la bebida.
     */
    public static Cup cupOf(DrinkDef drink, ItemStack stack) {
        if (!stack.has(DataComponents.CUSTOM_MODEL_DATA)) {
            return drink.cup();
        }
        return switch (drink.cup()) {
            case GLASS -> Cup.CERAMIC;
            case CERAMIC -> Cup.GLASS;
            // El vaso alto no tiene alterna: se queda en el suyo. Nunca deberia
            // llegar con el component puesto, pero si llega, devolver el vaso
            // correcto es lo unico que evita que el jugador lo pierda.
            case TALL_GLASS -> Cup.TALL_GLASS;
        };
    }

    /**
     * Devuelve el recipiente vacio despues de tomar.
     *
     * Si la pila quedo vacia el recipiente ocupa su lugar en la mano; si
     * quedaban mas, va al inventario o al piso. En creativo no devuelve nada,
     * igual que los baldes de vanilla.
     *
     * @param result lo que devolvio {@code super.finishUsingItem}
     */
    public static ItemStack returnContainer(ItemStack result, Level level, LivingEntity user, Item container) {
        if (level.isClientSide || !(user instanceof Player player) || player.getAbilities().instabuild) {
            return result;
        }

        ItemStack empty = new ItemStack(container);
        if (result.isEmpty()) {
            return empty;
        }
        if (!player.getInventory().add(empty)) {
            player.drop(empty, false);
        }
        return result;
    }

    /**
     * El nombre de la bebida, con el endulzante adelante si lo tiene.
     *
     * @param base el nombre que le corresponde sin endulzar
     */
    public static Component name(Component base, ItemStack stack) {
        Steep steep = stack.get(ModComponents.steep);
        if (steep != null) {
            base = Component.translatable("item." + BrewingTeaTales.MOD_ID + "." + steep.nameKey(), base);
        }
        Sweetener sweetener = stack.get(ModComponents.sweetener);
        if (sweetener == null || !sweetener.isSome()) {
            return base;
        }
        return Component.translatable("item." + BrewingTeaTales.MOD_ID + "." + sweetener.nameKey(), base);
    }

    /**
     * El tooltip de una bebida: una linea de sabor y despues los efectos, con
     * el mismo formato que usan las pociones de vanilla.
     *
     * Los efectos se leen del componente FOOD de la propia pila, no del
     * catalogo, asi que un te endulzado muestra los valores ya cambiados.
     */
    public static void appendTooltip(DrinkDef drink, ItemStack stack, Item.TooltipContext context,
                                     List<Component> tooltip) {
        tooltip.add(Component.translatable(loreKey(drink))
                .withStyle(net.minecraft.ChatFormatting.DARK_GRAY, net.minecraft.ChatFormatting.ITALIC));

        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null || food.effects().isEmpty()) {
            return;
        }

        List<net.minecraft.world.effect.MobEffectInstance> effects = new ArrayList<>();
        for (FoodProperties.PossibleEffect possible : food.effects()) {
            effects.add(possible.effect());
        }

        tooltip.add(Component.empty());
        PotionContents.addPotionTooltip(effects, tooltip::add, 1.0F, context.tickRate());
    }

    /** Clave de traduccion de la linea de sabor de una bebida. */
    public static String loreKey(DrinkDef drink) {
        return "item." + BrewingTeaTales.MOD_ID + "." + drink.id() + ".lore";
    }

    /** El sorbo propio del mod, o el de vanilla si el loader todavia no registro. */
    public static SoundEvent sipSound() {
        return ModSounds.sip != null ? ModSounds.sip : SoundEvents.GENERIC_DRINK;
    }

    /** El sonido de servir, o el de llenar una botella si todavia no registro. */
    public static SoundEvent pourSound() {
        return ModSounds.pour != null ? ModSounds.pour : SoundEvents.BOTTLE_FILL;
    }
}
