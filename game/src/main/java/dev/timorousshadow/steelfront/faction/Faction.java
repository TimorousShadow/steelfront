package dev.timorousshadow.steelfront.faction;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public class Faction {
    public enum Role { RECRUIT, MEMBER, OFFICER, LEADER }

    public enum Relation { NEUTRAL, ALLY, ENEMY, OWN }

    public static class Member {
        public String name;
        public Role role;
    }

    public final UUID id;
    public String name, tag, motto = "";
    public int colour;
    public double power = 10;
    public boolean boundless, open;
    public int xp, points;
    public final int[] research = new int[dev.timorousshadow.steelfront.quest.Research.values().length];
    public BlockPos home;
    public String homeWorld = "";
    public final Map<UUID, Member> members = new LinkedHashMap<>();
    public final Map<UUID, Relation> stance = new LinkedHashMap<>();
    public final Set<UUID> invited = new HashSet<>(), barred = new HashSet<>();

    public boolean welcomes(UUID player) {
        return invited.contains(player) || open && !barred.contains(player);
    }

    public Faction(UUID id, String name, String tag, int colour) {
        this.id = id;
        this.name = name;
        this.tag = tag;
        this.colour = colour;
    }

    public double reach() {
        return boundless ? 1e9 : Math.floor(power);
    }

    public double limit() {
        return 10 + members.size() * 10 + (dev.timorousshadow.steelfront.quest.Research.level(xp) - 1) * 3 + dev.timorousshadow.steelfront.quest.Research.LAND.value(this);
    }

    public Role role(UUID player) {
        Member member = members.get(player);
        return member == null ? null : member.role;
    }

    public void join(UUID player, String playerName, Role role) {
        Member member = new Member();
        member.name = playerName;
        member.role = role;
        members.put(player, member);
        invited.remove(player);
        barred.remove(player);
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("Id", id);
        tag.putString("Name", name);
        tag.putString("Tag", this.tag);
        tag.putString("Motto", motto);
        tag.putInt("Colour", colour);
        tag.putDouble("Power", power);
        tag.putBoolean("Boundless", boundless);
        tag.putBoolean("Open", this.open);
        ListTag out = new ListTag();
        barred.forEach(player -> {
            CompoundTag i = new CompoundTag();
            i.putUUID("Id", player);
            out.add(i);
        });
        tag.put("Barred", out);
        tag.putInt("Xp", xp);
        tag.putInt("Points", points);
        tag.putIntArray("Research", research);
        if (home != null) {
            tag.putLong("Home", home.asLong());
            tag.putString("HomeWorld", homeWorld);
        }
        ListTag people = new ListTag();
        members.forEach((player, member) -> {
            CompoundTag m = new CompoundTag();
            m.putUUID("Id", player);
            m.putString("Name", member.name);
            m.putString("Role", member.role.name());
            people.add(m);
        });
        tag.put("Members", people);
        ListTag stances = new ListTag();
        stance.forEach((other, relation) -> {
            CompoundTag s = new CompoundTag();
            s.putUUID("Id", other);
            s.putString("Relation", relation.name());
            stances.add(s);
        });
        tag.put("Stance", stances);
        ListTag open = new ListTag();
        invited.forEach(player -> {
            CompoundTag i = new CompoundTag();
            i.putUUID("Id", player);
            open.add(i);
        });
        tag.put("Invited", open);
        return tag;
    }

    static Faction load(CompoundTag tag) {
        Faction f = new Faction(tag.getUUID("Id"), tag.getString("Name"), tag.getString("Tag"), tag.getInt("Colour"));
        f.motto = tag.getString("Motto");
        f.power = tag.getDouble("Power");
        f.boundless = tag.getBoolean("Boundless");
        f.open = tag.getBoolean("Open");
        for (Tag each : tag.getList("Barred", Tag.TAG_COMPOUND)) {
            f.barred.add(((CompoundTag) each).getUUID("Id"));
        }
        f.xp = tag.getInt("Xp");
        f.points = tag.getInt("Points");
        int[] done = tag.getIntArray("Research");
        System.arraycopy(done, 0, f.research, 0, Math.min(done.length, f.research.length));
        if (tag.contains("Home")) {
            f.home = BlockPos.of(tag.getLong("Home"));
            f.homeWorld = tag.getString("HomeWorld");
        }
        for (Tag each : tag.getList("Members", Tag.TAG_COMPOUND)) {
            CompoundTag m = (CompoundTag) each;
            f.join(m.getUUID("Id"), m.getString("Name"), Role.valueOf(m.getString("Role")));
        }
        for (Tag each : tag.getList("Stance", Tag.TAG_COMPOUND)) {
            CompoundTag s = (CompoundTag) each;
            f.stance.put(s.getUUID("Id"), Relation.valueOf(s.getString("Relation")));
        }
        for (Tag each : tag.getList("Invited", Tag.TAG_COMPOUND)) {
            f.invited.add(((CompoundTag) each).getUUID("Id"));
        }
        return f;
    }
}
