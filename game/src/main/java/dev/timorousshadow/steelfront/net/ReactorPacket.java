package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.nuclear.ConsoleBlock;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public record ReactorPacket(BlockPos pos, BlockPos desk, float rods, float hold, boolean scram, boolean guard, boolean unload) {
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos).writeBlockPos(desk).writeFloat(rods).writeFloat(hold).writeBoolean(scram).writeBoolean(guard).writeBoolean(unload);
    }

    public static ReactorPacket read(FriendlyByteBuf buf) {
        return new ReactorPacket(buf.readBlockPos(), buf.readBlockPos(), buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }

    public void handle(ServerPlayer player) {
    }
}
