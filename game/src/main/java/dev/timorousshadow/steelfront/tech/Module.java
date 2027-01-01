package dev.timorousshadow.steelfront.tech;

public enum Module {
    PROCESSOR("Processor", "processor", "Machines run 5% faster"),
    MEMORY("Memory module", "memory_module", "Room for 2 more robots"),
    BACKUP("Battery pack", "battery_pack", "Break-in damage ends 20% sooner"),
    TRACER("Radio module", "radio_module", "Lists strangers on your land. Attackers get 1 attempt less"),
    CONTROLLER("Control unit", "control_unit", "Daily orders pay 20% more");

    public static final int MOST = 3, LEVELS = 10;
    public final String label, item, text;

    Module(String label, String item, String text) {
        this.label = label;
        this.item = item;
        this.text = text;
    }

    public static int need(int level) {
        return 600 * level * (level - 1);
    }

    public static int level(int xp) {
        int level = 1;
        while (level < LEVELS && xp >= need(level + 1)) {
            level++;
        }
        return level;
    }
}
