package com.elthisboy.brewingteatales.content;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * La hora del te: comer una factura dentro de los 45 segundos de haber tomado
 * una bebida da regeneracion y absorcion cortas. Beber despues de la factura
 * tambien cuenta, asi que el orden da igual.
 */
public final class TeaTime {

    /** Ventana, en ticks, entre la bebida y la factura. */
    public static final long WINDOW = 45 * 20L;

    private static final Map<UUID, Long> LAST_DRINK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_PASTRY = new ConcurrentHashMap<>();

    private TeaTime() {
    }

    public static void onDrink(Level level, LivingEntity user) {
        mark(level, user, LAST_DRINK, LAST_PASTRY);
    }

    public static void onPastry(Level level, LivingEntity user) {
        mark(level, user, LAST_PASTRY, LAST_DRINK);
    }

    private static void mark(Level level, LivingEntity user, Map<UUID, Long> mine, Map<UUID, Long> other) {
        if (level.isClientSide()) {
            return;
        }
        long now = level.getGameTime();
        mine.put(user.getUUID(), now);
        Long then = other.get(user.getUUID());
        if (then != null && now - then <= WINDOW) {
            user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 5 * 20, 0));
            user.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 30 * 20, 0));
            other.remove(user.getUUID());
            mine.remove(user.getUUID());
        }
    }
}
