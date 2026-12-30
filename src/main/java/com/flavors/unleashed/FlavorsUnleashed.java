package com.flavors.unleashed;

import com.flavors.unleashed.event.FoodTasteEventHandler;
import com.flavors.unleashed.flavor.FlavorLifecycle;
import com.flavors.unleashed.network.FlavorSyncPayload;
import com.flavors.unleashed.network.DiscoveryPayload;
import com.flavors.unleashed.network.HandbookSyncPayload;
import com.flavors.unleashed.handbook.FoodDiscovery;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(FlavorsUnleashed.MODID)
public class FlavorsUnleashed {
    public static final String MODID = "flavors_unleashed";

    public FlavorsUnleashed(IEventBus modBus, ModContainer modContainer) {
        ModContent.register(modBus);
        modBus.addListener(FlavorSyncPayload::register);
        modBus.addListener(DiscoveryPayload::register);
        modBus.addListener(HandbookSyncPayload::register);
        NeoForge.EVENT_BUS.addListener(FoodDiscovery::respawn);
        NeoForge.EVENT_BUS.addListener(FlavorLifecycle::addReloadListeners);
        NeoForge.EVENT_BUS.addListener(FlavorLifecycle::sync);
        NeoForge.EVENT_BUS.addListener(FlavorLifecycle::started);
        NeoForge.EVENT_BUS.addListener(FlavorLifecycle::stopped);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.addListener(FoodTasteEventHandler::onFinish);
    }
}
