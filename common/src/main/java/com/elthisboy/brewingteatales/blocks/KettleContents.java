package com.elthisboy.brewingteatales.blocks;

import net.minecraft.util.StringRepresentable;

/** Lo que tiene adentro una tetera apoyada. */
public enum KettleContents implements StringRepresentable {
    EMPTY("empty"),
    WATER("water"),
    HOT("hot");

    private final String name;

    KettleContents(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
