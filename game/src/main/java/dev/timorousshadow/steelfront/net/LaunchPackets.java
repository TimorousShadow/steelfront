package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.launch.LaunchControl;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class LaunchPackets {
    public enum Act { LOOK, RAISE, LAUNCH, ABORT }

    public record Check(String name, String value, boolean ok) {
    }

    public record Mark(UUID id, String name, String problem) {
    }

    private LaunchPackets() {
    }

    public record Order(BlockPos desk, Act act, UUID target, boolean aimed, int x, int z) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(desk).writeEnum(act).writeUUID(target).writeInt(x).writeInt(z);
            buf.writeBoolean(aimed);
        }

        public static Order read(FriendlyByteBuf buf) {
            BlockPos desk = buf.readBlockPos();
            Act act = buf.readEnum(Act.class);
            UUID target = buf.readUUID();
            int x = buf.readInt();
            int z = buf.readInt();
            return new Order(desk, act, target, buf.readBoolean(), x, z);
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Desk(BlockPos desk, int step, int left, boolean open, boolean stalled, boolean allowed, List<Check> checks, List<Mark> marks, String note) {
        public static Consumer<Desk> listener = packet -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(desk).writeVarInt(step).writeVarInt(left).writeBoolean(open);
            buf.writeBoolean(stalled).writeBoolean(allowed);
            buf.writeCollection(checks, (b, c) -> b.writeUtf(c.name).writeUtf(c.value).writeBoolean(c.ok));
            buf.writeCollection(marks, (b, m) -> b.writeUUID(m.id).writeUtf(m.name).writeUtf(m.problem));
            buf.writeUtf(note);
        }

        public static Desk read(FriendlyByteBuf buf) {
            return new Desk(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                buf.readList(b -> new Check(b.readUtf(), b.readUtf(), b.readBoolean())), buf.readList(b -> new Mark(b.readUUID(), b.readUtf(), b.readUtf())), buf.readUtf());
        }

        public void handle() {
            listener.accept(this);
        }
    }
}
