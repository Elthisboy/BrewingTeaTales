package com.elthisboy.brewingteatales.blocks;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.compat.CupInfo;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.Steep;
import com.elthisboy.brewingteatales.items.Drinking;
import com.elthisboy.brewingteatales.items.KettleFilledItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * La mesa de infusion: una tetera de vidrio donde el te reposa.
 *
 * Primero el agua del hervidor, una taza por click y hasta tres; despues un
 * solo saquito para todas. Desde ahi corre el tiempo: flojo, en su punto y, si
 * uno se olvida, pasado. Se sirve con una taza vacia cuando uno quiera.
 *
 * Todo el estado va en el bloque, sin block entity.
 */
public class InfusionTableBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<InfusionTableBlock> CODEC = simpleCodec(InfusionTableBlock::new);

    /**
     * Lo que se puede infusionar: las bebidas calientes sin leche.
     *
     * El numero que se guarda en el mundo es la posicion en esta lista (desde
     * uno), asi que los nuevos van **siempre al final**: ordenarla cambiaria
     * el te de las mesas ya puestas.
     */
    public static final List<String> TEAS = List.of(
            "tea", "green_tea", "matcha_tea", "chai_tea", "earl_grey_tea",
            "chamomile_tea", "black_tea", "cinnamon_tea", "hibiscus_flower_tea", "butterfly_pea_tea",
            "galaxy_tea", "jasmine_tea", "mint_tea", "rooibos_tea", "yerba_mate_tea",
            "puerh_tea", "coffee");

    public static final int MAX_CUPS = 3;

    /** Tazas de agua que quedan en la tetera. */
    public static final IntegerProperty CUPS = IntegerProperty.create("cups", 0, MAX_CUPS);

    /** Cual de {@link #TEAS} esta reposando, o cero si todavia es agua. */
    public static final IntegerProperty TEA = IntegerProperty.create("tea", 0, TEAS.size());

    public static final EnumProperty<Steep> STEEP = EnumProperty.create("steep", Steep.class);

    /** De recien puesto a en su punto: 20 segundos. */
    public static final int READY_TICKS = 400;

    /** De en su punto a pasado: 40 segundos para servirlo. */
    public static final int STRONG_TICKS = 800;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 11.0D, 15.0D),
            Block.box(4.0D, 11.0D, 4.0D, 12.0D, 16.0D, 12.0D));

    public InfusionTableBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(CUPS, 0)
                .setValue(TEA, 0)
                .setValue(STEEP, Steep.WEAK));
    }

    /** El te que esta reposando, si ya tiene saquito. */
    public static Optional<DrinkDef> teaIn(BlockState state) {
        int tea = state.getValue(TEA);
        return tea == 0 ? Optional.empty() : Brewing.byId(TEAS.get(tea - 1));
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CUPS, TEA, STEEP);
    }

    // -------------------------------------------------------------------------
    // Interaccion
    // -------------------------------------------------------------------------

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof KettleFilledItem && stack.isDamageableItem()) {
            // Con el te ya puesto no se agrega agua: lo aguaria
            if (state.getValue(TEA) != 0 || state.getValue(CUPS) == MAX_CUPS) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(CUPS, state.getValue(CUPS) + 1));
                DrinkCupBlock.spendServing(stack, player);
                level.playSound(null, pos, Drinking.pourSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        if (state.getValue(TEA) == 0) {
            return addTea(stack, state, level, pos, player);
        }
        for (Cup cup : List.of(Cup.CERAMIC, Cup.GLASS)) {
            if (stack.is(Brewing.emptyCup(cup))) {
                return serve(stack, cup, state, level, pos, player, hand);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** El saquito: pone a correr el tiempo. */
    private ItemInteractionResult addTea(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        int tea = Brewing.fromStarter(stack).map(drink -> TEAS.indexOf(drink.id()) + 1).orElse(0);
        if (tea == 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (state.getValue(CUPS) == 0) {
            if (level.isClientSide()) {
                player.displayClientMessage(
                        Component.translatable("message." + BrewingTeaTales.MOD_ID + ".needs_hot_water"), true);
            }
            return ItemInteractionResult.CONSUME;
        }
        if (level instanceof ServerLevel server) {
            // Si quedo un aviso de la infusion anterior, esta no lo hereda
            server.getBlockTicks().clearArea(new BoundingBox(pos));
            level.setBlockAndUpdate(pos, state.setValue(TEA, tea).setValue(STEEP, Steep.WEAK));
            level.scheduleTick(pos, this, READY_TICKS);
            stack.consume(1, player);
            level.playSound(null, pos, Drinking.pourSound(), SoundSource.BLOCKS, 0.7F, 1.4F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    /** Llena una taza vacia. Con la ultima, la tetera queda limpia. */
    private ItemInteractionResult serve(ItemStack mug, Cup cup, BlockState state, Level level, BlockPos pos,
                                        Player player, InteractionHand hand) {
        Optional<DrinkDef> tea = teaIn(state);
        if (tea.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide()) {
            ItemStack drink = state.getValue(STEEP).applyTo(Drinking.serve(tea.get(), cup));
            player.setItemInHand(hand, ItemUtils.createFilledResult(mug, player, drink));
            int left = state.getValue(CUPS) - 1;
            level.setBlockAndUpdate(pos, left > 0 ? state.setValue(CUPS, left) : emptied(state));
            level.playSound(null, pos, Drinking.pourSound(), SoundSource.BLOCKS, 1.0F, 1.1F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    private static BlockState emptied(BlockState state) {
        return state.setValue(CUPS, 0).setValue(TEA, 0).setValue(STEEP, Steep.WEAK);
    }

    /** Con la mano vacia dice como va; agachado tira lo que tenga. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            if (state.getValue(CUPS) == 0) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, emptied(state));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.7F, 1.4F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (level.isClientSide()) {
            player.displayClientMessage(CupInfo.lines(state).get(0), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    // -------------------------------------------------------------------------
    // El tiempo
    // -------------------------------------------------------------------------

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(TEA) == 0) {
            return;
        }
        if (state.getValue(STEEP) == Steep.WEAK) {
            level.setBlockAndUpdate(pos, state.setValue(STEEP, Steep.PERFECT));
            level.scheduleTick(pos, this, STRONG_TICKS);
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.8F, 1.6F);
        } else if (state.getValue(STEEP) == Steep.PERFECT) {
            level.setBlockAndUpdate(pos, state.setValue(STEEP, Steep.STRONG));
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Cero sin te; despues 5, 10 y 15 segun cuanto reposo. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(TEA) == 0 ? 0 : state.getValue(STEEP).signal();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CUPS) == 0 || random.nextInt(5) != 0) {
            return;
        }
        double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D;
        double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D;
        level.addParticle(ParticleTypes.CLOUD, x, pos.getY() + 1.08D, z, 0.0D, 0.012D, 0.0D);
        if (state.getValue(TEA) != 0 && state.getValue(STEEP) == Steep.PERFECT) {
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x, pos.getY() + 1.1D, z, 0.0D, 0.0D, 0.0D);
        }
    }
}
