package com.flavors.unleashed;

import com.flavors.unleashed.client.FoodTasteTooltipHandler;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = FlavorsUnleashed.MODID, dist = Dist.CLIENT)
public class FlavorsUnleashedClient {
    public FlavorsUnleashedClient(ModContainer container) {
        NeoForge.EVENT_BUS.addListener(FoodTasteTooltipHandler::onTooltip);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
