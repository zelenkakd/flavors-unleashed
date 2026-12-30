package com.flavors.unleashed.network;

import com.flavors.unleashed.flavor.FlavorCombo;
import com.flavors.unleashed.flavor.FlavorDefinitions;
import com.flavors.unleashed.handbook.HandbookClientData;
import com.flavors.unleashed.handbook.HandbookMechanics;
import com.flavors.unleashed.tag.TasteFamily;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record HandbookSyncPayload(List<FlavorCombo> combos, Map<TasteFamily, List<List<HandbookMechanics.Line>>> mechanics)
        implements CustomPacketPayload {
    public static final Type<HandbookSyncPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("flavors_unleashed", "handbook"));
    public static final StreamCodec<RegistryFriendlyByteBuf, HandbookSyncPayload> CODEC = new StreamCodec<>() {
        @Override
        public HandbookSyncPayload decode(RegistryFriendlyByteBuf buf) {
            int count = bounded(buf.readVarInt(), 1024);
            List<FlavorCombo> combos = new ArrayList<>();
            for (int i = 0; i < count; i++) combos.add(readCombo(buf));
            Map<TasteFamily, List<List<HandbookMechanics.Line>>> mechanics = new EnumMap<>(TasteFamily.class);
            for (TasteFamily family : TasteFamily.values()) {
                List<List<HandbookMechanics.Line>> tiers = new ArrayList<>();
                for (int t = 0; t < 3; t++) {
                    int size = bounded(buf.readVarInt(), 16);
                    List<HandbookMechanics.Line> lines = new ArrayList<>();
                    for (int j = 0; j < size; j++) {
                        var kind = HandbookMechanics.Kind.values()[bounded(buf.readUnsignedByte(), HandbookMechanics.Kind.values().length - 1)];
                        ResourceLocation effect = kind == HandbookMechanics.Kind.EFFECT ? buf.readResourceLocation() : null;
                        lines.add(new HandbookMechanics.Line(kind, effect, buf.readVarInt(), buf.readVarInt(), buf.readDouble()));
                    }
                    tiers.add(List.copyOf(lines));
                }
                mechanics.put(family, List.copyOf(tiers));
            }
            return new HandbookSyncPayload(List.copyOf(combos), Map.copyOf(mechanics));
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, HandbookSyncPayload payload) {
            buf.writeVarInt(payload.combos.size());
            payload.combos.forEach(c -> writeCombo(buf, c));
            for (TasteFamily family : TasteFamily.values()) {
                for (var lines : payload.mechanics.get(family)) {
                    buf.writeVarInt(lines.size());
                    for (var line : lines) {
                        buf.writeByte(line.kind().ordinal());
                        if (line.kind() == HandbookMechanics.Kind.EFFECT) buf.writeResourceLocation(line.effect());
                        buf.writeVarInt(line.ticks());
                        buf.writeVarInt(line.amplifier());
                        buf.writeDouble(line.amount());
                    }
                }
            }
        }
    };

    private static int bounded(int value, int max) {
        if (value < 0 || value > max) throw new IllegalArgumentException("Invalid handbook data");
        return value;
    }

    private static TasteFamily family(RegistryFriendlyByteBuf buf) {
        return TasteFamily.values()[bounded(buf.readUnsignedByte(), TasteFamily.values().length - 1)];
    }

    private static Map<TasteFamily, Integer> readRequirements(RegistryFriendlyByteBuf buf) {
        int count = bounded(buf.readVarInt(), TasteFamily.values().length);
        Map<TasteFamily, Integer> result = new EnumMap<>(TasteFamily.class);
        for (int i = 0; i < count; i++) result.put(family(buf), bounded(buf.readUnsignedByte(), 3));
        return Map.copyOf(result);
    }

    private static void writeRequirements(RegistryFriendlyByteBuf buf, Map<TasteFamily, Integer> values) {
        buf.writeVarInt(values.size());
        values.forEach((family, level) -> { buf.writeByte(family.ordinal()); buf.writeByte(level); });
    }

    private static FlavorCombo readCombo(RegistryFriendlyByteBuf buf) {
        ResourceLocation id = buf.readResourceLocation();
        var requires = readRequirements(buf);
        int groups = bounded(buf.readVarInt(), 64);
        List<Map<TasteFamily, Integer>> any = new ArrayList<>();
        for (int i = 0; i < groups; i++) any.add(readRequirements(buf));
        int min = bounded(buf.readVarInt(), TasteFamily.values().length);
        int forbiddenCount = bounded(buf.readVarInt(), TasteFamily.values().length);
        Set<TasteFamily> forbidden = EnumSet.noneOf(TasteFamily.class);
        for (int i = 0; i < forbiddenCount; i++) forbidden.add(family(buf));
        int effectCount = bounded(buf.readVarInt(), 64);
        List<FlavorCombo.Effect> effects = new ArrayList<>();
        for (int i = 0; i < effectCount; i++) {
            ResourceLocation effectId = buf.readResourceLocation();
            Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.getHolder(effectId).orElseThrow();
            effects.add(new FlavorCombo.Effect(effect, buf.readVarInt(), buf.readVarInt()));
        }
        int reductions = bounded(buf.readVarInt(), 64);
        List<FlavorCombo.Reduction> cancels = new ArrayList<>();
        for (int i = 0; i < reductions; i++) {
            boolean isFlavor = buf.readBoolean();
            TasteFamily flavor = isFlavor ? family(buf) : null;
            ResourceLocation effect = isFlavor ? null : buf.readResourceLocation();
            cancels.add(new FlavorCombo.Reduction(flavor, effect, buf.readDouble()));
        }
        return new FlavorCombo(id, requires, List.copyOf(any), min, Set.copyOf(forbidden), List.copyOf(effects), List.copyOf(cancels));
    }

    private static void writeCombo(RegistryFriendlyByteBuf buf, FlavorCombo combo) {
        buf.writeResourceLocation(combo.id());
        writeRequirements(buf, combo.requires());
        buf.writeVarInt(combo.anyOf().size());
        combo.anyOf().forEach(group -> writeRequirements(buf, group));
        buf.writeVarInt(combo.minDistinct());
        buf.writeVarInt(combo.forbidden().size());
        combo.forbidden().forEach(f -> buf.writeByte(f.ordinal()));
        buf.writeVarInt(combo.effects().size());
        combo.effects().forEach(e -> {
            buf.writeResourceLocation(BuiltInRegistries.MOB_EFFECT.getKey(e.effect().value()));
            buf.writeVarInt(e.ticks());
            buf.writeVarInt(e.amplifier());
        });
        buf.writeVarInt(combo.cancels().size());
        combo.cancels().forEach(c -> {
            buf.writeBoolean(c.flavor() != null);
            if (c.flavor() != null) buf.writeByte(c.flavor().ordinal());
            else buf.writeResourceLocation(c.effect());
            buf.writeDouble(c.multiplier());
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (payload, context) ->
                context.enqueueWork(() -> HandbookClientData.setDefinitions(payload.combos, payload.mechanics)));
    }

    public static HandbookSyncPayload snapshot() {
        return new HandbookSyncPayload(FlavorDefinitions.combos(), HandbookMechanics.snapshot());
    }
}
