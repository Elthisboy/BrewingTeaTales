package com.elthisboy.brewingteatales.items;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.blocks.KettleBlock;
import com.elthisboy.brewingteatales.content.Brewing;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

/**
 * Una tetera con agua adentro, fria o hirviendo.
 *
 * Cuantas tazas quedan es la durabilidad: la barra baja sola y no hace falta
 * ningun componente aparte. El tooltip la repite en numeros porque la barra
 * sola no dice cuantas tazas son.
 */
public class KettleFilledItem extends Item {

    private final String loreKey;
    private final boolean countsServings;

    /**
     * @param loreKey        sufijo de la clave de traduccion, ej. {@code kettle_water}
     * @param countsServings si muestra cuantas tazas le quedan
     */
    public KettleFilledItem(Properties properties, String loreKey, boolean countsServings) {
        super(properties);
        this.loreKey = loreKey;
        this.countsServings = countsServings;
    }

    /**
     * Se apoya sobre algo que calienta, o en cualquier lado agachado.
     *
     * Fuera de eso no se apoya sola: errarle a la taza al servir dejaria la
     * tetera plantada en la mesa.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        boolean sneaking = player != null && player.isSecondaryUseActive();
        boolean onHeat = context.getClickedFace() == Direction.UP
                && context.getLevel().getBlockState(context.getClickedPos()).is(KettleBlock.HEAT);
        if ((sneaking || onHeat) && Brewing.emptyKettle() instanceof BlockItem kettle) {
            return kettle.place(new BlockPlaceContext(context));
        }
        return InteractionResult.PASS;
    }

    /** Cuantas tazas le quedan a esta tetera. */
    public static int servingsLeft(ItemStack stack) {
        return stack.getMaxDamage() - stack.getDamageValue();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        if (countsServings) {
            tooltip.accept(Component.translatable("item." + BrewingTeaTales.MOD_ID + ".kettle.servings",
                            servingsLeft(stack), stack.getMaxDamage())
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.accept(Component.translatable("item." + BrewingTeaTales.MOD_ID + "." + loreKey + ".lore")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
