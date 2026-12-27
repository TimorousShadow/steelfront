package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.economy.Teller;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public final class DeskPackets {
    private DeskPackets() {
    }

    public record Order(String act, String who, String text, long a, long b, int c) {
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(act, 32).writeUtf(who, 80).writeUtf(text, 160).writeLong(a).writeLong(b);
            buf.writeVarInt(c);
        }

        public static Order read(FriendlyByteBuf buf) {
            return new Order(buf.readUtf(32), buf.readUtf(80), buf.readUtf(160), buf.readLong(), buf.readLong(), buf.readVarInt());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record View(String kind, String open, String said, boolean good, String json) {
        public static Consumer<View> listener = packet -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(kind).writeUtf(open).writeUtf(said).writeBoolean(good);
            buf.writeUtf(json, 1 << 18);
        }

        public static View read(FriendlyByteBuf buf) {
            return new View(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readBoolean(), buf.readUtf(1 << 18));
        }

        public void handle() {
            listener.accept(this);
        }
    }
}
