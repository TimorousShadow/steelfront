package dev.timorousshadow.steelfront.net;

import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public record FeedPacket(String killer, int from, ItemStack tool, String how, String victim, int to, int range, boolean head) {
    public static final int NONE = 0, PLAYER = 1, CREATURE = 2;
    public static Consumer<FeedPacket> listener = packet -> {
    };

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(killer, 64).writeVarInt(from).writeItem(tool).writeUtf(how, 64).writeUtf(victim, 64).writeVarInt(to).writeVarInt(range).writeBoolean(head);
    }

    public static FeedPacket read(FriendlyByteBuf buf) {
        return new FeedPacket(buf.readUtf(64), buf.readVarInt(), buf.readItem(), buf.readUtf(64), buf.readUtf(64), buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
    }

    public void handle() {
        listener.accept(this);
    }
}
