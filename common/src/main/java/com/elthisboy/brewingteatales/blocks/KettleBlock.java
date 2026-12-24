package com.elthisboy.brewingteatales.blocks;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.items.KettleFilledItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * La tetera apoyada.
 *
 * Con agua y sobre algo que calienta ({@link #HEAT}: el fogon, un horno
 * prendido...) hierve sola. Todo el estado va en el bloque: que tiene adentro y
 * cuantas tazas le quedan. Agachado y con la mano vacia
 * se levanta tal como esta.
 */
public class KettleBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<KettleBlock> CODEC = com.elthisboy.brewingteatales.compat.Mc.blockCodec(KettleBlock::new);

    public static final EnumProperty<KettleContents> CONTENTS = EnumProperty.create("contents", KettleContents.class);

    /** Tazas que salen de una tetera llena; coincide con la durabilidad del item. */
    public static final int MAX_SERVINGS = 5;

    /** Cuantas tazas quedan. Solo cuenta cuando esta hirviendo. */
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, MAX_SERVINGS);

    /** Lo que tarda en hervir: 15 segundos, menos que la fogata y mas que el ahumador. */
    public static final int BOIL_TICKS = 300;

    /** Bloques que calientan la tetera que tienen encima. Si tienen {@code lit}, solo prendidos. */
    public static final TagKey<Block> HEAT =
            TagKey.create(Registries.BLOCK, BrewingTeaTales.id("heats_kettle"));

    /**
     * La caja de la tetera: el cuerpo mas el pico y el asa, que salen para los
     * costados. Una por direccion, porque no es simetrica.
     */
    private static final Map<Direction, VoxelShape> SHAPES = shapes();

    private static Map<Direction, VoxelShape> shapes() {
        Map<Direction, VoxelShape> byFacing = new EnumMap<>(Direction.class);
        byFacing.put(Direction.NORTH, Block.box(1.5D, 0.0D, 4.0D, 15.0D, 9.0D, 12.0D));
        byFacing.put(Direction.EAST, Block.box(4.0D, 0.0D, 1.5D, 12.0D, 9.0D, 15.0D));
        byFacing.put(Direction.SOUTH, Block.box(1.0D, 0.0D, 4.0D, 14.5D, 9.0D, 12.0D));
        byFacing.put(Direction.WEST, Block.box(4.0D, 0.0D, 1.0D, 12.0D, 9.0D, 14.5D));
        return Map.copyOf(byFacing);
    }

    public KettleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(CONTENTS, KettleContents.EMPTY)
                .setValue(SERVINGS, MAX_SERVINGS));
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
        ItemStack stack = context.getItemInHand();
        if (stack.is(Brewing.waterKettle())) {
            return state.setValue(CONTENTS, KettleContents.WATER);
        }
        if (stack.is(Brewing.hotKettle())) {
            int servings = Math.max(1, Math.min(MAX_SERVINGS, KettleFilledItem.servingsLeft(stack)));
            return state.setValue(CONTENTS, KettleContents.HOT).setValue(SERVINGS, servings);
        }
        return state;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CONTENTS, SERVINGS);
    }

    /** La tetera como item, con lo que tenga adentro. */
    public static ItemStack asItem(BlockState state) {
        return switch (state.getValue(CONTENTS)) {
            case EMPTY -> new ItemStack(Brewing.emptyKettle());
            case WATER -> new ItemStack(Brewing.waterKettle());
            case HOT -> {
                ItemStack hot = new ItemStack(Brewing.hotKettle());
                hot.setDamageValue(MAX_SERVINGS - state.getValue(SERVINGS));
                yield hot;
            }
        };
    }

    /** Rota, devuelve la tetera con lo que tuviera, igual que al levantarla. */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return super.getDrops(state, params).stream()
                .map(stack -> stack.is(Brewing.emptyKettle()) ? asItem(state) : stack)
                .toList();
    }

    // -------------------------------------------------------------------------
    // Hervir
    // -------------------------------------------------------------------------

    /** Si este bloque calienta lo que tiene encima ahora mismo. */
    public static boolean heats(BlockState below) {
        return below.is(HEAT)
                && (!below.hasProperty(BlockStateProperties.LIT) || below.getValue(BlockStateProperties.LIT));
    }

    private static boolean isBoiling(BlockState state, BlockState below) {
        return state.getValue(CONTENTS) == KettleContents.WATER && heats(below);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (isBoiling(state, level.getBlockState(pos.below()))) {
            level.scheduleTick(pos, this, BOIL_TICKS);
        }
    }

    /** Prender el fuego con la tetera ya puesta tambien la pone a hervir. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighbor,
                                     RandomSource random) {
        if (direction == Direction.DOWN && isBoiling(state, neighbor)) {
            ticks.scheduleTick(pos, this, BOIL_TICKS);
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isBoiling(state, level.getBlockState(pos.below()))) {
            return;
        }
        level.setBlockAndUpdate(pos, state.setValue(CONTENTS, KettleContents.HOT).setValue(SERVINGS, MAX_SERVINGS));
        // El silbido
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.BLOCKS, 0.6F, 1.9F);
    }

    // -------------------------------------------------------------------------
    // Interaccion
    // -------------------------------------------------------------------------

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.WATER_BUCKET) || state.getValue(CONTENTS) != KettleContents.EMPTY) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, state.setValue(CONTENTS, KettleContents.WATER));
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    /** Agachado y con la mano vacia se levanta tal como esta, igual que las tazas. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        return Cups.pickUp(level, pos, player, asItem(state));
    }

    /** Vapor por el pico: bastante cuando ya hirvio, un poco mientras calienta. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        boolean hot = state.getValue(CONTENTS) == KettleContents.HOT;
        if (!hot && !isBoiling(state, level.getBlockState(pos.below()))) {
            return;
        }
        if (random.nextInt(hot ? 3 : 7) != 0) {
            return;
        }
        // El pico del modelo mira al este cuando la tetera mira al norte
        Direction spout = state.getValue(FACING).getClockWise();
        level.addParticle(ParticleTypes.CLOUD,
                pos.getX() + 0.5D + spout.getStepX() * 0.38D,
                pos.getY() + 0.42D,
                pos.getZ() + 0.5D + spout.getStepZ() * 0.38D,
                spout.getStepX() * 0.01D, 0.02D, spout.getStepZ() * 0.01D);
    }
}
