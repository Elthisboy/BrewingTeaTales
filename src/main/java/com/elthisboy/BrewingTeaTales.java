package com.elthisboy;

import com.elthisboy.init.BlockInit;
import com.elthisboy.init.ItemGroupInit;
import com.elthisboy.init.ItemInit;
import com.elthisboy.list.FoodList;
import net.fabricmc.api.ModInitializer;

import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BrewingTeaTales implements ModInitializer {
	public static final String MOD_ID = "brewingteatales";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);




	@Override
	public void onInitialize() {
		LOGGER.info("Loading...");
		BlockInit.load();

		ItemInit.load();

		ItemGroupInit.load();

	}

	public static Identifier id(String path){
		return Identifier.of(MOD_ID,path);
	}
}