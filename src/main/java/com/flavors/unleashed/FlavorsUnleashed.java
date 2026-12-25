package com.flavors.unleashed;

import com.flavors.unleashed.event.FoodTasteEventHandler;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(FlavorsUnleashed.MODID)
public class FlavorsUnleashed {
    public static final String MODID = "flavors_unleashed";

    public FlavorsUnleashed(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.addListener(FoodTasteEventHandler::onFinish);
    }
}
