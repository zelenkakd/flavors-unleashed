package com.flavors.unleashed.handbook;

import com.flavors.unleashed.ModContent;
import com.flavors.unleashed.flavor.FlavorData;
import com.flavors.unleashed.network.DiscoveryPayload;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class FoodDiscovery {
    private FoodDiscovery() {}

    public static void onConsume(LivingEntity entity, ItemStack stack) {
        if (!(entity instanceof ServerPlayer player) || !stack.has(DataComponents.FOOD)
                || FlavorData.isPotion(stack) || FlavorData.serverProfile(stack).levels().isEmpty()) return;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        Set<ResourceLocation> known = player.getData(ModContent.DISCOVERED);
        if (known.contains(id)) return;
        Set<ResourceLocation> updated = new HashSet<>(known);
        updated.add(id);
        player.setData(ModContent.DISCOVERED, Set.copyOf(updated));
        player.getServer().getPlayerList().saveAll();
        PacketDistributor.sendToPlayer(player, new DiscoveryPayload(false, Set.of(id)));
        player.displayClientMessage(Component.translatable("handbook.discovery.added"), true);
    }

    public static void sync(ServerPlayer player) {
        Set<ResourceLocation> known = player.getData(ModContent.DISCOVERED);
        var ids = known.stream().sorted().toList();
        if (ids.isEmpty()) {
            PacketDistributor.sendToPlayer(player, new DiscoveryPayload(true, Set.of()));
            return;
        }
        for (int i = 0; i < ids.size(); i += 256) {
            PacketDistributor.sendToPlayer(player, new DiscoveryPayload(i == 0,
                    Set.copyOf(ids.subList(i, Math.min(i + 256, ids.size())))));
        }
    }

    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
}
