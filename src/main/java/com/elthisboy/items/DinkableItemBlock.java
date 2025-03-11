package com.elthisboy.items;

import com.elthisboy.init.ItemInit;
import net.minecraft.block.Block;
import net.minecraft.component.type.FoodComponents;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class DinkableItemBlock extends BlockItem {
    public DinkableItemBlock(Block block, Settings settings) {
        super(block, settings);
    }


    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient) {
            if (user instanceof PlayerEntity player) {
                ItemStack glassMug = new ItemStack(ItemInit.GLASS_MUG);
                if (!player.getInventory().insertStack(glassMug)) {
                    player.dropItem(glassMug, false);
                }
            }
        }
        return super.finishUsing(stack, world, user); // Esto ya se encarga de reducir la cantidad correctamente
    }



    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.DRINK; // Animación de beber
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!user.isSneaking()) { // Si el jugador **NO** está agachado, bebe el ítem
            user.setCurrentHand(hand);
            return TypedActionResult.consume(user.getStackInHand(hand));
        }
        return TypedActionResult.pass(user.getStackInHand(hand)); // Permite que `useOnBlock` maneje la acción
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (player != null && player.isSneaking()) { // Solo coloca el ítem si el jugador está agachado
            return super.useOnBlock(context);
        }
        return ActionResult.PASS; // Evita colocar el bloque si no está agachado
    }
}
