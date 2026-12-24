package com.elthisboy.brewingteatales.sound;

import net.minecraft.sounds.SoundEvent;

/**
 * Los sonidos propios del mod.
 *
 * Los campos los completa cada loader al registrar, igual que en NightLights.
 *
 * Los archivos no son propios: {@code sounds.json} apunta a samples de vanilla
 * con otro tono, asi que suenan distinto a comer sin que el jar cargue audio.
 * Un resource pack puede reemplazarlos sin tocar el codigo.
 */
public final class ModSounds {

    private ModSounds() {
    }

    /** Ids tal como aparecen en sounds.json. */
    public static final String SIP = "sip";
    public static final String POUR = "pour";

    public static SoundEvent sip;
    public static SoundEvent pour;
}
