package com.elthisboy.brewingteatales.compat;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

/** Sonido propio de beber. Desde 26.4 el sonido va en el Consumable y esto solo declara el metodo. */
public interface SipSound {

    SoundEvent getConsumeSound(ItemStack stack);
}
