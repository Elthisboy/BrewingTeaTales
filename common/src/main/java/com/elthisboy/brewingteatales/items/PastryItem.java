package com.elthisboy.brewingteatales.items;

import com.elthisboy.brewingteatales.content.TeaTime;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Una factura. Si se come con el te todavia tibio, es hora del te: da un bonus. */
public class PastryItem extends Item {

    public PastryItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        ItemStack result = super.finishUsingItem(stack, level, user);
        TeaTime.onPastry(level, user);
        return result;
    }
}
