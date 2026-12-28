package dev.timorousshadow.steelfront.compat;

import com.google.gson.JsonParser;
import java.io.StringReader;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public class Names {
    private static final String[][] KINDS = {{"GunId", "gun"}, {"AttachmentId", "attachment"}, {"AmmoId", "ammo"}};
    private static Map<String, String> known;

    private Names() {
    }

    public static String of(ItemStack stack) {
        String plain = stack.getHoverName().getString();
        ResourceLocation item = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (item == null || !item.getNamespace().equals("tacz") || stack.hasCustomHoverName()) {
            return plain;
        }
        if (stack.getTag() != null && !item.getPath().equals("ammo_box")) {
            for (String[] kind : KINDS) {
                ResourceLocation id = ResourceLocation.tryParse(stack.getTag().getString(kind[0]));
                if (id != null && !id.getPath().isEmpty()) {
                    String name = known().get(id.getNamespace() + "." + kind[1] + "." + id.getPath() + ".name");
                    return name != null ? name : id.getPath().replace('_', ' ').toUpperCase(Locale.ROOT);
                }
            }
        }
        return known().getOrDefault(plain, plain.startsWith("item.") || plain.startsWith("block.") ? item.getPath().replace('_', ' ') : plain);
    }

    private static synchronized Map<String, String> known() {
        if (known == null) {
            Map<String, String> all = new HashMap<>();
            var file = ModList.get().getModFileById("tacz");
            for (String path : new String[]{"assets/tacz/lang/en_us.json", "assets/tacz/custom/tacz_default_gun/assets/tacz/lang/en_us.json"}) {
                try {
                    var json = JsonParser.parseReader(new StringReader(Files.readString(file.getFile().findResource(path.split("/"))))).getAsJsonObject();
                    json.entrySet().forEach(e -> all.put(e.getKey(), e.getValue().getAsString().replaceAll("\u00a7.", "").strip()));
                } catch (Exception e) {
                    org.slf4j.LoggerFactory.getLogger("steelfront").warn("No gun names in {}", path);
                }
            }
            known = all;
        }
        return known;
    }
}
