package com.elthisboy.items;

import com.elthisboy.init.ItemInit;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeveledCauldronBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GlassCupItem extends Item {
    public GlassCupItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack itemStack = player.getStackInHand(hand);

        // Verifica si el jugador está apuntando a agua
        HitResult hitResult = player.raycast(5.0D, 0.0F, true); // Alcance de 5 bloques
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult) hitResult;
            BlockPos blockPos = blockHitResult.getBlockPos();
            BlockState blockState = world.getBlockState(blockPos);

            // Si el bloque es agua
            if (blockState.isOf(Blocks.WATER)) {
                if (!world.isClient) {
                    // Reemplaza el ítem vacío con el WATER_GLASS_CUP
                    ItemStack filledGlass = new ItemStack(ItemInit.WATER_GLASS_CUP); // Ítem lleno
                    player.setStackInHand(hand, filledGlass); // Cambia el ítem en la mano
                }

                return TypedActionResult.success(itemStack, world.isClient());
            }

            // Si el bloque es un caldero de agua
            if (blockState.isOf(Blocks.WATER_CAULDRON)) {
                int level = blockState.get(LeveledCauldronBlock.LEVEL); // Nivel de agua del caldero
                if (level > 0) {
                    if (!world.isClient) {
                        // Reemplaza el ítem vacío con el WATER_GLASS_CUP
                        ItemStack filledGlass = new ItemStack(ItemInit.WATER_GLASS_CUP); // Ítem lleno
                        player.setStackInHand(hand, filledGlass); // Cambia el ítem en la mano

                        if (level > 1) {
                            // Reduce el nivel del caldero
                            world.setBlockState(blockPos, blockState.with(LeveledCauldronBlock.LEVEL, level - 1));
                        } else {
                        // Cambia el caldero a un caldero vacío
                        world.setBlockState(blockPos, Blocks.CAULDRON.getDefaultState());
                    }

                }

                    return TypedActionResult.success(itemStack, world.isClient());
                }
            }
        }
        // Si no apuntó a agua, devuelve un resultado de pasividad
        return TypedActionResult.pass(itemStack);
    }
}


