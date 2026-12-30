package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.vehicle.VehicleInput;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public record VehicleInputPacket(int seq, VehicleInput input) {
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(seq);
        buf.writeFloat(input.throttle()).writeFloat(input.steer()).writeFloat(input.lift());
        buf.writeByte((input.brake() ? 1 : 0) | (input.fire() ? 2 : 0) | (input.coax() ? 4 : 0));
        buf.writeDouble(input.target().x).writeDouble(input.target().y).writeDouble(input.target().z);
    }

    public static VehicleInputPacket read(FriendlyByteBuf buf) {
        int seq = buf.readVarInt();
        float throttle = buf.readFloat();
        float steer = buf.readFloat();
        float lift = buf.readFloat();
        int flags = buf.readByte();
        return new VehicleInputPacket(seq, new VehicleInput(throttle, steer, (flags & 1) > 0, (flags & 2) > 0, (flags & 4) > 0, new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), lift));
    }

    public void handle(ServerPlayer player) {
    }
}
