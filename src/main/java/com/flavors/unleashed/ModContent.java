package com.flavors.unleashed;

import com.flavors.unleashed.item.FlavorHandbookItem;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModContent {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FlavorsUnleashed.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FlavorsUnleashed.MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, FlavorsUnleashed.MODID);

    public static final DeferredItem<FlavorHandbookItem> HANDBOOK = ITEMS.register("flavor_handbook",
            () -> new FlavorHandbookItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("flavors",
            () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.flavors_unleashed"))
                    .icon(() -> new ItemStack(HANDBOOK.get()))
                    .displayItems((parameters, output) -> output.accept(HANDBOOK.get())).build());

    private static final Codec<Set<ResourceLocation>> DISCOVERY_CODEC = ResourceLocation.CODEC.listOf()
            .xmap(Set::copyOf, ids -> ids.stream().sorted().toList());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Set<ResourceLocation>>> DISCOVERED =
            ATTACHMENTS.register("discovered_foods", () -> AttachmentType.<Set<ResourceLocation>>builder(() -> Set.<ResourceLocation>of())
                    .serialize(DISCOVERY_CODEC).copyOnDeath().build());

    private ModContent() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
        ATTACHMENTS.register(bus);
    }
}
