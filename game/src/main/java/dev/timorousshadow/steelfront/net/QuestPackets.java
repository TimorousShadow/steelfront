package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.quest.Quests;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class QuestPackets {
    public enum Act { LOOK, START, SKIP, DELIVER, NEXT }

    private QuestPackets() {
    }

    public record Order(Act act, int which) {
        public void write(FriendlyByteBuf buf) {
            buf.writeEnum(act).writeInt(which);
        }

        public static Order read(FriendlyByteBuf buf) {
            return new Order(buf.readEnum(Act.class), buf.readInt());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record View(String open, CompoundTag tag) {
        public static Consumer<View> listener = packet -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(open, 16).writeNbt(tag);
        }

        public static View read(FriendlyByteBuf buf) {
            return new View(buf.readUtf(16), buf.readNbt());
        }

        public void handle() {
            listener.accept(this);
        }
    }
}
