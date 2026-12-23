package com.ashalex.cinematics.api;

import com.ashalex.cinematics.data.Codecs;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public record Target(Kind kind, int entityId, Vec3 pos, Vec3 offset) {

    public enum Kind implements StringRepresentable {
        POINT("point"),
        ENTITY("entity"),
        SOURCE("source"),
        ORIGIN("origin");

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        private final String name;

        Kind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private static final Codec<Target> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Kind.CODEC.fieldOf("from").forGetter(Target::kind),
            Codec.INT.optionalFieldOf("entity", -1).forGetter(Target::entityId),
            Codecs.POSITION.optionalFieldOf("pos", Vec3.ZERO).forGetter(Target::pos),
            Codecs.POSITION.optionalFieldOf("offset", Vec3.ZERO).forGetter(Target::offset)
    ).apply(instance, Target::new));

    private static final Codec<Target> SHORT_CODEC = Codec.either(Codec.STRING, Codecs.POSITION)
            .comapFlatMap(Target::fromShort, target -> Either.right(target.pos()));

    public static final Codec<Target> CODEC = Codec.withAlternative(FULL_CODEC, SHORT_CODEC);

    public static Target of(Entity entity) {
        return new Target(Kind.ENTITY, entity.getId(), entity.position(), Vec3.ZERO);
    }

    public static Target of(Vec3 pos) {
        return new Target(Kind.POINT, -1, pos, Vec3.ZERO);
    }

    public static Target source() {
        return new Target(Kind.SOURCE, -1, Vec3.ZERO, Vec3.ZERO);
    }

    public static Target origin() {
        return new Target(Kind.ORIGIN, -1, Vec3.ZERO, Vec3.ZERO);
    }

    public Target offset(double x, double y, double z) {
        return new Target(kind, entityId, pos, offset.add(x, y, z));
    }

    private static DataResult<Target> fromShort(Either<String, Vec3> value) {
        return value.map(
                name -> switch (name) {
                    case "source" -> DataResult.success(source());
                    case "origin" -> DataResult.success(origin());
                    default -> DataResult.error(() -> "Unknown target '" + name + "'. Use \"source\", \"origin\" or [x, y, z]");
                },
                pos -> DataResult.success(of(pos))
        );
    }
}
