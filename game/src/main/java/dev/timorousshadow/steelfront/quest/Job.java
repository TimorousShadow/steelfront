package dev.timorousshadow.steelfront.quest;

public enum Job {
    MINER("Miner", "Mine ores", "chance of double ore", "minecraft:iron_pickaxe", 1),
    ENGINEER("Engineer", "Make things in a fabricator", "chance to get a part back", "fabricator", 0.4f),
    PILOT("Pilot", "Fly an aircraft", "less aircraft fuel used", "minecraft:elytra", 1),
    MEDIC("Medic", "Treat other players", "extra healing for others", "first_aid_kit", 4),
    FARMER("Farmer", "Harvest ripe crops", "chance of a double harvest", "minecraft:wheat", 1),
    FISHER("Fisher", "Catch things with a rod", "chance of a second catch", "minecraft:fishing_rod", 1),
    MECHANIC("Mechanic", "Repair vehicles with kits", "chance to keep the kit", "repair_kit", 1),
    DRIVER("Driver", "Drive ground vehicles", "less ground fuel used", "jerrycan", 0.6f),
    MERCHANT("Merchant", "Sell in the auction house", "less auction tax paid", "minecraft:emerald", 2),
    SCIENTIST("Scientist", "Stay near a working laboratory", "chance of double research", "laboratory", 1);

    public static final int TOP = 25;
    public final String label, how, perk, icon;
    public final float per;

    Job(String label, String how, String perk, String icon, float per) {
        this.label = label;
        this.how = how;
        this.perk = perk;
        this.icon = icon;
        this.per = per;
    }

    public static int need(int level) {
        return 50 + 25 * level;
    }

    public static int level(int xp) {
        int level = 0;
        while (level < TOP && xp >= need(level)) {
            xp -= need(level++);
        }
        return level;
    }

    public static int past(int xp) {
        for (int level = 0; level < TOP && xp >= need(level); level++) {
            xp -= need(level);
        }
        return xp;
    }
}
