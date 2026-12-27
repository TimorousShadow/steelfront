package dev.timorousshadow.steelfront.net;

import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record FxPacket(Kind kind, Vec3 at, Vec3 dir, float scale) {
    public enum Kind { MUZZLE, SMALL_MUZZLE, EXPLOSION, SPARKS, DIRT, SMOKE_SCREEN, NAPALM, NUKE, COOK_OFF, EXHAUST, DUST, WASH, TRAIL, BURN, VAPOUR, STEAM, BOMB_TRAIL, PLUME, ROCKET, LAUNCH }

    public static Consumer<FxPacket> listener = packet -> {
    };

    public static void play(Level level, Kind kind, Vec3 at, Vec3 dir, float scale) {
        FxPacket packet = new FxPacket(kind, at, dir, scale);
        if (level instanceof ServerLevel server) {
            double range = kind == Kind.NUKE ? 4096 : kind == Kind.EXPLOSION || kind == Kind.COOK_OFF || kind == Kind.ROCKET || kind == Kind.LAUNCH ? 512 : 160;
            for (ServerPlayer player : server.players()) {
                if (player.distanceToSqr(at) < range * range) {
                    Net.toPlayer(player, packet);
                }
            }
        } else {
            listener.accept(packet);
        }
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(kind).writeDouble(at.x).writeDouble(at.y).writeDouble(at.z).writeFloat((float) dir.x).writeFloat((float) dir.y).writeFloat((float) dir.z).writeFloat(scale);
    }

    public static FxPacket read(FriendlyByteBuf buf) {
        return new FxPacket(buf.readEnum(Kind.class), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat()), buf.readFloat());
    }

    public void handle() {
        listener.accept(this);
    }
}
