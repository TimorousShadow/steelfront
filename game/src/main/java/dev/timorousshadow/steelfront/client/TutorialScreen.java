package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.QuestPackets;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public class TutorialScreen extends Screen {
    private static final String[] ICONS = {"minecraft:feather", "minecraft:chest", "minecraft:white_banner", "minecraft:iron_ore", "minecraft:crafting_table", "fabricator", "minecraft:gold_ingot"};
    private static final String[] ACTIONS = {"Show me the way", "Take my free kit", "Choose a faction", "Show me the way", "Show the recipe", "Got it", "Open the shop"};
    private static final String[] HELP = {
        "Follow the yellow arrows on the ground. Your parachute opens by itself.",
        "It has tools, food and what you need for the first hour.",
        "Join people who are already playing, or start your own.",
        "Look in caves and on hillsides. Yellow arrows lead you to iron you can already see.",
        "The recipe also shows inside the crafting table, so you only fill the slots.",
        "Hold it, right-click the ground, then right-click it to see what it makes.",
        "The shop buys most things you mine. You keep the money for good."};
    private static int queued = -2, last = -2;
    private final int step;
    private final CompoundTag goal;
    private final long opened = Util.getMillis();
    private float k = 1, w, h, mx, my;

    public TutorialScreen(int step, CompoundTag goal) {
        super(Component.literal("Tutorial"));
        this.step = step;
        this.goal = goal;
    }

    public static void changed(int step, int steps) {
        if (last >= 0 && step == last + 1 && step <= steps) {
            queued = step;
        } else if (step == 0 && last != 0) {
            queued = 0;
        }
        last = step;
    }

    public static void forget() {
        queued = last = -2;
    }

    public static void tick(Minecraft mc) {
        if (queued >= 0 && mc.screen == null && mc.player.onGround()) {
            mc.setScreen(at(queued, QuestScreen.now().getCompound("Now")));
            queued = -2;
        }
    }

    public static Screen at(int step, CompoundTag goal) {
        return step == 2 ? new JoinScreen(true) : new TutorialScreen(step, goal);
    }

    private boolean end() {
        return step >= ICONS.length;
    }

    private void place(double mouseX, double mouseY) {
        k = Fit.base(width, height);
        w = width / k;
        h = height / k;
        mx = (float) mouseX / k;
        my = (float) mouseY / k;
    }

    private boolean over(float bx, float by, float bw, float bh) {
        return Theme.over(mx, my, bx, by, bw, bh);
    }

    private void button(GuiGraphics g, String text, float bx, float by, float bw, boolean main) {
        Theme.solid(g, text, bx, by, bw, 26, main ? Theme.RED : 0xFF5B5A67, true, over(bx, by, bw, 26), false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        place(mouseX, mouseY);
        float t = Math.min(1, (Util.getMillis() - opened) / 380f);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        Draw.scale = k;
        Draw.vertical(g, 0, 0, w, h, Draw.fade(0xD0101116, ease), Draw.fade(0xF20B0B0E, ease));
        Draw.glow(g, w / 2, h * 0.34f, w * 0.42f, h * 0.44f, Draw.fade(0x48F03A28, ease));
        float mid = w / 2;
        float y = h / 2 - 132;
        if (step >= 0) {
            float seg = 46;
            float sx = mid - (ICONS.length * (seg + 5) - 5) / 2;
            for (int i = 0; i < ICONS.length; i++) {
                Draw.rect(g, sx + i * (seg + 5), y, seg, 4, i < step ? Theme.GREEN : i == step ? Theme.RED : 0xFF3A3947);
            }
            Draw.centre(g, Face.PIXEL, end() ? "All done" : "Step " + (step + 1) + " of " + ICONS.length, mid, y + 13, 8, end() ? Theme.GREEN : Theme.YELLOW);
        }
        g.pose().pushPose();
        g.pose().translate(0, (1 - ease) * 18, 0);
        String title = step < 0 ? "Welcome to Steelfront" : end() ? "You are ready" : goal.getString("Title");
        if (step < 0 || end()) {
            float ix = mid - (ICONS.length * 44 - 6) / 2f;
            for (int i = 0; i < ICONS.length; i++) {
                Theme.box(g, ix + i * 44, y + 40, 38, 38, 0xE024232B);
                Draw.item(g, new ItemStack(Blueprint.resolve(ICONS[i])), ix + i * 44 + 7, y + 47, 24);
            }
        } else {
            Theme.box(g, mid - 30, y + 30, 60, 60, 0xE024232B);
            Draw.item(g, new ItemStack(Blueprint.resolve(ICONS[step])), mid - 20, y + 40, 40);
        }
        float size = Math.min(26, 26 * (w - 60) / Math.max(1, Draw.width(Face.TITLE, title, 26)));
        Draw.centre(g, Face.TITLE, title, mid, y + 106, size, Theme.WHITE);
        String text = step < 0 ? "Learn the basics in seven short steps. Each one pays a little money the first time." : end() ? "Missions tell you what to do next, and the wiki explains everything in detail." : HELP[step];
        List<String> lines = Draw.wrap(Face.TEXT, text, 9, 380);
        for (int i = 0; i < lines.size(); i++) {
            Draw.centre(g, Face.TEXT, lines.get(i), mid, y + 143 + i * 13, 9, 0xFFD5D4DE);
        }
        if (step >= 0 && !end()) {
            int need = goal.getInt("Need");
            boolean paid = goal.getBoolean("Paid");
            Draw.centre(g, Face.PIXEL, (need > 1 ? goal.getInt("Have") + " of " + need + "    " : "") + (paid ? "Already paid" : "Reward " + QuestScreen.money(goal.getInt("Pay"))), mid, y + 176, 8, paid ? Theme.MUTED : Theme.GREEN);
        }
        if (step < 0) {
            button(g, "Start", mid - 130, y + 200, 170, true);
            button(g, "Skip", mid + 46, y + 200, 84, false);
            Draw.centre(g, Face.TEXT, "You can replay it any time with /tutorial.", mid, y + 238, 7, Theme.MUTED);
        } else if (end()) {
            button(g, "Missions", mid - 160, y + 200, 102, true);
            button(g, "Wiki", mid - 51, y + 200, 102, false);
            button(g, "Play", mid + 58, y + 200, 102, false);
        } else {
            button(g, ACTIONS[step], mid - 150, y + 200, 180, true);
            button(g, "Skip this step", mid + 36, y + 200, 114, false);
            Draw.centre(g, Face.TEXT, "Stop the tutorial", mid, y + 240, 7, over(mid - 40, y + 235, 80, 14) ? Theme.WHITE : Theme.MUTED);
        }
        g.flush();
        g.pose().popPose();
        g.pose().popPose();
        Draw.scale = before;
    }

    private void run(String command) {
        minecraft.setScreen(null);
        minecraft.player.connection.sendCommand(command);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        place(mouseX, mouseY);
        float mid = w / 2;
        float y = h / 2 - 132;
        boolean hit = true;
        if (step < 0) {
            if (over(mid - 130, y + 200, 170, 26)) {
                minecraft.setScreen(null);
                last = -1;
                Net.toServer(new QuestPackets.Order(QuestPackets.Act.START, 0));
            } else if (over(mid + 46, y + 200, 84, 26)) {
                stop();
            } else {
                hit = false;
            }
        } else if (end()) {
            if (over(mid - 160, y + 200, 102, 26)) {
                run("missions");
            } else if (over(mid - 51, y + 200, 102, 26)) {
                minecraft.setScreen(new WikiScreen(null));
            } else if (over(mid + 58, y + 200, 102, 26)) {
                minecraft.setScreen(null);
            } else {
                hit = false;
            }
        } else if (over(mid - 150, y + 200, 180, 26)) {
            switch (step) {
                case 1 -> run("kit starter");
                case 2 -> minecraft.setScreen(new JoinScreen(true));
                case 4 -> {
                    ItemStack want = new ItemStack(Blueprint.resolve("fabricator"));
                    Guide.makes(want).stream().filter(Guide.Way::table).findFirst().ifPresent(Ghost::pin);
                    minecraft.setScreen(new RecipeScreen(null, want));
                }
                case 6 -> run("shop");
                default -> minecraft.setScreen(null);
            }
        } else if (over(mid + 36, y + 200, 114, 26)) {
            minecraft.setScreen(null);
            Net.toServer(new QuestPackets.Order(QuestPackets.Act.NEXT, 0));
        } else if (over(mid - 40, y + 235, 80, 14)) {
            stop();
        } else {
            hit = false;
        }
        if (hit) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        }
        return hit;
    }

    private void stop() {
        forget();
        minecraft.setScreen(null);
        Net.toServer(new QuestPackets.Order(QuestPackets.Act.SKIP, 0));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
