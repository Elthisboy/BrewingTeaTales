package com.elthisboy.brewingteatales.blocks;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.items.Drinking;
import com.elthisboy.brewingteatales.items.KettleFilledItem;
import com.elthisboy.brewingteatales.items.WaterCupItem;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Una taza vacia apoyada.
 *
 * Es donde empieza toda bebida: se le pone la bolsita (o el ingrediente, si es
 * una bebida que no lleva bolsita) y la taza se convierte en la taza de esa
 * bebida, todavia sin agua.
 *
 * Con la mano vacia se levanta.
 */
public class CupBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<CupBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(propertiesCodec(), Cup.CODEC.fieldOf("cup").forGetter(block -> block.cup))
            .apply(instance, CupBlock::new));

    /**
     * La caja de la taza, ajustada al dibujo: el cuerpo mas el asa del lado que
     * corresponda. Una por direccion, porque el asa no es simetrica.
     */
    private static final Map<Direction, VoxelShape> SHAPES = shapes();

    private static Map<Direction, VoxelShape> shapes() {
        VoxelShape body = Block.box(5.0D, 0.0D, 5.0D, 11.0D, 7.0D, 11.0D);
        Map<Direction, VoxelShape> byFacing = new EnumMap<>(Direction.class);
        byFacing.put(Direction.NORTH, Shapes.or(body, Block.box(11.0D, 1.0D, 7.0D, 13.0D, 6.0D, 9.0D)));
        byFacing.put(Direction.EAST, Shapes.or(body, Block.box(7.0D, 1.0D, 11.0D, 9.0D, 6.0D, 13.0D)));
        byFacing.put(Direction.SOUTH, Shapes.or(body, Block.box(3.0D, 1.0D, 7.0D, 5.0D, 6.0D, 9.0D)));
        byFacing.put(Direction.WEST, Shapes.or(body, Block.box(7.0D, 1.0D, 3.0D, 9.0D, 6.0D, 5.0D)));
        return Map.copyOf(byFacing);
    }

    /**
     * La caja del vaso alto: mas alto que la taza y sin asa, asi que no depende
     * de hacia donde mire. Cubre el tramo ancho de arriba, que es el que el
     * jugador ve y donde va a apuntar.
     */
    private static final VoxelShape TALL_SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 11.0D, 12.0D);

    /**
     * La caja que corresponde a este recipiente y a como esta girado.
     *
     * Recibe la taza y no solo el estado porque {@link DrinkCupBlock} la guarda
     * en una propiedad y {@link CupBlock} en un campo: son dos lugares
     * distintos para el mismo dato.
     */
    static VoxelShape shapeFor(Cup cup, Direction facing) {
        return cup == Cup.TALL_GLASS ? TALL_SHAPE : SHAPES.get(facing);
    }

    /** Si ya tiene el agua de la tetera. */
    public static final BooleanProperty WATER = BooleanProperty.create("water");

    /** Si ya tiene la leche. */
    public static final BooleanProperty MILK = BooleanProperty.create("milk");

    private final Cup cup;

    public CupBlock(Properties properties, Cup cup) {
        super(properties);
        this.cup = cup;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATER, false)
                .setValue(MILK, false));
    }

    /** De que material es esta taza. */
    public Cup cup() {
        return cup;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(cup, state.getValue(FACING));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // Apoyar un vaso con agua deja el bloque ya con agua adentro
        boolean water = context.getItemInHand().getItem() instanceof WaterCupItem;
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATER, water);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATER, MILK);
    }

    // -------------------------------------------------------------------------
    // Interaccion
    // -------------------------------------------------------------------------

    /**
     * Se le puede echar agua, leche o la bolsita, **en cualquier orden**. Lo que
     * ya tenga se traslada a la taza de la bebida cuando aparece la bolsita.
     */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof KettleFilledItem && stack.isDamageableItem() && !state.getValue(WATER)) {
            // El vaso alto no lleva agua de la tetera: es para bebidas frias.
            // Sin esta guarda el vaso quedaria con water=true y al levantarlo
            // Brewing.waterCup tiraria buscando un water_tall_glass inexistente.
            if (cup == Cup.TALL_GLASS) {
                return refuse(level, player);
            }
            return addWater(stack, state, level, pos, player);
        }
        if (stack.is(Items.MILK_BUCKET) && !state.getValue(MILK)) {
            return addMilk(stack, state, level, pos, player, hand);
        }
        return addStarter(stack, state, level, pos, player);
    }

    /**
     * Rechaza algo que no va en este recipiente, avisando por que.
     *
     * Devuelve {@code CONSUME} y no {@code PASS} para que el click no siga de
     * largo y termine apoyando el item contra la taza.
     */
    private static ItemInteractionResult refuse(Level level, Player player) {
        if (level.isClientSide) {
            player.displayClientMessage(
                    Component.translatable("message." + BrewingTeaTales.MOD_ID + ".cold_only"), true);
        }
        return ItemInteractionResult.CONSUME;
    }

    /** El agua de la tetera, incluso antes de saber que te va a ser. */
    private ItemInteractionResult addWater(ItemStack kettle, BlockState state, Level level, BlockPos pos,
                                           Player player) {
        if (!level.isClientSide) {
            Cups.update(level, pos, state.setValue(WATER, true));
            DrinkCupBlock.spendServing(kettle, player);
            level.playSound(null, pos, Drinking.pourSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private ItemInteractionResult addMilk(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            Cups.update(level, pos, state.setValue(MILK, true));
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.2F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** La bolsita o el ingrediente: recien ahi se sabe que bebida es. */
    private ItemInteractionResult addStarter(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                             Player player) {
        Optional<DrinkDef> starter = Brewing.fromStarter(stack);
        if (starter.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        DrinkDef drink = starter.get();
        Block drinkBlock = BuiltInRegistries.BLOCK.get(BrewingTeaTales.id(drink.blockId()));
        if (!(drinkBlock instanceof DrinkCupBlock)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        // El cafe helado solo se hace en vaso alto, y en el vaso alto no se
        // hace ninguna otra cosa. Sin avisar, el jugador prueba tres veces y
        // cree que el mod esta roto.
        if (!Brewing.canBrewIn(drink, cup)) {
            return refuse(level, player);
        }

        // El agua sola no alcanza si la bebida ademas pide leche
        boolean milk = state.getValue(MILK);
        boolean ready = state.getValue(WATER) && (milk || !Brewing.needsMilk(drink));

        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, drinkBlock.defaultBlockState()
                    .setValue(FACING, state.getValue(FACING))
                    .setValue(DrinkCupBlock.CUP, cup)
                    .setValue(DrinkCupBlock.MILK, milk)
                    .setValue(DrinkCupBlock.FILLED, ready));
            stack.consume(1, player);
            level.playSound(null, pos, Drinking.pourSound(), SoundSource.BLOCKS, 0.7F, 1.4F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * Con la mano vacia se levanta. Si tenia agua te llevas el vaso con agua, y
     * la leche vuelve en su balde: nada se pierde por armarla al reves.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        ItemStack cupStack = new ItemStack(
                state.getValue(WATER) ? Brewing.waterCup(cup) : Brewing.emptyCup(cup));
        ItemStack milk = state.getValue(MILK) ? new ItemStack(Items.MILK_BUCKET) : ItemStack.EMPTY;
        return Cups.pickUp(level, pos, player, cupStack, milk);
    }
}
