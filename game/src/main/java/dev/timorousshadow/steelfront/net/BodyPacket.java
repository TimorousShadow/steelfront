package dev.timorousshadow.steelfront.net;

import net.minecraft.network.FriendlyByteBuf;

public record BodyPacket(float water, float warmth, float infection, float dust, int down, int revive, boolean thin, boolean loud, boolean on) {
    public static BodyPacket last = new BodyPacket(20, 0, 0, 0, 0, 0, false, false, false);

    public void write(FriendlyByteBuf buf) {
        buf.writeFloat(water).writeFloat(warmth).writeFloat(infection).writeFloat(dust);
        buf.writeVarInt(down).writeVarInt(revive);
        buf.writeBoolean(thin).writeBoolean(loud).writeBoolean(on);
    }

    public static BodyPacket read(FriendlyByteBuf buf) {
        return new BodyPacket(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }

    public void handle() {
        last = this;
    }
}
