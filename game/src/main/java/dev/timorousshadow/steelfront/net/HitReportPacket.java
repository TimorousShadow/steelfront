package dev.timorousshadow.steelfront.net;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;

public record HitReportPacket(String outcome, String zone, int angle, int effective, int penetration, List<String> modules) {
    public static Consumer<HitReportPacket> listener = packet -> {
    };

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(outcome).writeUtf(zone).writeVarInt(angle).writeVarInt(effective).writeVarInt(penetration);
        buf.writeCollection(modules, FriendlyByteBuf::writeUtf);
    }

    public static HitReportPacket read(FriendlyByteBuf buf) {
        return new HitReportPacket(buf.readUtf(), buf.readUtf(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readList(FriendlyByteBuf::readUtf));
    }

    public void handle() {
        listener.accept(this);
    }
}
