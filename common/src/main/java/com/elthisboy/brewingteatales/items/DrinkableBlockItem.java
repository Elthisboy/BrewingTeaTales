package com.elthisboy.brewingteatales.items;

import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.DrinkDef;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Una bebida que ademas se puede apoyar como bloque decorativo.
 *
 * Click derecho: la toma. Agachado + click derecho sobre un bloque: la apoya.
 *
 * A diferencia de las tazas vacias, esta si pide agacharse para colocarla:
 * tomarla es lo que uno quiere hacer casi siempre.
 */
public class DrinkableBlockItem extends CupBlockItem implements Drinkable, com.elthisboy.brewingteatales.compat.SipSound {

    private final DrinkDef drink;

    public DrinkableBlockItem(DrinkDef drink, Block block, Properties properties) {
        super(block, properties);
        this.drink = drink;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            // Sin agacharse no coloca: deja pasar el click para que la tome
            return InteractionResult.PASS;
        }
        if (context.getItemInHand().has(com.elthisboy.brewingteatales.content.ModComponents.steep)) {
            // La taza apoyada no guarda el reposo: antes que perderlo, no se apoya
            if (context.getLevel().isClientSide()) {
                com.elthisboy.brewingteatales.compat.Mc.overlay(player, Component.translatable("message."
                        + com.elthisboy.brewingteatales.BrewingTeaTales.MOD_ID + ".steeped_drink"));
            }
            return InteractionResult.FAIL;
        }
        return super.useOn(context);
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
