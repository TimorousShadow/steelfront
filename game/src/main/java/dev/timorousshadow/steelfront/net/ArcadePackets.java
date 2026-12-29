package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.arcade.Arcade;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class ArcadePackets {
    public enum Act { SCORES, SCORE, SEEK, SHUFFLE, FIRE, SWEEP, LEAVE }

    private ArcadePackets() {
    }

    public record Order(BlockPos desk, Act act, int game, int value) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(desk).writeEnum(act).writeVarInt(game).writeVarInt(value);
        }

        public static Order read(FriendlyByteBuf buf) {
            return new Order(buf.readBlockPos(), buf.readEnum(Act.class), buf.readVarInt(), buf.readVarInt());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record View(CompoundTag tag) {
        public static Consumer<View> listener = packet -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeNbt(tag);
        }

        public static View read(FriendlyByteBuf buf) {
            return new View(buf.readNbt());
        }

        public void handle() {
            listener.accept(this);
        }
    }
}
