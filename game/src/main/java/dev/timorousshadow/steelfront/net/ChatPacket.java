package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.essentials.Talks;
import dev.timorousshadow.steelfront.faction.FactionEvents;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public record ChatPacket(FactionEvents.Channel channel, UUID from, Component line, int id, String author, String quote) {
    public static Consumer<ChatPacket> listener = p -> {
    };

    public ChatPacket(FactionEvents.Channel channel, UUID from, Component line) {
        this(channel, from, line, 0, "", "");
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(channel).writeUUID(from).writeComponent(line);
        buf.writeVarInt(id);
        buf.writeUtf(author, 32).writeUtf(quote, 96);
    }

    public static ChatPacket read(FriendlyByteBuf buf) {
        return new ChatPacket(buf.readEnum(FactionEvents.Channel.class), buf.readUUID(), buf.readComponent(), buf.readVarInt(), buf.readUtf(32), buf.readUtf(96));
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

    public record Typing(boolean on) {
        public void write(FriendlyByteBuf buf) {
            buf.writeBoolean(on);
        }

        public static Typing read(FriendlyByteBuf buf) {
            return new Typing(buf.readBoolean());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Typist(UUID who, String name, FactionEvents.Channel channel, boolean on) {
        public static Consumer<Typist> listener = p -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeUUID(who).writeUtf(name, 16).writeEnum(channel);
            buf.writeBoolean(on);
        }

        public static Typist read(FriendlyByteBuf buf) {
            return new Typist(buf.readUUID(), buf.readUtf(16), buf.readEnum(FactionEvents.Channel.class), buf.readBoolean());
        }

        public void handle() {
            listener.accept(this);
        }
    }

    public record Answer(int id) {
        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(id);
        }

        public static Answer read(FriendlyByteBuf buf) {
            return new Answer(buf.readVarInt());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record React(int id, int emote) {
        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(id);
            buf.writeByte(emote);
        }

        public static React read(FriendlyByteBuf buf) {
            return new React(buf.readVarInt(), buf.readByte());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Mark(int emote, int count, boolean mine) {
    }

    public record Marks(int id, List<Mark> all) {
        public static Consumer<Marks> listener = p -> {
        };

        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(id);
            buf.writeCollection(all, (b, m) -> b.writeByte(m.emote).writeShort(m.count).writeBoolean(m.mine));
        }

        public static Marks read(FriendlyByteBuf buf) {
            return new Marks(buf.readVarInt(), buf.readList(b -> new Mark(b.readByte(), b.readShort(), b.readBoolean())));
        }

        public void handle() {
            listener.accept(this);
        }
    }
}
