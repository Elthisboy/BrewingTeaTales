package com.elthisboy.brewingteatales.test;

/** Registra el resultado de una comprobacion del test en el juego. */
@FunctionalInterface
public interface Check {
    void accept(String name, boolean ok, String detail);
}
