package com.elthisboy.brewingteatales.items;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.function.Supplier;

/**
 * Un vaso vacio.
 *
 * Click derecho sobre agua o sobre un caldero con agua y se llena; del caldero
 * baja un nivel, igual que una botella de vanilla. Agachado se apoya como
 * decoracion, igual que las bebidas.
 */
public class GlassMugItem extends CupBlockItem {

    private final Supplier<Item> filled;

    public GlassMugItem(Block block, Properties properties, Supplier<Item> filled) {
        super(block, properties);
        this.filled = filled;
    }

    @Override
    protected boolean fillsWithWater() {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);

        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }

        BlockPos pos = ((BlockHitResult) hit).getBlockPos();
        if (!level.mayInteract(player, pos)) {
            return InteractionResultHolder.pass(stack);
        }

        BlockState state = level.getBlockState(pos);
        boolean fromCauldron = state.is(Blocks.WATER_CAULDRON);

        if (!fromCauldron && !level.getFluidState(pos).is(FluidTags.WATER)) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide) {
            if (fromCauldron) {
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            }
            level.playSound(null, pos, Drinking.pourSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            player.awardStat(Stats.ITEM_USED.get(this));
        }

        // Maneja pilas de mas de uno: consume una y busca lugar para la llena
        return InteractionResultHolder.sidedSuccess(
                ItemUtils.createFilledResult(stack, player, new ItemStack(filled.get())),
                level.isClientSide());
    }
}
