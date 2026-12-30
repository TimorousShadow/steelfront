package dev.timorousshadow.steelfront.net;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public record FieldPacket(BlockPos pos, int range, Vec3 hit) {
    public static Consumer<FieldPacket> listener = p -> {
    };
    public static Consumer<BlockPos> seen = p -> {
    };

    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos).writeVarInt(range).writeBoolean(hit != null);
        if (hit != null) {
            buf.writeDouble(hit.x).writeDouble(hit.y).writeDouble(hit.z);
        }
    }

    public static FieldPacket read(FriendlyByteBuf buf) {
        return new FieldPacket(buf.readBlockPos(), buf.readVarInt(), buf.readBoolean() ? new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()) : null);
    }

    public void handle() {
        listener.accept(this);
    }
}
