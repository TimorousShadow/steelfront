package dev.timorousshadow.steelfront.net;

import net.minecraft.network.FriendlyByteBuf;

public record StaffPacket(boolean duty, boolean hidden, String watching) {
    public static StaffPacket now = new StaffPacket(false, false, "");

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(duty).writeBoolean(hidden);
        buf.writeUtf(watching, 64);
    }

    public static StaffPacket read(FriendlyByteBuf buf) {
        return new StaffPacket(buf.readBoolean(), buf.readBoolean(), buf.readUtf(64));
    }

    public void handle() {
        now = this;
    }
}
