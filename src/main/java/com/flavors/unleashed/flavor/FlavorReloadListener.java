package com.flavors.unleashed.flavor;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

public final class FlavorReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new Gson();
    private final Consumer<Map<ResourceLocation, JsonElement>> loader;

    public FlavorReloadListener(String directory, Consumer<Map<ResourceLocation, JsonElement>> loader) {
        super(GSON, directory);
        this.loader = loader;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        loader.accept(files);
    }
}
