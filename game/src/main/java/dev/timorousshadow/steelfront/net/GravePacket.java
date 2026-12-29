package dev.timorousshadow.steelfront.net;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

import java.util.List;
import java.util.function.Consumer;

public record GravePacket(List<Spot> graves) {
    public static Consumer<GravePacket> listener = packet -> {
    };

    public record Spot(String world, BlockPos at, int seconds) {
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeCollection(graves, (b, s) -> b.writeUtf(s.world, 128).writeBlockPos(s.at).writeVarInt(s.seconds));
    }

    public static GravePacket read(FriendlyByteBuf buf) {
        return new GravePacket(buf.readList(b -> new Spot(b.readUtf(128), b.readBlockPos(), b.readVarInt())));
    }

    public void handle() {
        listener.accept(this);
    }
}
