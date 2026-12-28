package dev.timorousshadow.steelfront.net;

import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;

public record LinkPacket(String url) {
    public static Consumer<LinkPacket> listener = p -> {
    };

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(url, 200);
    }

    public static LinkPacket read(FriendlyByteBuf buf) {
        return new LinkPacket(buf.readUtf(200));
    }

    public void handle() {
        listener.accept(this);
    }
}
