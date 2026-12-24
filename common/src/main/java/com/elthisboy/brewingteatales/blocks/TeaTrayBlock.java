package com.elthisboy.brewingteatales.blocks;

import com.elthisboy.brewingteatales.content.ModTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * La bandeja: lleva hasta cuatro tazas o facturas a la vista.
 *
 * Se pone y se saca con un click, en la esquina a la que se apunta. Agachado y
 * con la mano vacia se levanta entera, con todo encima, y asi se vuelve a
 * apoyar. Que se puede poner lo dice el tag {@link ModTags#TRAY_ITEMS}.
 */
public class TeaTrayBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public static final MapCodec<TeaTrayBlock> CODEC = simpleCodec(TeaTrayBlock::new);

    private static final VoxelShape LONG = Block.box(1.0D, 0.0D, 2.0D, 15.0D, 2.0D, 14.0D);
    private static final VoxelShape TURNED = Block.box(2.0D, 0.0D, 1.0D, 14.0D, 2.0D, 15.0D);

    public TeaTrayBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TeaTrayBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? LONG : TURNED;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof TeaTrayBlockEntity tray) {
            tray.fillFrom(stack);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Rota, cae la bandeja con todo encima. */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TeaTrayBlockEntity tray) {
            return drops.stream().map(stack -> stack.is(this.asItem()) ? tray.asItem() : stack).toList();
        }
        return drops;
    }

    /**
     * En que lugar cae el click.
     *
     * Los lugares se numeran segun el mundo y no segun hacia donde mira la
     * bandeja: asi el click y el dibujo no se pueden desencontrar.
     */
    private static int slotAt(BlockPos pos, BlockHitResult hit) {
        int east = hit.getLocation().x - pos.getX() > 0.5D ? 1 : 0;
        int south = hit.getLocation().z - pos.getZ() > 0.5D ? 2 : 0;
        return east + south;
    }

    /** El lugar apuntado, o el primero que sirva si ese no. Menos uno si no hay ninguno. */
    private static int pick(TeaTrayBlockEntity tray, int aimed, boolean empty) {
        if (tray.get(aimed).isEmpty() == empty) {
            return aimed;
        }
        for (int slot = 0; slot < TeaTrayBlockEntity.SLOTS; slot++) {
            if (tray.get(slot).isEmpty() == empty) {
                return slot;
            }
        }
        return -1;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModTags.TRAY_ITEMS) || !(level.getBlockEntity(pos) instanceof TeaTrayBlockEntity tray)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int slot = pick(tray, slotAt(pos, hit), true);
        if (slot < 0) {
            // Llena: que el click no siga y termine tomandose lo que lleva
            return ItemInteractionResult.CONSUME;
        }
        if (!level.isClientSide()) {
            tray.set(slot, stack.copyWithCount(1));
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.BLOCKS, 0.8F, 1.4F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()
                || !(level.getBlockEntity(pos) instanceof TeaTrayBlockEntity tray)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            return Cups.pickUp(level, pos, player, tray.asItem());
        }
        int slot = pick(tray, slotAt(pos, hit), false);
        if (slot < 0) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, tray.get(slot));
            tray.set(slot, ItemStack.EMPTY);
            level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.BLOCKS, 0.8F, 1.7F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
