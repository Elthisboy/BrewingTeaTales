package com.elthisboy.brewingteatales.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Las tacitas de porcelana: adorno puro, una por color.
 *
 * Entran hasta cuatro en un bloque, como las velas, y se levantan de a una
 * igual que las demas tazas: agachado y con la mano vacia.
 */
public class TeacupBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<TeacupBlock> CODEC = com.elthisboy.brewingteatales.compat.Mc.blockCodec(TeacupBlock::new);

    /** Los colores, con el nombre de su tinte. De aca salen bloques, items y recetas. */
    public static final List<String> COLORS = List.of(
            "white", "orange", "magenta", "light_blue", "yellow", "lime",
            "pink", "gray", "light_gray", "cyan", "purple", "blue",
            "brown", "green", "red", "black");

    public static final int MAX_CUPS = 4;

    public static final IntegerProperty CUPS = IntegerProperty.create("cups", 1, MAX_CUPS);

    private static final VoxelShape ONE = Block.box(5.0D, 0.0D, 5.0D, 11.0D, 5.0D, 11.0D);
    private static final VoxelShape MANY = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 5.0D, 15.0D);

    public TeacupBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CUPS, 1));
    }

    /** Path del bloque y del item de un color. */
    public static String id(String color) {
        return color + "_teacup";
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(CUPS) == 1 ? ONE : MANY;
    }

    /** Otra del mismo color se suma en vez de ir al bloque de al lado. */
    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return !context.isSecondaryUseActive() && context.getItemInHand().is(this.asItem())
                && state.getValue(CUPS) < MAX_CUPS || super.canBeReplaced(state, context);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState there = context.getLevel().getBlockState(context.getClickedPos());
        if (there.is(this)) {
            return there.setValue(CUPS, Math.min(MAX_CUPS, there.getValue(CUPS) + 1));
        }
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CUPS);
    }

    /** La tabla suelta una; aca se multiplica por las que habia. */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        drops.forEach(stack -> stack.setCount(stack.getCount() * state.getValue(CUPS)));
        return drops;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        int left = state.getValue(CUPS) - 1;
        InteractionResult result = Cups.pickUp(level, pos, player, new ItemStack(this));
        if (left > 0 && !level.isClientSide() && result.consumesAction()) {
            level.setBlockAndUpdate(pos, state.setValue(CUPS, left));
        }
        return result;
    }
}
