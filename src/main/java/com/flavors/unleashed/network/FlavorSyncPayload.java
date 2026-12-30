package com.flavors.unleashed.network;

import com.flavors.unleashed.flavor.FlavorData;
import com.flavors.unleashed.flavor.FlavorProfile;
import com.flavors.unleashed.tag.TasteFamily;
import com.flavors.unleashed.tag.TasteRules;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record FlavorSyncPayload(boolean first, boolean last, Map<ResourceLocation, FlavorProfile> profiles, TasteRules.Settings settings)
        implements CustomPacketPayload {
    public static final Type<FlavorSyncPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("flavors_unleashed", "profiles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FlavorSyncPayload> CODEC = new StreamCodec<>() {
        @Override
        public FlavorSyncPayload decode(RegistryFriendlyByteBuf buf) {
            boolean first = buf.readBoolean();
            boolean last = buf.readBoolean();
            TasteRules.Settings settings = TasteRules.Settings.fromFlags(buf.readVarInt());
            int count = buf.readVarInt();
            if (count < 0 || count > 256) throw new IllegalArgumentException("Invalid profile count");
            Map<ResourceLocation, FlavorProfile> profiles = new java.util.HashMap<>();
            for (int i = 0; i < count; i++) {
                ResourceLocation id = buf.readResourceLocation();
                int size = buf.readVarInt();
                if (size < 0 || size > TasteFamily.values().length) throw new IllegalArgumentException("Invalid flavor count");
                Map<TasteFamily, Integer> levels = new EnumMap<>(TasteFamily.class);
                for (int j = 0; j < size; j++) {
                    int ordinal = buf.readUnsignedByte();
                    int level = buf.readUnsignedByte();
                    if (ordinal >= TasteFamily.values().length || level < 1 || level > 3) throw new IllegalArgumentException("Invalid flavor");
                    levels.put(TasteFamily.values()[ordinal], level);
                }
                profiles.put(id, new FlavorProfile(levels));
            }
            return new FlavorSyncPayload(first, last, Map.copyOf(profiles), settings);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, FlavorSyncPayload payload) {
            buf.writeBoolean(payload.first);
            buf.writeBoolean(payload.last);
            buf.writeVarInt(payload.settings.flags());
            buf.writeVarInt(payload.profiles.size());
            payload.profiles.forEach((id, profile) -> {
                buf.writeResourceLocation(id);
                buf.writeVarInt(profile.levels().size());
                profile.levels().forEach((family, level) -> {
                    buf.writeByte(family.ordinal());
                    buf.writeByte(level);
                });
            });
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToClient(TYPE, CODEC, (payload, context) ->
                context.enqueueWork(() -> FlavorData.acceptChunk(payload.first, payload.last, payload.profiles, payload.settings)));
    }

    public static List<FlavorSyncPayload> chunks(Map<ResourceLocation, FlavorProfile> profiles) {
        List<Map.Entry<ResourceLocation, FlavorProfile>> entries = new ArrayList<>(profiles.entrySet());
        List<FlavorSyncPayload> chunks = new ArrayList<>();
        TasteRules.Settings settings = TasteRules.configuredSettings();
        if (entries.isEmpty()) return List.of(new FlavorSyncPayload(true, true, Map.of(), settings));
        for (int i = 0; i < entries.size(); i += 256) {
            Map<ResourceLocation, FlavorProfile> part = new java.util.HashMap<>();
            for (int j = i; j < Math.min(i + 256, entries.size()); j++) {
                var entry = entries.get(j);
                part.put(entry.getKey(), entry.getValue());
            }
            chunks.add(new FlavorSyncPayload(i == 0, i + 256 >= entries.size(), Map.copyOf(part), settings));
        }
        return List.copyOf(chunks);
    }
}
