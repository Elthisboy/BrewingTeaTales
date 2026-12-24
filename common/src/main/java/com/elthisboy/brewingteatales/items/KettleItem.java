package com.elthisboy.brewingteatales.items;

import net.minecraft.world.InteractionResult;
import com.elthisboy.brewingteatales.BrewingTeaTales;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.function.Supplier;

/**
 * La tetera vacia.
 *
 * Click derecho sobre agua y se llena; despues va al horno, al ahumador o a la
 * fogata para que hierva. Agachado se apoya como decoracion, igual que las
 * tazas.
 */
public class KettleItem extends CupBlockItem {

    private final Supplier<Item> filled;

    public KettleItem(Block block, Properties properties, Supplier<Item> filled) {
        super(block, properties);
        this.filled = filled;
    }

    @Override
    protected boolean fillsWithWater() {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item." + BrewingTeaTales.MOD_ID + ".kettle.lore")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);

        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }

        BlockPos pos = ((BlockHitResult) hit).getBlockPos();
        if (!level.mayInteract(player, pos)) {
            return InteractionResult.PASS;
        }

        BlockState state = level.getBlockState(pos);
        boolean fromCauldron = state.is(Blocks.WATER_CAULDRON);

        if (!fromCauldron && !level.getFluidState(pos).is(FluidTags.WATER)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            if (fromCauldron) {
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            }
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            player.awardStat(Stats.ITEM_USED.get(this));
        }

        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(filled.get())));
        return InteractionResult.SUCCESS;
    }
}
