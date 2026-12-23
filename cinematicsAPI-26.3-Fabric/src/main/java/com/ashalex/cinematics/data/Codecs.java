package com.ashalex.cinematics.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.world.phys.Vec3;

public final class Codecs {

    private static final double MAX_COORDINATE = 32_000_000.0;

    public static final Codec<Float> TICKS = Codec.withAlternative(
            Codec.FLOAT, Codec.STRING.comapFlatMap(Codecs::parseTicks, String::valueOf)
    ).validate(Codecs::checkTicks);

    public static final Codec<Vec3> POSITION = Vec3.CODEC.validate(Codecs::checkPosition);

    private static DataResult<Vec3> checkPosition(Vec3 pos) {
        boolean fine = Math.abs(pos.x) <= MAX_COORDINATE && Math.abs(pos.y) <= MAX_COORDINATE && Math.abs(pos.z) <= MAX_COORDINATE;
        return fine ? DataResult.success(pos) : DataResult.error(() -> "Position is outside of any world: " + pos);
    }

    private static DataResult<Float> parseTicks(String text) {
        try {
            if (text.endsWith("s")) {
                return DataResult.success(Float.parseFloat(text.substring(0, text.length() - 1)) * 20f);
            }
            if (text.endsWith("t")) {
                return DataResult.success(Float.parseFloat(text.substring(0, text.length() - 1)));
            }
            return DataResult.success(Float.parseFloat(text));
        } catch (NumberFormatException e) {
            return DataResult.error(() -> "Not a time: '" + text + "'. Use 20, \"20t\" or \"1.5s\"");
        }
    }

    private static DataResult<Float> checkTicks(float ticks) {
        if (ticks >= 0f && Float.isFinite(ticks)) return DataResult.success(ticks);
        return DataResult.error(() -> "Time must be zero or more, got " + ticks);
    }

    private Codecs() {}
}
