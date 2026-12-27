package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.vehicle.VehicleAction;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public record VehicleActionPacket(int entity, VehicleAction action, int arg) {
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(entity).writeEnum(action).writeVarInt(arg);
    }

    public static VehicleActionPacket read(FriendlyByteBuf buf) {
        return new VehicleActionPacket(buf.readVarInt(), buf.readEnum(VehicleAction.class), buf.readVarInt());
    }

    public void handle(ServerPlayer player) {
    }
}
