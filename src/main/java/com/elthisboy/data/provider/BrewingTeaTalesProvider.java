package com.elthisboy.data.provider;

import com.elthisboy.init.BlockInit;
import com.elthisboy.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.client.BlockStateModelGenerator;
import net.minecraft.data.client.ItemModelGenerator;
import net.minecraft.data.client.Models;

public class BrewingTeaTalesProvider extends FabricModelProvider {
    public BrewingTeaTalesProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {
        //blockStateModelGenerator.registerSimpleCubeAll(BlockInit.TEST1);

    }


    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
        itemModelGenerator.register(ItemInit.MUG, Models.GENERATED); //para el latte

        itemModelGenerator.register(ItemInit.WATER_GLASS_MUG, Models.GENERATED); //para el tea
        itemModelGenerator.register(ItemInit.GLASS_MUG, Models.GENERATED);//para el tea

        itemModelGenerator.register(ItemInit.BAG_EMPTY, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.TEA_LEAVES, Models.GENERATED);




        itemModelGenerator.register(ItemInit.GREEN_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_GREEN_TEA, Models.GENERATED);



        itemModelGenerator.register(ItemInit.BOBA_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.TAPIOCA_PEARL, Models.GENERATED);


        itemModelGenerator.register(ItemInit.BUTTERFLY_PEA_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_BUTTERFLY_PEA_TEA, Models.GENERATED);

        itemModelGenerator.register(ItemInit.CHAI_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_CHAI_TEA, Models.GENERATED);

        itemModelGenerator.register(ItemInit.CHAMOMILE_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_CHAMOMILE_TEA, Models.GENERATED);

        itemModelGenerator.register(ItemInit.BLACK_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_BLACK_TEA, Models.GENERATED);

        itemModelGenerator.register(ItemInit.EARL_GREY_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_EARL_GREY_TEA, Models.GENERATED);

        itemModelGenerator.register(ItemInit.GALAXY_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_GALAXY_TEA, Models.GENERATED);

        itemModelGenerator.register(ItemInit.HIBISCUS_FLOWER_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_HIBISCUS_FLOWER_TEA, Models.GENERATED);

        itemModelGenerator.register(ItemInit.CINNAMON_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_CINNAMON_TEA, Models.GENERATED);

        itemModelGenerator.register(ItemInit.MATCHA_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BAG_MATCHA_TEA, Models.GENERATED);
        itemModelGenerator.register(ItemInit.MATCHA_POWDER, Models.GENERATED);

        //..........................................................latte...................................................

        itemModelGenerator.register(ItemInit.MATCHA_LATTE, Models.GENERATED);
        itemModelGenerator.register(ItemInit.CHAI_LATTE, Models.GENERATED);

        //..........................................................COFFEE...................................................
        //itemModelGenerator.register(ItemInit.ICED_COFFEE, Models.GENERATED);



        //..........................................................food...................................................

        itemModelGenerator.register(ItemInit.CROISSANT, Models.GENERATED);
        itemModelGenerator.register(ItemInit.PIECE_OF_CAKE, Models.GENERATED);
        itemModelGenerator.register(ItemInit.DONUT, Models.GENERATED);
        itemModelGenerator.register(ItemInit.BROWNIE, Models.GENERATED);


    }
}




