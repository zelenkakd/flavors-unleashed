package com.flavors.unleashed;

import com.flavors.unleashed.client.FoodTasteTooltipHandler;
import com.flavors.unleashed.flavor.FlavorData;
import com.flavors.unleashed.handbook.HandbookClientData;
import com.flavors.unleashed.client.FlavorHandbookScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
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
        NeoForge.EVENT_BUS.addListener(FlavorsUnleashedClient::openHandbook);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> { FlavorData.clearClient(); HandbookClientData.clear(); });
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
    private static void openHandbook(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide() && event.getItemStack().is(ModContent.HANDBOOK.get())) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
            minecraft.setScreen(new FlavorHandbookScreen());
        }
    }
}
