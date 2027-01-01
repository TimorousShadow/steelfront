package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.relic.RelicState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;
import java.util.function.Consumer;

public final class RelicPackets {
    private RelicPackets() {
    }

    public record State(UUID player, int mask) {
        public static Consumer<UUID> changed = id -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeUUID(player).writeVarInt(mask);
        }

        public static State read(FriendlyByteBuf buf) {
            return new State(buf.readUUID(), buf.readVarInt());
        }

        public void handle() {
            int old = RelicState.CLIENT.getOrDefault(player, 0);
            if (mask == 0) {
                RelicState.CLIENT.remove(player);
            } else {
                RelicState.CLIENT.put(player, mask);
            }
            if (((old ^ mask) & RelicState.SUIT) != 0) {
                RelicState.SINCE.put(player, System.currentTimeMillis());
            }
            if (old != mask) {
                changed.accept(player);
            }
        }
    }

    public record Fx(Kind kind, Vec3 from, Vec3 to, float size, int life, int colour) {
        public enum Kind { BEAM, BOLT, RING, SHIELD, DOME, FIRE, BURST, ERUPT, STRIKE, NOVA, PIERCE, SUCK, HOVER, FALL, PUFF, SPLASH, ANVIL }

        public static Consumer<Fx> listener = fx -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeEnum(kind);
            for (Vec3 v : new Vec3[]{from, to}) {
                buf.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
            }
            buf.writeFloat(size);
            buf.writeVarInt(life).writeInt(colour);
        }

        public static Fx read(FriendlyByteBuf buf) {
            return new Fx(buf.readEnum(Kind.class), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readFloat(), buf.readVarInt(), buf.readInt());
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Verdict(String name) {
        public static Consumer<String> listener = name -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(name);
        }

        public static Verdict read(FriendlyByteBuf buf) {
            return new Verdict(buf.readUtf(32));
        }

        public void handle() {
            listener.accept(name);
        }
    }

    public record Cast(int index) {
        public void write(FriendlyByteBuf buf) {
            buf.writeByte(index);
        }

        public static Cast read(FriendlyByteBuf buf) {
            return new Cast(buf.readByte());
        }

        public void handle(net.minecraft.server.level.ServerPlayer player) {
    }
    }

    public record Ready(String id, int index, int ticks) {
        public interface Listener {
            void ready(String id, int index, int ticks);
        }

        public static Listener listener = (id, index, ticks) -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(id).writeVarInt(index).writeVarInt(ticks);
        }

        public static Ready read(FriendlyByteBuf buf) {
            return new Ready(buf.readUtf(32), buf.readVarInt(), buf.readVarInt());
        }

        public void handle() {
            listener.ready(id, index, ticks);
        }
    }
}
