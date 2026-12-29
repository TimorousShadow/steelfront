package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.arcade.Fleet;
import dev.timorousshadow.steelfront.client.arcade.Convoy;
import dev.timorousshadow.steelfront.client.arcade.FlakNight;
import dev.timorousshadow.steelfront.client.arcade.Game;
import dev.timorousshadow.steelfront.client.arcade.Pipeworks;
import dev.timorousshadow.steelfront.client.arcade.Sapper;
import dev.timorousshadow.steelfront.client.arcade.Stockpile;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.ArcadePackets;
import dev.timorousshadow.steelfront.net.ArcadePackets.Act;
import dev.timorousshadow.steelfront.net.Net;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class DeskTop extends PaperScreen {
    private record App(String name, String info, int colour, Supplier<ItemStack> icon) {
    }

    private static final App[] TOOLS = {
        new App("Base control", "Power and machines", 0xFF4257E8, () -> stack("circuit_board")),
        new App("Automation", "Rules for machines", 0xFFE0A21E, () -> new ItemStack(Items.REPEATER)),
        new App("Notes", "Shared notes", 0xFF1E8A4C, () -> new ItemStack(Items.WRITABLE_BOOK)),
        new App("Intrusion", "Hack enemy bases", 0xFFAF2218, () -> new ItemStack(Items.TRIPWIRE_HOOK)),
        new App("Videos", "Play on big screens", 0xFF6B4FC0, () -> new ItemStack(dev.timorousshadow.steelfront.Content.block("big_screen")))};
    private static final int[] PAGES = {0, 3, 4, 5, 6};
    private static final App[] GAMES = {
        new App("Sapper", "Clear the minefield", 0xFF465239, () -> new ItemStack(Items.TNT)),
        new App("Convoy", "Deliver without a crash", 0xFF6B6048, () -> new ItemStack(Items.CHEST_MINECART)),
        new App("Stockpile", "Keep the truck level", 0xFFB57F12, () -> new ItemStack(Items.BARREL)),
        new App("Flak Night", "Defend the dark city", 0xFF2B3352, () -> new ItemStack(Items.FIREWORK_ROCKET)),
        new App("Pipeworks", "Beat the oil", 0xFFB5651D, () -> new ItemStack(Items.LIGHTNING_ROD)),
        new App("Radar Duel", "Against another player", 0xFF13795A, () -> new ItemStack(Items.RECOVERY_COMPASS))};
    private static final String[] HOW = {
        "Left-click clears, right-click flags. Middle-click uses a probe, which is always safe. Numbers count the six tiles around.",
        "Arrow keys or WASD steer. Pick up crates, then drive into the green depot. Longer convoys are worth far more. Each delivery leaves a wreck.",
        "Click or press Space to drop a crate. Heavy crates far from the middle tip the truck. Load 20 to send it.",
        "Planes only show in your searchlight. Click to fire where you aim. Shells need half a second to burst, so lead the target.",
        "Click a pipe to turn it. Join the orange inlet to the green outlet. Click the green edge to start the oil early for a bonus.",
        ""};
    private static CompoundTag scores = new CompoundTag();
    private static CompoundTag duel = new CompoundTag();
    private final BlockPos desk;
    private int open = -1;
    private Game game;
    private boolean playing, sent, sweep;
    private long last;

    public DeskTop(BlockPos desk) {
        super(Component.literal("Computer"), 470, 300);
        this.desk = desk;
        order(Act.SCORES, 0, 0);
    }

    private static ItemStack stack(String id) {
        return new ItemStack(dev.timorousshadow.steelfront.Content.item(id));
    }

    public static void receive(ArcadePackets.View packet) {
        if (packet.tag().contains("G0")) {
            scores = packet.tag();
        } else {
            duel = packet.tag();
        }
    }

    private void order(Act act, int which, int value) {
        Net.toServer(new ArcadePackets.Order(desk, act, which, value));
    }

    public void launch(int which) {
        leave();
        open = which;
        playing = sent = false;
        duel = new CompoundTag();
        game = fresh(which);
    }

    public void play() {
        playing = true;
        last = Util.getMillis();
    }

    public Game game() {
        return game;
    }

    private static Game fresh(int which) {
        return switch (which) {
            case 0 -> new Sapper();
            case 1 -> new Convoy();
            case 2 -> new Stockpile();
            case 3 -> new FlakNight();
            case 4 -> new Pipeworks();
            default -> null;
        };
    }

    private void leave() {
        if (open == 5) {
            order(Act.LEAVE, 0, 0);
        }
    }

    @Override
    public void removed() {
        leave();
        super.removed();
    }

    @Override
    public void tick() {
        if (minecraft.player.distanceToSqr(desk.getCenter()) > 64) {
            onClose();
        }
    }

    private float gx() {
        return x + 18;
    }

    private float gy() {
        return y + 60;
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        if (open < 0) {
            Theme.title(g, "Computer", x + 18, y + 13, 18, Theme.RED);
            Theme.header(g, "Tools", "", x + 18, y + 42, 434);
            for (int i = 0; i < TOOLS.length; i++) {
                tile(g, TOOLS[i], x + 18 + i * 88, y + 58, 82, 78, "");
            }
            Theme.header(g, "Games", "High scores are shared by the server", x + 18, y + 146, 434);
            for (int i = 0; i < GAMES.length; i++) {
                ListTag rows = scores.getList("G" + i, Tag.TAG_COMPOUND);
                String best = rows.isEmpty() ? "No score yet" : rows.getCompound(0).getString("Name") + " " + rows.getCompound(0).getInt("Score") + (i == 5 ? " won" : "");
                tile(g, GAMES[i], x + 18 + i % 3 * 147, y + 162 + i / 3 * 62, 140, 56, best);
            }
            return;
        }
        Theme.title(g, GAMES[open].name, x + 18, y + 13, 18, Theme.RED);
        Theme.solid(g, "Back", x + 392, y + 13, 46, 16, 0xFF5B5A67, true, over(x + 392, y + 13, 46, 16), false);
        if (open == 5) {
            duel(g);
            side(g);
            return;
        }
        long now = Util.getMillis();
        if (playing && !game.over) {
            float dt = Math.min(0.1f, (now - last) / 1000f);
            for (float left = dt; left > 0 && !game.over; left -= 0.02f) {
                game.step(Math.min(0.02f, left));
            }
        }
        last = now;
        if (game.over && !sent) {
            sent = true;
            click(0.6f);
            if (game.score > 0) {
                order(Act.SCORE, open, game.score);
            }
        }
        Draw.text(g, Face.PIXEL, game.status(), gx(), y + 44, 7.4f, Theme.WHITE);
        Draw.rect(g, gx() - 1.5f, gy() - 1.5f, Game.W + 3, Game.H + 3, 0xFF33343C);
        Draw.rect(g, gx(), gy(), Game.W, Game.H, Theme.WELL);
        Draw.window(g, gx(), gy(), Game.W, Game.H);
        game.draw(g, gx(), gy(), mx - gx(), my - gy());
        Draw.unwindow(g);
        if (!playing || game.over) {
            Draw.lift(g, 200, () -> {
                Draw.rect(g, gx(), gy(), Game.W, Game.H, 0xC40B0C10);
                float cx = gx() + Game.W / 2;
                Draw.centre(g, Face.TITLE, game.over ? "" + game.score : GAMES[open].name, cx, gy() + 46, 22, game.over ? Theme.YELLOW : Theme.WHITE);
                List<String> lines = Draw.wrap(Face.TEXT, game.over ? game.ending : HOW[open], 7.4f, 236);
                for (int i = 0; i < lines.size(); i++) {
                    Draw.centre(g, Face.TEXT, lines.get(i), cx, gy() + 78 + i * 11, 7.4f, Theme.MUTED);
                }
                Theme.solid(g, game.over ? "Play again" : "Play", cx - 45, gy() + 138, 90, 22, Theme.RED, true, over(cx - 45, gy() + 138, 90, 22), false);
            });
        }
        side(g);
    }

    private void tile(GuiGraphics g, App app, float tx, float ty, float tw, float th, String best) {
        boolean hover = over(tx, ty, tw, th);
        Theme.box(g, tx, ty, tw, th, hover ? 0xFF343340 : Theme.BOX);
        boolean wide = tw > 120;
        float side = wide ? th - 14 : 34, ix = wide ? tx + 7 : tx + (tw - side) / 2, iy = ty + 7;
        Draw.round(g, ix, iy, side, side, 5, app.colour);
        Draw.item(g, app.icon.get(), ix + side / 2 - 12, iy + side / 2 - 12, 24);
        if (wide) {
            float lx = ix + side + 8, room = tw - side - 21;
            Draw.text(g, Face.PIXEL, app.name, lx, ty + 10, 7.4f, Theme.WHITE);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, app.info, 5.8f, room), lx, ty + 23, 5.8f, Theme.MUTED);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, best, 5.8f, room), lx, ty + 37, 5.8f, Theme.YELLOW);
        } else {
            Draw.centre(g, Face.PIXEL, app.name, tx + tw / 2, ty + 48, 7.4f, Theme.WHITE);
            Draw.centre(g, Face.TEXT, Draw.clip(Face.TEXT, app.info, 5.8f, tw - 8), tx + tw / 2, ty + 61, 5.8f, Theme.MUTED);
        }
    }

    private void side(GuiGraphics g) {
        float sx = x + 342;
        if (open != 5) {
            Theme.box(g, sx, y + 60, 110, 34, Theme.BOX);
            Draw.text(g, Face.PIXEL, "Score", sx + 8, y + 65, 6.4f, Theme.MUTED);
            Draw.text(g, Face.TITLE, "" + game.score, sx + 8, y + 75, 13, Theme.YELLOW);
        }
        float top = open == 5 ? y + 60 : y + 102;
        Theme.header(g, open == 5 ? "Most wins" : "Best", "", sx, top, 110);
        ListTag rows = scores.getList("G" + open, Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(10, rows.size()); i++) {
            float ry = top + 19 + i * 14.2f;
            String value = "" + rows.getCompound(i).getInt("Score");
            Draw.text(g, Face.PIXEL, "" + (i + 1), sx + 2, ry, 6.4f, i == 0 ? Theme.YELLOW : Theme.DIM);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, rows.getCompound(i).getString("Name"), 6.4f, 90 - Draw.width(Face.PIXEL, value, 6.4f)), sx + 14, ry, 6.4f, Theme.WHITE);
            Draw.right(g, Face.PIXEL, value, sx + 108, ry, 6.4f, Theme.MUTED);
        }
        if (rows.isEmpty()) {
            Draw.text(g, Face.TEXT, "Nobody yet. Be the first.", sx + 2, top + 20, 6.4f, Theme.DIM);
        }
    }

    private static final float CELL = 16.4f;

    private void sea(GuiGraphics g, float sx, float sy, byte[] cells, byte[] echo, boolean aim) {
        for (int i = 0; i < cells.length; i++) {
            float cx = sx + i % Fleet.SIDE * CELL, cy = sy + i / Fleet.SIDE * CELL;
            boolean hover = aim && cells[i] == 0 && over(cx, cy, CELL, CELL);
            Draw.rect(g, cx + 0.5f, cy + 0.5f, CELL - 1, CELL - 1, hover ? 0xFF1F7A5C : cells[i] == 4 ? 0xFF5A1A14 : 0xFF0E2A24);
            if (cells[i] == 1 || cells[i] >= 3) {
                Draw.rect(g, cx + 2.5f, cy + 2.5f, CELL - 5, CELL - 5, cells[i] == 1 ? 0xFF7E8B96 : Theme.RED);
            } else if (cells[i] == 2) {
                Draw.disc(g, cx + CELL / 2, cy + CELL / 2, 2, 0xFF6F8F88);
            }
            if (echo != null && echo[i] >= 0) {
                Draw.centre(g, Face.PIXEL, "" + echo[i], cx + CELL / 2, cy + CELL / 2 - Draw.half(Face.PIXEL, 8), 8, Theme.GREEN);
            }
        }
    }

    private void duel(GuiGraphics g) {
        float cx = gx() + Game.W / 2;
        if (!duel.contains("Foe")) {
            boolean wait = duel.getBoolean("Waiting");
            Theme.box(g, gx(), gy(), Game.W, Game.H, Theme.WELL);
            Draw.centre(g, Face.PIXEL, wait ? "Waiting for another player" : "Find their fleet before they find yours", cx, gy() + 56, 8.4f, Theme.WHITE);
            List<String> lines = Draw.wrap(Face.TEXT, wait ? "They can join from any computer on the server. Keep this open." : "A hit lets you fire again. Three times per game you can sweep instead: it counts the ship parts in a 3 by 3 area, but it ends your turn.", 7, 240);
            for (int i = 0; i < lines.size(); i++) {
                Draw.centre(g, Face.TEXT, lines.get(i), cx, gy() + 78 + i * 11, 7, Theme.MUTED);
            }
            if (!wait) {
                Theme.solid(g, "Find a player", cx - 50, gy() + 134, 100, 22, Theme.RED, true, over(cx - 50, gy() + 134, 100, 22), false);
            }
            return;
        }
        int result = duel.getInt("Result");
        boolean started = duel.getBoolean("Started"), ready = duel.getBoolean("Ready"), turn = duel.getBoolean("Turn") && started && result == 0;
        String say = result == 1 ? "You won" : result == 2 ? "You lost" : result == 3 ? "Game cancelled" : !started ? ready ? "Waiting for " + duel.getString("Foe") : "Place your fleet" : turn ? "Your turn" : duel.getString("Foe") + "'s turn";
        Draw.text(g, Face.PIXEL, say, gx(), y + 44, 7.4f, turn || result == 1 ? Theme.GREEN : result == 2 ? Theme.RED : Theme.WHITE);
        Draw.right(g, Face.TEXT, duel.getString("Note"), gx() + Game.W, y + 44, 6.6f, Theme.MUTED);
        float two = gx() + Game.W - CELL * Fleet.SIDE;
        Draw.text(g, Face.PIXEL, "Your fleet", gx(), gy() + 2, 6.4f, Theme.MUTED);
        Draw.text(g, Face.PIXEL, duel.getString("Foe"), two, gy() + 2, 6.4f, Theme.MUTED);
        sea(g, gx(), gy() + 13, duel.getByteArray("Mine"), null, false);
        sea(g, two, gy() + 13, duel.getByteArray("Theirs"), duel.getByteArray("Echo"), turn);
        float by = gy() + 174;
        if (result > 0) {
            Theme.solid(g, "Play again", gx(), by, 90, 20, Theme.RED, true, over(gx(), by, 90, 20), false);
        } else if (!started) {
            Theme.solid(g, "Move ships", gx(), by, 90, 20, 0xFF5B5A67, !ready, over(gx(), by, 90, 20), false);
            Theme.solid(g, "Ready", gx() + 98, by, 70, 20, Theme.RED, !ready, over(gx() + 98, by, 70, 20), false);
        } else {
            int n = duel.getInt("Sweeps");
            Theme.solid(g, sweep ? "Sweep: pick a tile" : "Sweep (" + n + " left)", two, by, CELL * Fleet.SIDE, 20, sweep ? 0xFF1E8A4C : 0xFF5B5A67, turn && n > 0, over(two, by, CELL * Fleet.SIDE, 20), false);
        }
    }

    @Override
    protected boolean press(int button) {
        if (open < 0) {
            for (int i = 0; i < TOOLS.length; i++) {
                if (over(x + 18 + i * 88, y + 58, 82, 78)) {
                    click(1.1f);
                    if (PAGES[i] == 6) {
                        VideoScreen.look(desk);
                    } else if (PAGES[i] == 5) {
                        minecraft.setScreen(new HackScreen(desk));
                    } else {
                        ComputerScreen.page(PAGES[i]);
                        minecraft.setScreen(new ComputerScreen(desk));
                    }
                    return true;
                }
            }
            for (int i = 0; i < GAMES.length; i++) {
                if (over(x + 18 + i % 3 * 147, y + 162 + i / 3 * 62, 140, 56)) {
                    click(1.1f);
                    launch(i);
                    return true;
                }
            }
            return false;
        }
        if (over(x + 392, y + 13, 46, 16)) {
            click(0.9f);
            leave();
            open = -1;
            game = null;
            return true;
        }
        float cx = gx() + Game.W / 2;
        if (open == 5) {
            return pressDuel(cx);
        }
        if (!playing || game.over) {
            if (over(cx - 45, gy() + 138, 90, 22)) {
                click(1.1f);
                if (game.over) {
                    game = fresh(open);
                    sent = false;
                }
                play();
                return true;
            }
            return false;
        }
        if (over(gx(), gy(), Game.W, Game.H)) {
            game.click(mx - gx(), my - gy(), button);
            return true;
        }
        return false;
    }

    private boolean pressDuel(float cx) {
        if (!duel.contains("Foe")) {
            if (!duel.getBoolean("Waiting") && over(cx - 50, gy() + 134, 100, 22)) {
                click(1.1f);
                order(Act.SEEK, 0, 0);
                return true;
            }
            return false;
        }
        float by = gy() + 174, two = gx() + Game.W - CELL * Fleet.SIDE;
        if (duel.getInt("Result") > 0) {
            if (over(gx(), by, 90, 20)) {
                click(1.1f);
                duel = new CompoundTag();
                order(Act.SCORES, 0, 0);
                order(Act.SEEK, 0, 0);
                return true;
            }
        } else if (!duel.getBoolean("Started")) {
            if (over(gx(), by, 90, 20) || over(gx() + 98, by, 70, 20)) {
                click(1);
                order(Act.SHUFFLE, 0, over(gx(), by, 90, 20) ? 0 : 1);
                return true;
            }
        } else if (duel.getBoolean("Turn")) {
            if (over(two, by, CELL * Fleet.SIDE, 20) && duel.getInt("Sweeps") > 0) {
                sweep = !sweep;
                click(1);
                return true;
            }
            int c = (int) Math.floor((mx - two) / CELL), r = (int) Math.floor((my - gy() - 13) / CELL);
            if (c >= 0 && r >= 0 && c < Fleet.SIDE && r < Fleet.SIDE) {
                click(sweep ? 1.4f : 0.8f);
                order(sweep ? Act.SWEEP : Act.FIRE, 0, r * Fleet.SIDE + c);
                sweep = false;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (game != null && playing && !game.over && key != GLFW.GLFW_KEY_ESCAPE) {
            game.key(key);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
