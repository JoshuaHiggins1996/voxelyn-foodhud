package net.voxelyn.foodhud;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** What the server tells a client that has this mod. All three go from server to client only. */
public final class SyncPayloads {
    private SyncPayloads() {}

    /** The player's saturation. Vanilla only sends it along with health and hunger changes. */
    public record Saturation(float saturation) implements CustomPacketPayload {
        public static final Type<Saturation> TYPE = new Type<>(FoodHud.id("saturation"));
        public static final StreamCodec<ByteBuf, Saturation> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.FLOAT, Saturation::saturation, Saturation::new);

        @Override
        public Type<Saturation> type() {
            return TYPE;
        }
    }

    /** The player's exhaustion, 0 to 4. Vanilla never sends it. */
    public record Exhaustion(float exhaustion) implements CustomPacketPayload {
        public static final Type<Exhaustion> TYPE = new Type<>(FoodHud.id("exhaustion"));
        public static final StreamCodec<ByteBuf, Exhaustion> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.FLOAT, Exhaustion::exhaustion, Exhaustion::new);

        @Override
        public Type<Exhaustion> type() {
            return TYPE;
        }
    }

    /** Whether the natural regeneration game rule is on, which the health estimate depends on. */
    public record NaturalRegeneration(boolean enabled) implements CustomPacketPayload {
        public static final Type<NaturalRegeneration> TYPE = new Type<>(FoodHud.id("natural_regeneration"));
        public static final StreamCodec<ByteBuf, NaturalRegeneration> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, NaturalRegeneration::enabled, NaturalRegeneration::new);

        @Override
        public Type<NaturalRegeneration> type() {
            return TYPE;
        }
    }
}
