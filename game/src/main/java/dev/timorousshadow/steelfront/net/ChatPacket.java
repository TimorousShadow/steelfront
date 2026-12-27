package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.faction.FactionEvents;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public record ChatPacket(FactionEvents.Channel channel, UUID from, Component line) {
    public static Consumer<ChatPacket> listener = p -> {
    };

    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(channel).writeUUID(from).writeComponent(line);
    }

    public static ChatPacket read(FriendlyByteBuf buf) {
        return new ChatPacket(buf.readEnum(FactionEvents.Channel.class), buf.readUUID(), buf.readComponent());
    }

    public void handle() {
        listener.accept(this);
    }

    public record Talk(FactionEvents.Channel channel) {
        public void write(FriendlyByteBuf buf) {
            buf.writeEnum(channel);
        }

        public static Talk read(FriendlyByteBuf buf) {
            return new Talk(buf.readEnum(FactionEvents.Channel.class));
        }

        public void handle(ServerPlayer player) {
    }
    }
}
