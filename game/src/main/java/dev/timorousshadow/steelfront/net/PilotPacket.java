package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.vehicle.Flown;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

public record PilotPacket(int vehicle, int seq, Flown.State state) {
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(vehicle).writeVarInt(seq);
        buf.writeDouble(state.at().x).writeDouble(state.at().y).writeDouble(state.at().z);
        buf.writeFloat(state.yaw()).writeFloat(state.pitch()).writeFloat(state.roll());
        buf.writeDouble(state.air().x).writeDouble(state.air().y).writeDouble(state.air().z);
        buf.writeFloat(state.turn()).writeFloat(state.throttle());
        buf.writeVarInt(state.winch());
    }

    public static PilotPacket read(FriendlyByteBuf buf) {
        return new PilotPacket(buf.readVarInt(), buf.readVarInt(), new Flown.State(new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readFloat(), buf.readFloat(), buf.readFloat(),
            new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readFloat(), buf.readFloat(), buf.readVarInt()));
    }

    public void handle() {
        dev.timorousshadow.steelfront.client.VehicleControl.hear(this);
    }
}
