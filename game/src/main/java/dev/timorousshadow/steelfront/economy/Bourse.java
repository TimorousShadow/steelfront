package dev.timorousshadow.steelfront.economy;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public class Bourse extends SavedData {
    public static class Fund {
        public long put, last;
        public double worth, gained;
        public double[] mark = new double[6];
        public int day;
    }

    public static final String[] FIRMS = {"Northwind Power", "Redrock Mining", "Harbour Freight", "Greenfield Foods", "Ironbridge Works", "Clearwater Labs"};
    public static final long LIMIT = 50_000, GAIN = 2000;
    private static final double[] SWING = {0.4, 0.9, 1.6};
    private static final int KEEP = 48;
    public final double[] price = {100, 100, 100, 100, 100, 100};
    public final double[] move = new double[6];
    public final double[][] past = new double[6][KEEP];
    public final Map<String, Fund> funds = new HashMap<>();
    private final Random random = new Random();
    private long ticked;
    private int count;

    public Bourse() {
        for (double[] row : past) {
            java.util.Arrays.fill(row, 100);
        }
    }

    public static Bourse of(MinecraftServer server) {
        return null;
    }

    public void minute(long now) {
        if (now - ticked < 60_000) {
            return;
        }
        ticked = now;
        count++;
        for (int i = 0; i < 6; i++) {
            move[i] = Math.max(-0.04, Math.min(0.04, random.nextGaussian() * 0.006 + (100 - price[i]) * 0.00004));
            price[i] = Math.max(10, price[i] * (1 + move[i]));
            if (count % 10 == 0) {
                System.arraycopy(past[i], 1, past[i], 0, KEEP - 1);
                past[i][KEEP - 1] = price[i];
            }
        }
        setDirty();
    }

    public String put(MinecraftServer server, String key, long amount, long most) {
        return null;
    }

    public String take(MinecraftServer server, String key) {
        return null;
    }

    public boolean trade(String key, int risk, boolean careful, long now) {
        Fund f = funds.get(key);
        if (f == null || f.worth < 1 || now - f.last < 55_000) {
            return false;
        }
        int day = (int) (now / Bank.DAY);
        if (f.day != day) {
            f.day = day;
            f.gained = 0;
        }
        double minutes = Math.min(720, (now - f.last) / 60_000.0);
        f.last = now;
        double change = 0;
        for (int i = 0; i < 6; i++) {
            change += f.mark[i] <= 0 ? 0 : (price[i] / f.mark[i] - 1) / 6;
        }
        f.mark = price.clone();
        change = Math.max(-0.5, change * SWING[risk]) + 0.008 / 1440 * (1 + risk * 0.5) * minutes;
        change *= change < 0 && careful ? 0.5 : 1;
        double step = Math.min(f.worth * change, GAIN - f.gained);
        f.gained += step;
        f.worth = Math.max(0, f.worth + step);
        setDirty();
        return true;
    }

    public static Bourse load(CompoundTag tag) {
        Bourse b = new Bourse();
        for (int i = 0; i < 6 && tag.contains("Price" + i); i++) {
            b.price[i] = tag.getDouble("Price" + i);
            long[] row = tag.getLongArray("Past" + i);
            for (int j = 0; j < Math.min(row.length, KEEP); j++) {
                b.past[i][j] = Double.longBitsToDouble(row[j]);
            }
        }
        for (Tag each : tag.getList("Funds", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) each;
            Fund f = new Fund();
            f.put = t.getLong("Put");
            f.gained = t.getDouble("Gained");
            f.worth = t.getDouble("Worth");
            f.day = t.getInt("Day");
            f.last = t.getLong("Last");
            long[] mark = t.getLongArray("Mark");
            for (int i = 0; i < Math.min(6, mark.length); i++) {
                f.mark[i] = Double.longBitsToDouble(mark[i]);
            }
            b.funds.put(t.getString("Key"), f);
        }
        return b;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        for (int i = 0; i < 6; i++) {
            tag.putDouble("Price" + i, price[i]);
            tag.putLongArray("Past" + i, java.util.Arrays.stream(past[i]).mapToLong(Double::doubleToLongBits).toArray());
        }
        ListTag list = new ListTag();
        funds.forEach((key, f) -> {
            CompoundTag t = new CompoundTag();
            t.putString("Key", key);
            t.putLong("Put", f.put);
            t.putDouble("Gained", f.gained);
            t.putDouble("Worth", f.worth);
            t.putInt("Day", f.day);
            t.putLong("Last", f.last);
            t.putLongArray("Mark", java.util.Arrays.stream(f.mark).mapToLong(Double::doubleToLongBits).toArray());
            list.add(t);
        });
        tag.put("Funds", list);
        return tag;
    }
}
