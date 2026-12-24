package com.elthisboy.brewingteatales.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * La planta de te. Crece igual que el trigo pero se hace mas alta con la edad.
 *
 * Madura se cosecha con click derecho: da hojas y vuelve a brotar, como los
 * sweet berries. No hace falta romperla ni replantar.
 *
 * La semilla y las hojas llegan por {@link Supplier} porque los items los
 * registra cada loader y este modulo no conoce ninguno.
 */
public class TeaCropBlock extends CropBlock {

    /** Al cosechar no vuelve a cero: le queda mata para rebrotar. */
    private static final int REGROWN_AGE = 3;

    private static final int MIN_LEAVES = 1;
    private static final int MAX_LEAVES = 3;

    /** Una caja por edad, calculadas una sola vez al cargar la clase. */
    private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[MAX_AGE + 1];

    static {
        for (int age = 0; age <= MAX_AGE; age++) {
            SHAPE_BY_AGE[age] = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D + age, 16.0D);
        }
    }

    private final Supplier<ItemLike> seed;
    private final Supplier<ItemLike> leaves;

    public TeaCropBlock(Properties properties, Supplier<ItemLike> seed, Supplier<ItemLike> leaves) {
        super(properties);
        this.seed = seed;
        this.leaves = leaves;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seed.get();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_AGE[this.getAge(state)];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (this.getAge(state) < MAX_AGE) {
            // Todavia verde: que siga el flujo normal (bonemeal, colocar, etc.)
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        int count = MIN_LEAVES + level.getRandom().nextInt(MAX_LEAVES - MIN_LEAVES + 1);
        popResource(level, pos, new ItemStack(leaves.get(), count));

        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F);

        BlockState regrown = state.setValue(this.getAgeProperty(), REGROWN_AGE);
        level.setBlock(pos, regrown, Block.UPDATE_CLIENTS);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, regrown));

        return InteractionResult.SUCCESS;
    }
}
