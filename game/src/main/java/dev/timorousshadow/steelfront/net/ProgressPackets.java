package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.quest.Progress;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class ProgressPackets {
    private ProgressPackets() {
    }

    public record Order(int node) {
        public void write(FriendlyByteBuf buf) {
            buf.writeInt(node);
        }

        public static Order read(FriendlyByteBuf buf) {
            return new Order(buf.readInt());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record View(int tab, CompoundTag tag) {
        public static Consumer<View> listener = packet -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeInt(tab);
            buf.writeNbt(tag);
        }

        public static View read(FriendlyByteBuf buf) {
            return new View(buf.readInt(), buf.readNbt());
        }

        public void handle() {
            listener.accept(this);
        }
    }
}
