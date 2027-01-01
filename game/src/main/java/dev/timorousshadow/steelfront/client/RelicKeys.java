package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.RelicPackets;
import dev.timorousshadow.steelfront.relic.PowerList;
import dev.timorousshadow.steelfront.relic.RelicItem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "steelfront", value = Dist.CLIENT)
public final class RelicKeys {
    private static final IKeyConflictContext HELD = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            return KeyConflictContext.IN_GAME.isActive() && held() != null;
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this;
        }
    };
    public static final KeyMapping[] KEYS = new KeyMapping[6];
    private static final int[] CODES = {GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_G};
    private static final Map<String, long[]> WAIT = new HashMap<>();

    static {
        for (int i = 0; i < 6; i++) {
            KEYS[i] = new KeyMapping("key.steelfront.power" + (i + 1), HELD, InputConstants.Type.KEYSYM, CODES[i], "key.categories.steelfront");
        }
    }

    private RelicKeys() {
    }

    private static String held() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getMainHandItem().getItem() instanceof RelicItem r && !p.isSpectator() ? r.id : null;
    }

    public static void ready(String id, int index, int ticks) {
        long now = System.currentTimeMillis();
        WAIT.put(id + index, new long[]{now, now + ticks * 50L});
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.START || mc.player == null) {
            return;
        }
        boolean on = held() != null && mc.screen == null;
        for (int i = 0; i < 6; i++) {
            boolean hit = false;
            while (KEYS[i].consumeClick()) {
                hit = true;
            }
            if (!on) {
                continue;
            }
            for (KeyMapping other : mc.options.keyMappings) {
                if (other.getKey().equals(KEYS[i].getKey()) && other != KEYS[i]) {
                    while (other.consumeClick()) {
                        hit = true;
                    }
                }
            }
            if (hit) {
                Net.toServer(new RelicPackets.Cast(i + (mc.options.keyShift.isDown() ? 6 : 0)));
            }
        }
    }

    public static void hud(GuiGraphics g, int w, int h) {
        String id = held();
        if (id == null || Minecraft.getInstance().screen != null) {
            return;
        }
        PowerList.Power[] all = PowerList.ALL.get(id);
        boolean second = Minecraft.getInstance().options.keyShift.isDown();
        float row = 15, wide = 118, x = w - wide - 8, top = Math.max(40, h * 0.42f - row * 3);
        long now = System.currentTimeMillis();
        for (int i = 0; i < 6; i++) {
            PowerList.Power power = all[i + (second ? 6 : 0)];
            float y = top + i * row;
            long[] wait = WAIT.get(id + (i + (second ? 6 : 0)));
            float left = wait == null || wait[1] <= now ? 0 : (wait[1] - now) / (float) Math.max(1, wait[1] - wait[0]);
            Draw.round(g, x, y, wide, row - 2, 2, 0xB0101214);
            if (left > 0) {
                Draw.round(g, x, y, Math.max(4, wide * left), row - 2, 2, 0x50FFFFFF);
            }
            String key = KEYS[i].isUnbound() ? "-" : KEYS[i].getTranslatedKeyMessage().getString();
            Draw.round(g, x + 2, y + 2, 14, row - 6, 1.5f, left > 0 ? 0xFF3A3E44 : 0xFFFFC24A);
            Draw.mid(g, Face.BOLD, Draw.clip(Face.BOLD, key, 6.5f, 13), x + 9, y + (row - 2) / 2, 6.5f, left > 0 ? 0xFF9AA0A8 : 0xFF14161A);
            Draw.text(g, Face.BOLD, power.name(), x + 20, y + (row - 2) / 2 - Draw.half(Face.BOLD, 7), 7, left > 0 ? 0xFF9AA0A8 : 0xFFFFFFFF);
            if (left > 0) {
                Draw.right(g, Face.PIXEL, String.valueOf((wait[1] - now + 999) / 1000), x + wide - 4, y + (row - 2) / 2 - 3, 6, 0xFFFFFFFF);
            }
        }
        String sneak = Minecraft.getInstance().options.keyShift.getTranslatedKeyMessage().getString();
        Draw.text(g, Face.TEXT, second ? "Release " + sneak + " for the first six" : "Hold " + sneak + " for six more", x + 2, top + 6 * row + 2, 6.5f, 0xFFD0D4DA);
    }
}
