package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.industry.Industry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ComputerEntity extends BlockEntity {
    public static final int RANGE = 96, NEAR = 48, RULES = 6, PAST = 60, NOTES = 480;
    public static final String[] METRICS = {"Battery charge", "Hottest core", "Power made", "Radiation", "Tanks full"};
    public static final String[] UNITS = {"%", "\u00B0C", " FE/t", " mSv/s", "%"};
    public static final int[] STEPS = {5, 25, 500, 5, 5}, MOST = {100, 1200, 1_000_000, 10_000, 100};
    public static final String[] ACTIONS = {"Stop reactors", "Start reactors", "Send redstone", "Sound alarm"};

    public static class Rule {
        public int metric, value, action;
        public boolean above, met;

        public CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("Metric", metric);
            tag.putInt("Value", value);
            tag.putInt("Action", action);
            tag.putBoolean("Above", above);
            tag.putBoolean("Met", met);
            return tag;
        }

        public static Rule load(CompoundTag tag) {
            Rule rule = new Rule();
            rule.metric = Math.floorMod(tag.getInt("Metric"), METRICS.length);
            rule.value = Math.max(0, Math.min(MOST[rule.metric], tag.getInt("Value")));
            rule.action = Math.floorMod(tag.getInt("Action"), ACTIONS.length);
            rule.above = tag.getBoolean("Above");
            rule.met = tag.getBoolean("Met");
            return rule;
        }
    }

    public final List<Rule> rules = new ArrayList<>();
    public String notes = "";
    public boolean signal, alert;
    public long made, used, stored, room;
    public int machines, running, units, heat, dose, tanks;
    public int[] past = new int[0], power = new int[0];
    public int ticks;

    public ComputerEntity(BlockPos pos, BlockState state) {
        super(Industry.COMPUTER.get(), pos, state);
    }

    public float charge() {
        return room == 0 ? 0 : (float) ((double) stored / room);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        ListTag list = new ListTag();
        rules.forEach(r -> list.add(r.save()));
        tag.put("Rules", list);
        tag.putString("Notes", notes);
        tag.putBoolean("Signal", signal);
        tag.putBoolean("Alert", alert);
        tag.putLong("Made", made);
        tag.putLong("Used", used);
        tag.putLong("Stored", stored);
        tag.putLong("Room", room);
        tag.putIntArray("State", new int[]{machines, running, units, heat, dose, tanks});
        tag.putIntArray("Past", past);
        tag.putIntArray("Power", power);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rules.clear();
        tag.getList("Rules", Tag.TAG_COMPOUND).stream().limit(RULES).forEach(t -> rules.add(Rule.load((CompoundTag) t)));
        notes = tag.getString("Notes");
        signal = tag.getBoolean("Signal");
        alert = tag.getBoolean("Alert");
        made = tag.getLong("Made");
        used = tag.getLong("Used");
        stored = tag.getLong("Stored");
        room = tag.getLong("Room");
        int[] state = tag.getIntArray("State");
        if (state.length == 6) {
            machines = state[0];
            running = state[1];
            units = state[2];
            heat = state[3];
            dose = state[4];
            tanks = state[5];
        }
        past = tag.getIntArray("Past");
        power = tag.getIntArray("Power");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
