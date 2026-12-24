package com.elthisboy.brewingteatales.items;

import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.DrinkDef;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Una bebida. Se toma con la animacion de beber y deja el recipiente vacio.
 *
 * El recipiente que devuelve sale de la propia pila: la misma bebida puede
 * estar servida en el vaso de vidrio o en la taza de ceramica.
 */
public class DrinkableItem extends Item implements Drinkable, com.elthisboy.brewingteatales.compat.SipSound {

    private final DrinkDef drink;

    public DrinkableItem(DrinkDef drink, Properties properties) {
        super(properties);
        this.drink = drink;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        // El recipiente que vuelve es en el que se sirvio, no el del catalogo
        Item container = Brewing.emptyCup(Drinking.cupOf(drink, stack));
        ItemStack result = super.finishUsingItem(stack, level, user);
        com.elthisboy.brewingteatales.content.TeaTime.onDrink(level, user);
        return Drinking.returnContainer(result, level, user, container);
    }

    @Override
    public SoundEvent getConsumeSound(ItemStack stack) {
        return Drinking.sipSound();
    }

    @Override
    public Component getName(ItemStack stack) {
        return Drinking.name(super.getName(stack), stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        Drinking.appendTooltip(drink, stack, context, tooltip);
    }
}
