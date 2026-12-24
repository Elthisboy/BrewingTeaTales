package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.blocks.CupBlock;
import com.elthisboy.brewingteatales.blocks.DrinkCupBlock;
import com.elthisboy.brewingteatales.blocks.InfusionTableBlock;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.DrinkDef;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Que le pasa a una taza, contado en texto.
 *
 * Vive en common y no en los plugins porque **no depende de Jade**: es leer el
 * blockstate y armar lineas. Asi los dos loaders dicen exactamente lo mismo, y
 * si algun dia lo pide otra cosa — JEI, un tooltip propio — ya esta hecho.
 *
 * No hay block entity: todo el estado de una taza esta en el propio blockstate,
 * asi que esto no necesita leer nada del servidor.
 */
public final class CupInfo {

    private CupInfo() {
    }

    /** Las lineas que describen esta taza, o vacio si el bloque no es una. */
    public static List<Component> lines(BlockState state) {
        if (state.getBlock() instanceof DrinkCupBlock block) {
            return drinkLines(block.drink(), state);
        }
        if (state.getBlock() instanceof CupBlock) {
            return List.of(holds(state.getValue(CupBlock.WATER), state.getValue(CupBlock.MILK)));
        }
        if (state.getBlock() instanceof InfusionTableBlock) {
            return List.of(infusion(state));
        }
        return List.of();
    }

    /** La mesa de infusion: que te tiene, como va y para cuantas tazas. */
    private static Component infusion(BlockState state) {
        int cups = state.getValue(InfusionTableBlock.CUPS);
        if (cups == 0) {
            return line("infusion.empty");
        }
        return InfusionTableBlock.teaIn(state)
                .map(tea -> Component.translatable(
                        key("infusion." + state.getValue(InfusionTableBlock.STEEP).getSerializedName()),
                        Component.translatable("item." + BrewingTeaTales.MOD_ID + "." + tea.id()), cups))
                .orElseGet(() -> Component.translatable(key("infusion.water"), cups));
    }

    /**
     * Una taza con bebida: o esta lista, o se dice que le falta.
     *
     * El nombre del bloque ya dice que bebida es, asi que repetirlo seria una
     * linea al pedo.
     */
    private static List<Component> drinkLines(DrinkDef drink, BlockState state) {
        if (state.getValue(DrinkCupBlock.FILLED)) {
            return List.of(line("ready"));
        }

        List<Component> missing = new ArrayList<>();
        if (Brewing.needsMilk(drink) && !state.getValue(DrinkCupBlock.MILK)) {
            missing.add(line("needs.milk"));
        }
        if (Brewing.isCold(drink)) {
            if (!state.getValue(DrinkCupBlock.ICE)) {
                missing.add(line("needs.ice"));
            }
        } else {
            // Una bebida caliente sin servir siempre esta esperando la tetera
            missing.add(line("needs.water"));
        }
        return List.of(Component.translatable(key("missing"), join(missing)));
    }

    /** Una taza vacia: lo unico que puede tener antes de la bolsita. */
    private static Component holds(boolean water, boolean milk) {
        if (water && milk) {
            return line("holds.both");
        }
        if (water) {
            return line("holds.water");
        }
        return milk ? line("holds.milk") : line("holds.empty");
    }

    /** Pega las partes con comas. Nunca llega vacio: algo siempre falta. */
    private static Component join(List<Component> parts) {
        Component joined = parts.get(0);
        for (int i = 1; i < parts.size(); i++) {
            joined = Component.empty().append(joined).append(", ").append(parts.get(i));
        }
        return joined;
    }

    private static Component line(String name) {
        return Component.translatable(key(name));
    }

    private static String key(String name) {
        return "jade." + BrewingTeaTales.MOD_ID + "." + name;
    }
}
