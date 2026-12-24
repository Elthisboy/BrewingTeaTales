package com.elthisboy.brewingteatales.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Lo compartido entre las tazas apoyadas.
 */
public final class Cups {

    private Cups() {
    }

    /**
     * Levanta la taza: saca el bloque y le da al jugador lo que tenia.
     *
     * Pide estar **agachado** a proposito: sin eso cualquier click de mas
     * mientras armas la taza te la levantaria.
     *
     * @param contents lo que se lleva; si son varias cosas van todas al inventario
     */
    public static InteractionResult pickUp(Level level, BlockPos pos, Player player, ItemStack... contents) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        level.removeBlock(pos, false);
        for (ItemStack stack : contents) {
            if (stack.isEmpty()) {
                continue;
            }
            if (!player.getInventory().add(stack)) {
                com.elthisboy.brewingteatales.compat.Mc.drop(player, stack);
            }
        }

        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.6F);
        level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        return InteractionResult.CONSUME;
    }

    /** Marca el bloque como cambiado para que el cliente lo vuelva a dibujar. */
    public static void update(Level level, BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_ALL);
    }
}
