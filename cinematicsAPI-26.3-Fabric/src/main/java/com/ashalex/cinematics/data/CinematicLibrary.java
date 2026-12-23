package com.ashalex.cinematics.data;

import com.ashalex.cinematics.timeline.Timeline;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class CinematicLibrary extends SimpleJsonResourceReloadListener<Timeline> {

    public static final CinematicLibrary INSTANCE = new CinematicLibrary();

    private volatile Map<Identifier, Timeline> timelines = Map.of();

    private CinematicLibrary() {
        super(Timeline.CODEC, FileToIdConverter.json("cinematics"));
    }

    public Optional<Timeline> find(Identifier id) {
        return Optional.ofNullable(timelines.get(id));
    }

    public Set<Identifier> ids() {
        return timelines.keySet();
    }

    @Override
    protected void apply(Map<Identifier, Timeline> loaded, ResourceManager manager, ProfilerFiller profiler) {
        timelines = Map.copyOf(loaded);
    }
}
