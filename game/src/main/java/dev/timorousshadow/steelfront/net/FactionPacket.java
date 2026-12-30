package dev.timorousshadow.steelfront.net;

import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.FactionEvents;
import dev.timorousshadow.steelfront.faction.Factions;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

public record FactionPacket(String name, String tag, String motto, int colour, int role, float power, float limit, int land, List<Person> people, List<Other> others, int cx, int cz, int[] claims, boolean open) {
    public static final int REACH = 8, SIDE = REACH * 2 + 1;
    public static final FactionPacket NONE = new FactionPacket("", "", "", 0, -1, 0, 0, 0, List.of(), List.of(), 0, 0, new int[SIDE * SIDE], false);
    public static FactionPacket last = NONE;

    public record Person(String name, Faction.Role role, boolean online) {
    }

    public record Other(String name, String tag, int colour, Faction.Relation relation, int members, int land, int power, boolean invited, boolean open, int online, String motto, String advert) {
    }

    public static FactionPacket of(ServerPlayer player) {
        return null;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(name).writeUtf(tag).writeUtf(motto).writeInt(colour).writeInt(role).writeFloat(power).writeFloat(limit).writeInt(land);
        buf.writeCollection(people, (b, p) -> b.writeUtf(p.name).writeEnum(p.role).writeBoolean(p.online));
        buf.writeCollection(others, (b, o) -> {
            b.writeUtf(o.name).writeUtf(o.tag).writeEnum(o.relation).writeInt(o.colour).writeInt(o.members).writeInt(o.land).writeInt(o.power).writeBoolean(o.invited).writeBoolean(o.open).writeInt(o.online);
            b.writeUtf(o.motto).writeUtf(o.advert);
        });
        buf.writeInt(cx).writeInt(cz);
        buf.writeVarIntArray(claims);
        buf.writeBoolean(open);
    }

    public static FactionPacket read(FriendlyByteBuf buf) {
        return new FactionPacket(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readInt(), buf.readInt(), buf.readFloat(), buf.readFloat(), buf.readInt(),
            buf.readList(b -> new Person(b.readUtf(), b.readEnum(Faction.Role.class), b.readBoolean())),
            buf.readList(b -> {
                String name = b.readUtf();
                String tag = b.readUtf();
                Faction.Relation relation = b.readEnum(Faction.Relation.class);
                return new Other(name, tag, b.readInt(), relation, b.readInt(), b.readInt(), b.readInt(), b.readBoolean(), b.readBoolean(), b.readInt(), b.readUtf(), b.readUtf());
            }), buf.readInt(), buf.readInt(), buf.readVarIntArray(SIDE * SIDE), buf.readBoolean());
    }

    public void handle() {
        last = this;
    }

    public int claim(int x, int z) {
        int i = x - cx + REACH;
        int j = z - cz + REACH;
        return i < 0 || j < 0 || i >= SIDE || j >= SIDE ? 0 : claims[j * SIDE + i];
    }

    public record Claim(int x, int z) {
        public void write(FriendlyByteBuf buf) {
            buf.writeInt(x).writeInt(z);
        }

        public static Claim read(FriendlyByteBuf buf) {
            return new Claim(buf.readInt(), buf.readInt());
        }

        public void handle(ServerPlayer player) {
    }
    }
}
