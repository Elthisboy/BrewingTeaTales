package com.elthisboy.brewingteatales.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * El fogon: hierve la tetera que tenga encima.
 *
 * Se prende con encendedor o carga ignea y se apaga con una pala, igual que
 * una fogata. No gasta combustible.
 */
public class TeaHearthBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<TeaHearthBlock> CODEC = simpleCodec(TeaHearthBlock::new);

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final int LIGHT = 13;

    public TeaHearthBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(LIT, false));
    }

    /** Luz del bloque segun este prendido o no. */
    public static int light(BlockState state) {
        return state.getValue(LIT) ? LIGHT : 0;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        boolean lit = state.getValue(LIT);
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;

        if (!lit && stack.is(Items.FLINT_AND_STEEL)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(LIT, true));
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                stack.hurtAndBreak(1, player, slot);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        if (!lit && stack.is(Items.FIRE_CHARGE)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(LIT, true));
                level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                stack.consume(1, player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        if (lit && stack.is(ItemTags.SHOVELS)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(LIT, false));
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.4F);
                stack.hurtAndBreak(1, player, slot);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        double x = pos.getX() + 0.5D;
        double z = pos.getZ() + 0.5D;
        if (random.nextInt(10) == 0) {
            level.playLocalSound(x, pos.getY() + 0.5D, z, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
                    0.4F + random.nextFloat() * 0.4F, 0.7F + random.nextFloat() * 0.6F, false);
        }
        if (random.nextInt(4) == 0) {
            // Por la boca, que es el lado al que mira
            Direction front = state.getValue(FACING);
            level.addParticle(ParticleTypes.SMOKE,
                    x + front.getStepX() * 0.45D + (random.nextDouble() - 0.5D) * 0.3D,
                    pos.getY() + 0.6D,
                    z + front.getStepZ() * 0.45D + (random.nextDouble() - 0.5D) * 0.3D,
                    0.0D, 0.01D, 0.0D);
        }
    }
}
