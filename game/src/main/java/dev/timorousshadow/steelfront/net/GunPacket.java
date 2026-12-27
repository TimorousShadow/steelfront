package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.item.GunItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public record GunPacket(Kind kind, boolean aiming) {
    public enum Kind { FIRE, RELOAD, MODE }

    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(kind).writeBoolean(aiming);
    }

    public static GunPacket read(FriendlyByteBuf buf) {
        return new GunPacket(buf.readEnum(Kind.class), buf.readBoolean());
    }

    public void handle(ServerPlayer player) {
    }
}
