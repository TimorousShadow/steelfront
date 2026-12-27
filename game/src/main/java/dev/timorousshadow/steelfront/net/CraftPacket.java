package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.world.FabricatorMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public record CraftPacket(int recipe, int times, boolean chain) {
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(recipe).writeVarInt(times).writeBoolean(chain);
    }

    public static CraftPacket read(FriendlyByteBuf buf) {
        return new CraftPacket(buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
    }

    public void handle(ServerPlayer player) {
    }
}
