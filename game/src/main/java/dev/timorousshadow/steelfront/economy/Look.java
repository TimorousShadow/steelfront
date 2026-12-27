package dev.timorousshadow.steelfront.economy;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Specs;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class Look {
    public enum Kind {
        TITLE("Titles"), NAME("Name colours"), PLATE("Name tags"), TRAIL("Trails"), KILL("Kill effects"), HAT("Hats"), BACK("Back");

        public final String label;

        Kind(String label) {
            this.label = label;
        }
    }

    public Kind kind;
    public String id, name, info = "", a = "FFFFFF", b = "", style = "", stat = "";
    public long price, need;
    public float tall;

    public static final Map<String, Look> ALL = new LinkedHashMap<>();

    static {
        List<Look> read = Specs.read("cosmetics.json", new TypeToken<List<Look>>() {}.getType());
        read.forEach(l -> ALL.put(l.id, l));
    }

    public static Look find(List<String> worn, Kind kind) {
        for (String id : worn) {
            Look look = ALL.get(id);
            if (look != null && look.kind == kind) {
                return look;
            }
        }
        return null;
    }

    public int first() {
        return Integer.parseInt(a, 16);
    }

    public int at(float t) {
        if (b.isEmpty()) {
            return first();
        }
        int from = first();
        int to = Integer.parseInt(b, 16);
        int out = 0;
        for (int s = 0; s <= 16; s += 8) {
            int p = from >> s & 255;
            out |= Math.round(p + ((to >> s & 255) - p) * t) << s;
        }
        return out;
    }

    public MutableComponent ink(String text) {
        if (b.isEmpty()) {
            return Component.literal(text).withStyle(s -> s.withColor(first()));
        }
        MutableComponent out = Component.empty();
        for (int i = 0; i < text.length(); i++) {
            int colour = at(i / (float) Math.max(1, text.length() - 1));
            out.append(Component.literal(String.valueOf(text.charAt(i))).withStyle(s -> s.withColor(colour)));
        }
        return out;
    }

    public String task() {
        return switch (stat) {
            case "hours" -> need == 1 ? "Play for 1 hour" : "Play for " + need + " hours";
            case "kills" -> "Defeat " + need + " players";
            case "deaths" -> "Die " + need + " times";
            case "travel" -> "Travel " + need + " km on foot";
            case "season" -> need == 1 ? "Win a season" : "Finish a season in the top 3";
            default -> "";
        };
    }
}
