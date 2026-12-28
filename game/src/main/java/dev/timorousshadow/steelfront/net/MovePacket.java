package dev.timorousshadow.steelfront.net;

import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;

public record MovePacket(int port, boolean dev) {
    public static Consumer<MovePacket> listener = packet -> {
    };

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(port).writeBoolean(dev);
    }

    public static MovePacket read(FriendlyByteBuf buf) {
        return new MovePacket(buf.readVarInt(), buf.readBoolean());
    }

    public void handle() {
        if (port > 1023 && port < 65536) {
            listener.accept(this);
        }
    }
}
