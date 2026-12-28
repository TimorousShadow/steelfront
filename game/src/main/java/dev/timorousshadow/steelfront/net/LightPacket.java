package dev.timorousshadow.steelfront.net;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

public record LightPacket(List<Light> lights) {
    public record Light(int x, int z, boolean tower) {
    }

    public static List<Light> live = List.of();

    public void write(FriendlyByteBuf buf) {
        buf.writeCollection(lights, (b, l) -> b.writeInt(l.x).writeInt(l.z).writeBoolean(l.tower));
    }

    public static LightPacket read(FriendlyByteBuf buf) {
        return new LightPacket(buf.readCollection(ArrayList::new, b -> new Light(b.readInt(), b.readInt(), b.readBoolean())));
    }

    public void handle() {
        live = lights;
    }
}
