package com.elthisboy.brewingteatales.items;

/**
 * Marca los items que son una bebida del mod.
 *
 * Existe porque hay dos clases de bebida — una comun y una que ademas se puede
 * apoyar — y {@code DrinkableBlockItem} tiene que extender {@code BlockItem},
 * asi que no pueden compartir clase base. Esto es lo que las junta para la
 * receta de endulzado.
 */
public interface Drinkable {
}
