package com.elthisboy.brewingteatales.compat;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * El plugin de JEI.
 *
 * Vive en common, no en los loaders: la anotacion {@link JeiPlugin} y toda la
 * API que se usa aca estan en el artefacto comun de JEI, que ya viene en
 * Mojang mappings. Fabric y NeoForge compilan estas mismas fuentes dentro de su
 * jar, asi que alcanza con una sola copia — al reves que Jade, cuya API para
 * Fabric viene mapeada a intermediary y obliga a una clase por loader.
 *
 * <p><b>La anotacion sola no alcanza en Fabric.</b> De ese lado JEI busca sus
 * plugins por el entrypoint {@code jei_mod_plugin} de {@code fabric.mod.json} y
 * la anotacion la ignora; el que escanea anotaciones es NeoForge. Si falta el
 * entrypoint, el mod carga sin un solo error y las categorias simplemente no
 * aparecen — es exactamente el mismo reparto que Jade con su entrypoint.
 */
@JeiPlugin
public class JeiPluginImpl implements IModPlugin {

    private static final ResourceLocation UID = BrewingTeaTales.id("jei");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new BrewCategory(helper), new SweetenCategory(helper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(BrewCategory.TYPE, CupRecipes.brews());
        registration.addRecipes(SweetenCategory.TYPE, CupRecipes.sweetenings());
    }

    /**
     * Los recipientes quedan marcados como "esto sirve para preparar".
     *
     * Es lo que hace que al mirar una taza en el inventario JEI ofrezca la
     * categoria de preparacion, que es por donde el jugador va a entrar.
     */
    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (Cup cup : Cup.values()) {
            registration.addRecipeCatalyst(new ItemStack(Brewing.emptyCup(cup)), BrewCategory.TYPE);
        }
        registration.addRecipeCatalyst(new ItemStack(Brewing.hotKettle()), BrewCategory.TYPE);
    }
}
