package com.ashalex.cinematics.timeline;

import com.ashalex.cinematics.api.Target;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class Scene {

    private record Seen(Vec3 feet, float eyeHeight) {}

    private final @Nullable Level level;
    private final @Nullable Target source;
    private final Vec3 origin;
    private final Map<Integer, Seen> lastSeen = new HashMap<>();

    public Scene(@Nullable Level level, @Nullable Target source, Vec3 origin) {
        this.level = level;
        this.source = source;
        this.origin = origin;
    }

    public @Nullable Target source() {
        return source;
    }

    public Vec3 origin() {
        return origin;
    }

    public Vec3 feet(Target target, float partialTick) {
        return find(target, partialTick).feet().add(target.offset());
    }

    public Vec3 eyes(Target target, float partialTick) {
        Seen seen = find(target, partialTick);
        return seen.feet().add(0, seen.eyeHeight(), 0).add(target.offset());
    }

    private Seen find(Target target, float partialTick) {
        return switch (target.kind()) {
            case POINT -> at(target.pos());
            case ORIGIN -> at(origin);
            case SOURCE -> source == null ? at(origin) : find(source, partialTick);
            case ENTITY -> findEntity(target, partialTick);
        };
    }

    private Seen findEntity(Target target, float partialTick) {
        Entity entity = level == null ? null : level.getEntity(target.entityId());
        if (entity == null || entity.isRemoved()) {
            return lastSeen.getOrDefault(target.entityId(), at(target.pos()));
        }
        Seen seen = new Seen(entity.getPosition(partialTick), entity.getEyeHeight());
        lastSeen.put(target.entityId(), seen);
        return seen;
    }

    private static Seen at(Vec3 pos) {
        return new Seen(pos, 0f);
    }
}
