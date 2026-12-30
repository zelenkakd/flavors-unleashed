package com.flavors.unleashed.flavor;

import com.flavors.unleashed.network.FlavorSyncPayload;
import com.flavors.unleashed.network.HandbookSyncPayload;
import com.flavors.unleashed.handbook.FoodDiscovery;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

public final class FlavorLifecycle {
    private FlavorLifecycle() {}

    public static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new FlavorReloadListener("flavor_overrides", FlavorDefinitions::loadOverrides));
        event.addListener(new FlavorReloadListener("flavor_combos", FlavorDefinitions::loadCombos));
    }

    public static void started(ServerStartedEvent event) {
        FlavorData.setServer(RecipeFlavorResolver.resolve(event.getServer()));
    }

    public static void stopped(ServerStoppedEvent event) {
        FlavorData.setServer(java.util.Map.of());
    }

    public static void sync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null || FlavorData.serverSnapshot().isEmpty()) {
            FlavorData.setServer(RecipeFlavorResolver.resolve(event.getPlayerList().getServer()));
        }
        var chunks = FlavorSyncPayload.chunks(FlavorData.serverSnapshot());
        var handbook = HandbookSyncPayload.snapshot();
        event.getRelevantPlayers().forEach(player -> {
            chunks.forEach(chunk -> PacketDistributor.sendToPlayer(player, chunk));
            PacketDistributor.sendToPlayer(player, handbook);
            FoodDiscovery.sync(player);
        });
    }
}
