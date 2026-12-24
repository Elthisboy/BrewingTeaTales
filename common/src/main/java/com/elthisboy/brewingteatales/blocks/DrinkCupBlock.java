package com.elthisboy.brewingteatales.blocks;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.Sweetener;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import com.elthisboy.brewingteatales.items.Drinking;
import com.elthisboy.brewingteatales.items.KettleFilledItem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Una taza con una bebida en preparacion o ya servida.
 *
 * Hay una por bebida, y cada una guarda en que taza esta: la misma bebida entra
 * en el vaso de vidrio o en la taza de ceramica.
 *
 * El recorrido es: bolsita puesta (sin agua) → leche, si la bebida la pide →
 * agua de la tetera hirviendo → lista. Con la mano vacia se levanta, y lo que
 * te llevas depende de hasta donde llegaste.
 */
public class DrinkCupBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<DrinkCupBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(propertiesCodec(), Codec.STRING.fieldOf("drink").forGetter(block -> block.drink.id()))
            .apply(instance, (properties, id) -> new DrinkCupBlock(properties, TeaCatalog.byId(id))));

    /** En que recipiente esta servida. */
    public static final EnumProperty<Cup> CUP = EnumProperty.create("cup", Cup.class);

    /** Si ya tiene el agua de la tetera. */
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");

    /** Si ya tiene la leche. Solo lo miran las bebidas que la piden. */
    public static final BooleanProperty MILK = BooleanProperty.create("milk");

    /**
     * Si ya tiene el hielo. Es lo que reemplaza al agua de la tetera en las
     * bebidas frias: el vaso alto no va al fuego.
     *
     * Como el endulzante, queda afuera de las variantes del blockstate: el
     * hielo se dibuja dentro del modelo servido del vaso alto, y el estado
     * intermedio — hielo puesto pero todavia sin leche — se sigue viendo como
     * el vaso a medio armar. Meterlo en el dispatch duplicaria las variantes de
     * las quince bebidas para dos modelos que no existen.
     */
    public static final BooleanProperty ICE = BooleanProperty.create("ice");

    /** Lo que se le echo encima una vez servida. No cambia como se ve. */
    public static final EnumProperty<Sweetener> SWEETENER = EnumProperty.create("sweetener", Sweetener.class);

    private final DrinkDef drink;

    public DrinkCupBlock(Properties properties, DrinkDef drink) {
        super(properties);
        this.drink = drink;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(CUP, Cup.GLASS)
                .setValue(FILLED, false)
                .setValue(MILK, false)
                .setValue(ICE, false)
                .setValue(SWEETENER, Sweetener.NONE));
    }

    public DrinkDef drink() {
        return drink;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CupBlock.shapeFor(state.getValue(CUP), state.getValue(FACING));
    }

    /**
     * Apoyar una bebida ya hecha la deja servida y **en la taza en la que se
     * sirvio**, no en la del catalogo: un matcha latte hecho en vaso de vidrio
     * se vuelve a apoyar en vaso de vidrio.
     */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(CUP, Drinking.cupOf(drink, context.getItemInHand()))
                .setValue(FILLED, true)
                .setValue(MILK, Brewing.needsMilk(drink))
                .setValue(ICE, Brewing.isCold(drink));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CUP, FILLED, MILK, ICE, SWEETENER);
    }

    // -------------------------------------------------------------------------
    // Interaccion
    // -------------------------------------------------------------------------

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(FILLED)) {
            // Ya servida, lo unico que le queda es endulzarla
            return sweeten(stack, state, level, pos, player, hand);
        }

        if (stack.is(Items.MILK_BUCKET) && Brewing.needsMilk(drink) && !state.getValue(MILK)) {
            return addMilk(stack, state, level, pos, player, hand);
        }
        if (Brewing.isCold(drink)) {
            // Una bebida fria se termina con hielo, no con la tetera. La leche
            // y el hielo entran en cualquier orden, igual que en el resto del
            // mod: lo que la sirve es que ya no le falte ninguno de los dos.
            if (stack.is(Items.ICE) && !state.getValue(ICE)) {
                return addIce(stack, state, level, pos, player);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.getItem() instanceof KettleFilledItem && stack.isDamageableItem()) {
            return pourFrom(stack, state, level, pos, player);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /**
     * Si a una bebida fria ya no le falta nada.
     *
     * Es el mismo criterio que usa {@code CupBlock} al armar la taza, pero con
     * el hielo en el lugar del agua de la tetera.
     */
    private boolean coldIsReady(BlockState state) {
        return state.getValue(ICE) && (state.getValue(MILK) || !Brewing.needsMilk(drink));
    }

    /** Le pone el hielo. Si con eso ya esta completa, queda servida. */
    private ItemInteractionResult addIce(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                         Player player) {
        if (!level.isClientSide) {
            BlockState next = state.setValue(ICE, true);
            Cups.update(level, pos, next.setValue(FILLED, coldIsReady(next)));
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.BLOCKS, 0.8F, 1.6F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Miel o azucar sobre la taza ya servida. Una sola vez. */
    private ItemInteractionResult sweeten(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand) {
        Sweetener sweetener = Drinking.sweetenerOf(stack);
        if (!sweetener.isSome() || state.getValue(SWEETENER).isSome()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!level.isClientSide) {
            Cups.update(level, pos, state.setValue(SWEETENER, sweetener));
            // La miel deja el frasco vacio, como en cualquier receta
            if (stack.is(Items.HONEY_BOTTLE)) {
                player.setItemInHand(hand,
                        ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            } else {
                stack.consume(1, player);
            }
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.7F, 1.3F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private ItemInteractionResult addMilk(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            BlockState next = state.setValue(MILK, true);
            // En una fria la leche puede ser lo ultimo que le faltaba; en una
            // caliente el que la sirve es siempre el agua de la tetera.
            if (Brewing.isCold(drink)) {
                next = next.setValue(FILLED, coldIsReady(next));
            }
            Cups.update(level, pos, next);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.2F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Servirle el agua de la tetera hirviendo. Gasta una taza de la tetera. */
    private ItemInteractionResult pourFrom(ItemStack kettle, BlockState state, Level level, BlockPos pos,
                                           Player player) {
        if (Brewing.needsMilk(drink) && !state.getValue(MILK)) {
            // Le falta la leche. Sin avisar, el jugador cree que esta roto.
            if (level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message." + BrewingTeaTales.MOD_ID + ".needs_milk"), true);
            }
            return ItemInteractionResult.CONSUME;
        }

        if (!level.isClientSide) {
            Cups.update(level, pos, state.setValue(FILLED, true));
            spendServing(kettle, player);
            level.playSound(null, pos, Drinking.pourSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Baja una taza de la tetera; si era la ultima, queda vacia. */
    static void spendServing(ItemStack kettle, Player player) {
        if (player.getAbilities().instabuild) {
            return;
        }
        if (KettleFilledItem.servingsLeft(kettle) <= 1) {
            kettle.setCount(0);
            ItemStack empty = new ItemStack(Brewing.emptyKettle());
            if (!player.getInventory().add(empty)) {
                player.drop(empty, false);
            }
        } else {
            kettle.setDamageValue(kettle.getDamageValue() + 1);
        }
    }

    /**
     * El vapor de una bebida recien servida.
     *
     * Sale de a poco y bajito, para que se lea como calor y no como una fogata.
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Una bebida fria no larga vapor: el vaso alto se queda quieto
        if (!state.getValue(FILLED) || Brewing.isCold(drink) || random.nextInt(6) != 0) {
            return;
        }
        level.addParticle(ParticleTypes.CLOUD,
                pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D,
                pos.getY() + 0.42D,
                pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D,
                0.0D, 0.012D, 0.0D);
    }

    /** Con la mano vacia se levanta: te llevas hasta donde hayas llegado. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (state.getValue(FILLED)) {
            ItemStack served = Drinking.serve(drink, state.getValue(CUP));
            return Cups.pickUp(level, pos, player, Drinking.sweeten(served, state.getValue(SWEETENER)));
        }

        // A medio hacer: vuelve todo lo que se le puso, nada se pierde
        ItemStack milk = state.getValue(MILK) ? new ItemStack(Items.MILK_BUCKET) : ItemStack.EMPTY;
        ItemStack ice = state.getValue(ICE) ? new ItemStack(Items.ICE) : ItemStack.EMPTY;
        return Cups.pickUp(level, pos, player,
                new ItemStack(Brewing.emptyCup(state.getValue(CUP))),
                new ItemStack(Brewing.starterItem(drink)),
                milk,
                ice);
    }
}
