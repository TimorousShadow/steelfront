package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.panel.DevServer;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class DevPackets {
    public enum Order { WATCH, STOP, HEAL, CLEAR_RADIATION, CHARGE, CLEAR_SHOTS, DAY }

    public record Ask(Order order) {
        public void write(FriendlyByteBuf buf) {
            buf.writeEnum(order);
        }

        public static Ask read(FriendlyByteBuf buf) {
            return new Ask(buf.readEnum(Order.class));
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Zone(float x, float z, float radius, float strength) {
    }

    public record Leak(BlockPos pos, float leak, float heat) {
    }

    public record Data(boolean allowed, float tick, int entities, int vehicles, int shots, int chunks, int cx, int cz, byte[] oil, List<Zone> zones, List<Leak> leaks, List<String> look) {
        public static Consumer<Data> listener = d -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeBoolean(allowed).writeFloat(tick);
            buf.writeVarInt(entities).writeVarInt(vehicles).writeVarInt(shots).writeVarInt(chunks).writeVarInt(cx).writeVarInt(cz).writeByteArray(oil);
            buf.writeCollection(zones, (b, z) -> b.writeFloat(z.x).writeFloat(z.z).writeFloat(z.radius).writeFloat(z.strength));
            buf.writeCollection(leaks, (b, l) -> b.writeBlockPos(l.pos).writeFloat(l.leak).writeFloat(l.heat));
            buf.writeCollection(look, FriendlyByteBuf::writeUtf);
        }

        public static Data read(FriendlyByteBuf buf) {
            return new Data(buf.readBoolean(), buf.readFloat(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readByteArray(1024),
                buf.readList(b -> new Zone(b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat())), buf.readList(b -> new Leak(b.readBlockPos(), b.readFloat(), b.readFloat())), buf.readList(FriendlyByteBuf::readUtf));
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Trace(int shot, Vec3 from, Vec3 to, float blast, String label) {
        public static Consumer<Trace> listener = t -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(shot);
            for (Vec3 v : new Vec3[]{from, to}) {
                buf.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
            }
            buf.writeFloat(blast);
            buf.writeUtf(label);
        }

        public static Trace read(FriendlyByteBuf buf) {
            return new Trace(buf.readVarInt(), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readFloat(), buf.readUtf());
        }

        public void handle() {
            listener.accept(this);
        }
    }

    private DevPackets() {
    }
}
