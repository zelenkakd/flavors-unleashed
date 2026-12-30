package com.flavors.unleashed.network;

import com.flavors.unleashed.handbook.HandbookClientData;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record DiscoveryPayload(boolean reset, Set<ResourceLocation> ids) implements CustomPacketPayload {
    public static final Type<DiscoveryPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("flavors_unleashed", "discoveries"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DiscoveryPayload> CODEC = new StreamCodec<>() {
        @Override
        public DiscoveryPayload decode(RegistryFriendlyByteBuf buf) {
            boolean reset = buf.readBoolean();
            int count = buf.readVarInt();
            if (count < 0 || count > 256) throw new IllegalArgumentException("Invalid discovery count");
            Set<ResourceLocation> ids = new HashSet<>();
            for (int i = 0; i < count; i++) ids.add(buf.readResourceLocation());
            return new DiscoveryPayload(reset, Set.copyOf(ids));
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, DiscoveryPayload payload) {
            buf.writeBoolean(payload.reset);
            buf.writeVarInt(payload.ids.size());
            payload.ids.forEach(buf::writeResourceLocation);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (payload, context) ->
                context.enqueueWork(() -> HandbookClientData.discover(payload.reset, payload.ids)));
    }
}
