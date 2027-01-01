package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.tech.ComputerEntity;
import dev.timorousshadow.steelfront.tech.Computing;
import dev.timorousshadow.steelfront.tech.ScreenEntity;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class TechPackets {
    public enum Act { LOOK, SWITCH, ALL_OFF, ALL_ON, START, STOP, ADD, REMOVE, NOTES }

    public enum Break { LOOK, BREACH, GUESS, PAYLOAD, PURGE, SWITCH, LINES_OFF, LINES_ON, ROBOT, ROBOTS_WAIT, ROBOTS_WORK, EJECT, FIT, UNFIT, TOGGLE, NOTICE }

    private TechPackets() {
    }

    public record Order(BlockPos desk, Act act, BlockPos at, int a, int b, int c, int d, String text) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(desk).writeEnum(act).writeBlockPos(at).writeInt(a).writeInt(b).writeInt(c).writeInt(d);
            buf.writeUtf(text, ComputerEntity.NOTES);
        }

        public static Order read(FriendlyByteBuf buf) {
            return new Order(buf.readBlockPos(), buf.readEnum(Act.class), buf.readBlockPos(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readUtf(ComputerEntity.NOTES));
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Write(BlockPos at, List<String> lines, int colour) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(at).writeVarInt(colour);
            for (int i = 0; i < ScreenEntity.LINES; i++) {
                buf.writeUtf(lines.get(i), ScreenEntity.LONG);
            }
        }

        public static Write read(FriendlyByteBuf buf) {
            BlockPos at = buf.readBlockPos();
            int colour = buf.readVarInt();
            return new Write(at, List.of(buf.readUtf(ScreenEntity.LONG), buf.readUtf(ScreenEntity.LONG), buf.readUtf(ScreenEntity.LONG), buf.readUtf(ScreenEntity.LONG)), colour);
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record View(BlockPos desk, CompoundTag tag) {
        public static Consumer<View> listener = packet -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(desk).writeNbt(tag);
        }

        public static View read(FriendlyByteBuf buf) {
            return new View(buf.readBlockPos(), buf.readNbt());
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Hack(BlockPos at, Break act, java.util.UUID target, int value, String text) {
        public Hack(BlockPos at, Break act, java.util.UUID target, int value) {
            this(at, act, target, value, "");
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(at).writeEnum(act).writeUUID(target).writeInt(value);
            buf.writeUtf(text, 200);
        }

        public static Hack read(FriendlyByteBuf buf) {
            return new Hack(buf.readBlockPos(), buf.readEnum(Break.class), buf.readUUID(), buf.readInt(), buf.readUtf(200));
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Trace(BlockPos at, CompoundTag tag) {
        public static Consumer<Trace> listener = packet -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(at).writeNbt(tag);
        }

        public static Trace read(FriendlyByteBuf buf) {
            return new Trace(buf.readBlockPos(), buf.readNbt());
        }

        public void handle() {
            listener.accept(this);
        }
    }
}
