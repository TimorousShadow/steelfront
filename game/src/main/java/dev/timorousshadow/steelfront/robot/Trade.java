package dev.timorousshadow.steelfront.robot;

public enum Trade {
    PROTECTOR("Protector", "Fights monsters and enemies. Put a gun and its ammo in its bag and it shoots.", 0xD8432F, "iron_sword", 1, "Heavy arm", "Hits 4 points harder", "Alarm", "Warns you when it starts a fight"),
    MINER("Miner", "Finds ore at any distance from its post and at any depth, and fills your chests.", 0xE0912F, "iron_pickaxe", 14, "Rich veins", "1 in 4 ores gives double", "Keen eye", "Takes the most valuable ores first"),
    OPERATOR("Operator", "Feeds your machines from nearby chests and stores what they make.", 0x3F78E8, "steelfront:wrench", 4, "Bigger loads", "Carries 32 items at a time instead of 8", "Upkeep", "Slowly removes wear from machines"),
    FINANCIER("Financier", "Invests money in the stock exchange. It can win or lose.", 0xE8C33A, "gold_ingot", 60, "Careful trader", "Losses are halved", "Big portfolio", "Can invest twice as much"),
    FARMER("Farmer", "Harvests ripe crops, plants empty fields and uses bone meal.", 0x58A83C, "iron_hoe", 4, "Green fingers", "1 in 4 harvests gives double", "Fertiliser", "Helps other crops grow while it works"),
    LUMBERJACK("Lumberjack", "Cuts trees and plants new ones.", 0x8A5A34, "iron_axe", 6, "Tree planter", "Always plants a new tree if it has a sapling", "Whole tree", "Takes a whole trunk at once"),
    FISHER("Fisher", "Catches fish in water near it.", 0x35A6C8, "fishing_rod", 25, "Treasure sense", "Finds treasure more often", "Big net", "Two catches at a time"),
    HAULER("Hauler", "Stores dropped items and brings other robots what they need.", 0x9A8F7C, "chest", 2, "Magnet", "Picks up everything within 5 blocks at once", "Sorter", "Uses chests that already hold the same item first"),
    MECHANIC("Mechanic", "Repairs damaged vehicles and robots near it.", 0x6C7A8C, "steelfront:repair_kit", 5, "Expert hands", "Repairs twice as much", "Machine care", "Also removes wear from machines"),
    MEDIC("Medic", "Heals you, your faction and your allies.", 0xF0F0F4, "steelfront:first_aid_kit", 4, "Better care", "Heals twice as much", "Cure", "Also stops poison, wither and bleeding"),
    CLEANER("Cleaner", "Clears radioactive ground around it.", 0x8CC63F, "steelfront:geiger_counter", 10, "Wide brush", "Cleans a wider area", "Deep clean", "Cleans twice as fast"),
    RANCHER("Rancher", "Breeds and shears farm animals.", 0xD79AB0, "wheat", 12, "Shears", "Collects wool from sheep", "Bigger herd", "Lets herds grow to 24 instead of 12"),
    SCOUT("Scout", "Walks its area and reports strangers.", 0x7A5CC8, "spyglass", 3, "Long sight", "Sees 32 blocks further", "Radio", "Marks strangers for your whole faction"),
    CARETAKER("Caretaker", "Takes torches from your chests and lights dark places.", 0xF2A93B, "torch", 6, "Thrifty", "Half of its torches are free", "Groundwork", "Fills small holes with dirt");

    public final String title, info, tool;
    public final int colour, seconds;
    public final String first, firstInfo, second, secondInfo;

    Trade(String title, String info, int colour, String tool, int seconds, String first, String firstInfo, String second, String secondInfo) {
        this.title = title;
        this.info = info;
        this.colour = colour;
        this.tool = tool;
        this.seconds = seconds;
        this.first = first;
        this.firstInfo = firstInfo;
        this.second = second;
        this.secondInfo = secondInfo;
    }

    public static final int TOP = 20, NODES = 12;
    private static final String[][] SHARED = {
        {"Bigger battery", "Works 50% longer"}, {"Thick plating", "20 more health"}, {"Fast legs", "Walks 25% faster"}, {"Self repair", "Slowly repairs itself"},
        {"Quick hands", "Works 20% faster"}, {"Longer reach", "Area grows by 8 blocks"}, {"Quicker hands", "Works 25% faster"}, {"Longest reach", "Area grows by 8 more blocks"}};
    public static final int[] COST = {1, 1, 2, 3, 1, 1, 2, 3, 1, 2, 2, 3};
    public static final int BATTERY = 0, PLATING = 1, LEGS = 2, MEND = 3, HANDS = 4, REACH = 5, HANDS2 = 6, REACH2 = 7, FIRST = 8, SECOND = 9, SAVER = 10, EXPERT = 11;

    public String node(int i) {
        return i < 8 ? SHARED[i][0] : i == FIRST ? first : i == SECOND ? second : i == SAVER ? "Power saver" : "Master " + title.toLowerCase(java.util.Locale.ROOT);
    }

    public String about(int i) {
        return i < 8 ? SHARED[i][1] : i == FIRST ? firstInfo : i == SECOND ? secondInfo : i == SAVER ? "Uses a third less power" : "Works 30% faster and learns faster";
    }

    public static int before(int i) {
        return i % 4 == 0 ? -1 : i - 1;
    }

    public static int need(int level) {
        return 30 + level * 25;
    }
}
