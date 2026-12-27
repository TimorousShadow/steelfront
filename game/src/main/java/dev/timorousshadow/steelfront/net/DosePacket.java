package dev.timorousshadow.steelfront.net;

import net.minecraft.network.FriendlyByteBuf;

public record DosePacket(float rate, float dose) {
    public static DosePacket last = new DosePacket(0, 0);

    public void write(FriendlyByteBuf buf) {
        buf.writeFloat(rate).writeFloat(dose);
    }

    public static DosePacket read(FriendlyByteBuf buf) {
        return new DosePacket(buf.readFloat(), buf.readFloat());
    }

    public void handle() {
        last = this;
    }
}
