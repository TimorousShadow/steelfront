package dev.timorousshadow.steelfront.quest;

import dev.timorousshadow.steelfront.faction.Faction;

public enum Research {
    LINES("Production", "Machines work %d%% faster", "arc_furnace", 5),
    GRID("Power", "Generators give %d%% more", "battery_bank", 4),
    LAND("Territory", "Your faction can hold %d more chunks", "minecraft:filled_map", 5),
    NETWORK("Network", "Attackers get %d s less to break in", "server_rack", 8);

    public static final int STEPS = 3, LEVELS = 10;
    private static final int[] COST = {150, 450, 1200};
    public final String label, text, icon;
    public final int per;

    Research(String label, String text, String icon, int per) {
        this.label = label;
        this.text = text;
        this.icon = icon;
        this.per = per;
    }

    public static int cost(int step) {
        return COST[step];
    }

    public static int need(int level) {
        return 150 * level * (level - 1);
    }

    public static int level(int xp) {
        int level = 1;
        while (level < LEVELS && xp >= need(level + 1)) {
            level++;
        }
        return level;
    }

    public int value(Faction f) {
        return f == null ? 0 : f.research[ordinal()] * per;
    }
}
