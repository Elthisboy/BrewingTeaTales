package com.elthisboy.brewingteatales.items;

import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Un recipiente con agua.
 *
 * Hay uno por taza — vidrio y ceramica — porque tiene que poder volver a
 * apoyarse en la taza de la que salio. Al colocarlo, {@code CupBlock} lo
 * reconoce y deja el bloque ya con agua.
 */
public class WaterCupItem extends CupBlockItem implements Drinkable, net.minecraft.world.item.component.Consumable.OverrideConsumeSound {

    private final Cup cup;

    public WaterCupItem(Block block, Properties properties, Cup cup) {
        super(block, properties);
        this.cup = cup;
    }

    /** En que recipiente esta esta agua. */
    public Cup cup() {
        return cup;
    }

    /**
     * Agachado se apoya; sin agacharse se toma. Es una bebida, no un recipiente
     * vacio: tomarla es lo que uno quiere hacer casi siempre.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        return Drinking.returnContainer(super.finishUsingItem(stack, level, user), level, user,
                Brewing.emptyCup(cup));
    }

    @Override
    public SoundEvent getConsumeSound(ItemStack stack) {
        return Drinking.sipSound();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        Drinking.appendTooltip(TeaCatalog.WATER_DRINK, stack, context, tooltip);
    }
}
