package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.item.BinocularsItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class MarkPackets {
    public static final double REACH = 520;
    public static final int LIFE = 300;
    private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();

    private MarkPackets() {
    }

    public record Point(Vec3 at, int entity) {
        public void write(FriendlyByteBuf buf) {
            buf.writeDouble(at.x).writeDouble(at.y).writeDouble(at.z);
            buf.writeVarInt(entity);
        }

        public static Point read(FriendlyByteBuf buf) {
            return new Point(new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readVarInt());
        }

        public void handle(ServerPlayer player) {
    }
    }

    public record Seen(UUID id, String by, String what, Vec3 at) {
        public static final List<Live> LIVE = new ArrayList<>();

        public void write(FriendlyByteBuf buf) {
            buf.writeUUID(id).writeUtf(by).writeUtf(what);
            buf.writeDouble(at.x).writeDouble(at.y).writeDouble(at.z);
        }

        public static Seen read(FriendlyByteBuf buf) {
            return new Seen(buf.readUUID(), buf.readUtf(), buf.readUtf(), new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()));
        }

        public void handle() {
            LIVE.removeIf(l -> l.mark.id.equals(id));
            LIVE.add(new Live(this));
        }
    }

    public static final class Live {
        public final Seen mark;
        public int left = LIFE;

        Live(Seen mark) {
            this.mark = mark;
        }
    }
}
