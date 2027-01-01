package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.economy.Look;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Ranks;
import dev.timorousshadow.steelfront.net.CardPacket;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Overhead {
    private static final float WIDE = 46, BAR = 2.4f, NAME = 7.6f, SMALL = 5.4f, SIZE = 0.0142f;

    private static final java.util.Map<Player, int[]> SEEN = new java.util.WeakHashMap<>();
    private static final java.util.Map<Player, float[]> LAG = new java.util.WeakHashMap<>();

    private Overhead() {
    }

    private static boolean shows(Minecraft mc, Player player) {
        double far = mc.player.distanceToSqr(player);
        if (player == mc.player ? mc.options.getCameraType().isFirstPerson() || mc.screen != null : player.isInvisible() || player.isSpectator() || far > 64 * 64 || player.isDiscrete() && far > 64) {
            return false;
        }
        if (player.getVehicle() instanceof VehicleEntity) {
            return false;
        }
        int[] known = SEEN.computeIfAbsent(player, p -> new int[]{-100, 0});
        if (Math.abs(mc.player.tickCount - known[0]) >= 4) {
            known[0] = mc.player.tickCount;
            known[1] = mc.level.clip(new ClipContext(Hud.eye(), player.getEyePosition(), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS ? 1 : 0;
        }
        return known[1] == 1;
    }

    public static void render(GuiGraphics g, float partial, float w, float h) {
        Minecraft mc = Minecraft.getInstance();
        List<? extends Player> players = mc.level.players().stream().filter(p -> shows(mc, p)).sorted(Comparator.comparingDouble(p -> -p.getEyePosition().distanceToSqr(Hud.eye()))).toList();
        float z = 0;
        for (Player player : players) {
            Vec3 at = player.getPosition(partial).add(0, player.getBbHeight() + 0.32 + GearLayer.tall(player) + (player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(dev.timorousshadow.steelfront.god.GodItems.item("atef_crown")) ? 0.6 : 0), 0);
            float[] foot = Hud.project(at, w, h);
            float[] top = Hud.project(at.add(0, 1, 0), w, h);
            if (foot == null || top == null) {
                continue;
            }
            double far = at.distanceTo(Hud.eye());
            float scale = Mth.clamp((float) (h * 0.95 / Math.max(1, far)) * SIZE, 0.42f, 1);
            float alpha = Mth.clamp((64 - (float) far) / 10, 0, 1);
            g.flush();
            g.pose().pushPose();
            g.pose().translate(foot[0], foot[1], z);
            g.pose().scale(scale, scale, 1);
            float before = Draw.scale;
            Draw.scale = before * scale;
            plate(g, player, alpha);
            if (Settings.get().bubbles) {
                CardPacket.Card card = card(player);
                Bubbles.draw(g, player.getUUID(), -BAR - (Look.find(card.looks(), Look.Kind.TITLE) == null && card.faction().isEmpty() ? 13 : 20.5f), alpha);
            }
            Draw.scale = before;
            g.pose().popPose();
            z += 0.5f;
        }
        for (var npc : mc.level.getEntitiesOfClass(dev.timorousshadow.steelfront.world.NpcEntity.class, mc.player.getBoundingBox().inflate(28))) {
            Vec3 at = npc.getPosition(partial).add(0, npc.getBbHeight() + 0.3, 0);
            float[] foot = Hud.project(at, w, h);
            if (foot == null || mc.level.clip(new ClipContext(Hud.eye(), npc.getEyePosition(), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() != HitResult.Type.MISS) {
                continue;
            }
            float far = (float) at.distanceTo(Hud.eye());
            float scale = Mth.clamp((float) (h * 0.95 / Math.max(1, far)) * SIZE, 0.42f, 1);
            float alpha = Mth.clamp((28 - far) / 6, 0, 1);
            g.flush();
            g.pose().pushPose();
            g.pose().translate(foot[0], foot[1], z);
            g.pose().scale(scale, scale, 1);
            float before = Draw.scale;
            Draw.scale = before * scale;
            var role = npc.role();
            float wide = wide("", role.name, role.title, "");
            strip(g, null, null, "", 0, 0, role.name, role.title, Draw.mix(0xFF000000 | role.colour, 0xFFFFFFFF, 0.25f), "", 0, wide, 20.5f, -20.5f, alpha);
            Draw.scale = before;
            g.pose().popPose();
            z += 0.5f;
        }
    }

    private static void plate(GuiGraphics g, Player player, float alpha) {
        plate(g, player, card(player), alpha);
    }

    static CardPacket.Card card(Player player) {
        return CardPacket.KNOWN.getOrDefault(player.getUUID(), new CardPacket.Card(player.getUUID(), Ranks.Rank.PLAYER, "", "", 0xC9C8D2, List.of(), Faction.Relation.NEUTRAL));
    }

    static void ink(GuiGraphics g, Look look, String text, float cx, float y, float size, int plain, float alpha) {
        if (look == null || look.b.isEmpty()) {
            Draw.centre(g, Face.BOLD, text, cx, y, size, Draw.fade(look == null ? plain : 0xFF000000 | look.first(), alpha));
            return;
        }
        float at = cx - Draw.width(Face.BOLD, text, size) / 2;
        for (int i = 0; i < text.length(); i++) {
            String c = text.substring(i, i + 1);
            Draw.text(g, Face.BOLD, c, at + Draw.width(Face.BOLD, text.substring(0, i), size), y, size, Draw.fade(0xFF000000 | look.at(i / (float) Math.max(1, text.length() - 1)), alpha));
        }
    }

    static void back(GuiGraphics g, Look look, float x, float y, float w, float h, float alpha) {
        Draw.vertical(g, x, y, w, h, Draw.fade(0xE0000000 | look.first(), alpha), Draw.fade(0xE8000000 | look.at(1), alpha));
        switch (look.style) {
            case "camo" -> {
                for (int i = 0; i * 5 < w; i++) {
                    for (int j = 0; j * 4 < h; j++) {
                        int n = (i * 73 + j * 151 + i * j * 37) % 11;
                        if (n < 5) {
                            Draw.rect(g, x + i * 5, y + j * 4, Math.min(5, w - i * 5), Math.min(4, h - j * 4), Draw.fade(n < 2 ? 0x38000000 : 0x1EFFFFFF, alpha));
                        }
                    }
                }
            }
            case "hazard" -> {
                for (int i = 0; i * 6 < w; i++) {
                    Draw.rect(g, x + i * 6, y, Math.min(6, w - i * 6), 1.8f, Draw.fade(i % 2 == 0 ? 0xFFE8B42C : 0xFF17150F, alpha));
                }
            }
            case "grid" -> {
                for (float i = 8; i < w; i += 8) {
                    Draw.rect(g, x + i, y, 0.6f, h, Draw.fade(0x1C40F090, alpha));
                }
                for (float j = 6; j < h; j += 8) {
                    Draw.rect(g, x, y + j, w, 0.6f, Draw.fade(0x1C40F090, alpha));
                }
            }
            case "stars" -> {
                for (int i = 0; i < 14; i++) {
                    float s = i % 3 == 0 ? 1.4f : 0.9f;
                    float in = 1.4f + (i * 47 % 97) / 97f * 4;
                    Draw.rect(g, i % 2 == 0 ? x + in : x + w - in - s, y + 2 + (i * 31 % 53) / 53f * (h - 5), s, s, Draw.fade(0xB0FFE9A8, alpha));
                }
            }
            default -> {
            }
        }
    }

    private static float chip(String rank) {
        return rank.isEmpty() ? 0 : Draw.width(Face.PIXEL, rank, 5.4f) + 7;
    }

    private static String rank(CardPacket.Card card) {
        return card.rank() == Ranks.Rank.PLAYER ? "" : card.rank().title();
    }

    private static float wide(String rank, String name, String left, String right) {
        float top = chip(rank) + (rank.isEmpty() ? 0 : 4) + Draw.width(Face.BOLD, name, NAME);
        float low = Draw.width(Face.BOLD, left, SMALL) + (left.isEmpty() || right.isEmpty() ? 0 : 7) + Draw.width(Face.TEXT, right, SMALL);
        return Math.max(left.isEmpty() && right.isEmpty() ? WIDE : 68, Math.max(top, low) + 16);
    }

    static float wide(Player player, CardPacket.Card card) {
        Look title = Look.find(card.looks(), Look.Kind.TITLE);
        return wide(rank(card), player.getGameProfile().getName(), title == null ? "" : title.name, card.faction());
    }

    private static void slab(GuiGraphics g, Look style, float x, float y, float w, float h, float alpha) {
        int top = style == null ? 0xB0282832 : 0xE0000000 | style.first();
        int low = style == null ? 0xCC111116 : 0xE8000000 | style.at(1);
        float see = style == null ? alpha * Fit.backdrop() : alpha;
        int a = Draw.fade(top, see);
        int b = Draw.fade(low, see);
        if (style == null) {
            Draw.vertical(g, x + 1, y, w - 2, h, a, b);
        } else {
            back(g, style, x + 1, y, w - 2, h, alpha);
        }
        Draw.vertical(g, x, y + 1, 1, h - 1, a, b);
        Draw.vertical(g, x + w - 1, y + 1, 1, h - 1, a, b);
        Draw.rect(g, x + 1, y, w - 2, 0.6f, Draw.fade(0x38FFFFFF, alpha));
    }

    private static void strip(GuiGraphics g, Look style, Look colour, String rank, int fill, int over, String name, String left, int leftInk, String right, int rightInk, float w, float h, float y, float alpha) {
        slab(g, style, -w / 2, y, w, h, alpha);
        float chip = chip(rank);
        float gap = rank.isEmpty() ? 0 : 4;
        float nw = Draw.width(Face.BOLD, name, NAME);
        float at = -(chip + gap + nw) / 2;
        float mid = y + (left.isEmpty() && right.isEmpty() ? h / 2 : 6.6f);
        if (!rank.isEmpty()) {
            Draw.rect(g, at + 0.6f, mid - 3.8f, chip - 1.2f, 7.6f, Draw.fade(fill, alpha));
            Draw.rect(g, at, mid - 3.2f, chip, 6.4f, Draw.fade(fill, alpha));
            Draw.rect(g, at + 0.6f, mid + 2.9f, chip - 1.2f, 0.9f, Draw.fade(Draw.mix(fill, 0xFF000000, 0.32f), alpha));
            Draw.centre(g, Face.PIXEL, rank, at + chip / 2, mid - 0.2f - Draw.half(Face.PIXEL, 5.4f), 5.4f, Draw.fade(over, alpha));
        }
        ink(g, colour, name, at + chip + gap + nw / 2, mid - Draw.half(Face.BOLD, NAME), NAME, Theme.WHITE, alpha);
        if (left.isEmpty() && right.isEmpty()) {
            return;
        }
        float lw = Draw.width(Face.BOLD, left, SMALL);
        float dot = left.isEmpty() || right.isEmpty() ? 0 : 7;
        float sx = -(lw + dot + Draw.width(Face.TEXT, right, SMALL)) / 2;
        float low = y + 15.2f;
        Draw.text(g, Face.BOLD, left, sx, low - Draw.half(Face.BOLD, SMALL), SMALL, Draw.fade(leftInk, alpha));
        if (dot > 0) {
            Draw.rect(g, sx + lw + 2.9f, low - 0.6f, 1.2f, 1.2f, Draw.fade(0xFF9A99A6, alpha));
        }
        Draw.text(g, Face.TEXT, right, sx + lw + dot, low - Draw.half(Face.TEXT, SMALL), SMALL, Draw.fade(rightInk, alpha));
    }

    static void plate(GuiGraphics g, Player player, CardPacket.Card card, float alpha) {
        Look title = Look.find(card.looks(), Look.Kind.TITLE);
        String name = player.getGameProfile().getName();
        String left = title == null ? "" : title.name;
        String rank = rank(card);
        float w = wide(rank, name, left, card.faction());
        float h = left.isEmpty() && card.faction().isEmpty() ? 13 : 20.5f;
        float y = -h - BAR;
        int ink = switch (card.relation()) {
            case OWN -> 0xFF7CF0A8;
            case ALLY -> 0xFF9CC8F2;
            case ENEMY -> 0xFFFF7A6C;
            case NEUTRAL -> 0xFFD6D5DE;
        };
        strip(g, Look.find(card.looks(), Look.Kind.PLATE), Look.find(card.looks(), Look.Kind.NAME), rank, 0xFF000000 | card.rank().fill, card.rank() == Ranks.Rank.VIP ? 0xFF3A2A08 : Theme.WHITE, name, left, title == null ? 0 : 0xFF000000 | title.first(), card.faction(), ink, w, h, y, alpha);
        float health = Mth.clamp(player.getHealth() / player.getMaxHealth(), 0, 1);
        long now = net.minecraft.Util.getMillis();
        float[] lag = LAG.computeIfAbsent(player, p -> new float[]{health, now % 1000000});
        float past = Mth.clamp((now % 1000000 - lag[1]) / 1000f, 0, 0.1f);
        lag[1] = now % 1000000;
        lag[0] = Math.max(health, lag[0] - past * 0.45f);
        float full = w - 2;
        float x = -w / 2 + 1;
        Draw.rect(g, x, -BAR, full, BAR, Draw.fade(0xE0220F13, alpha));
        Draw.rect(g, x, -BAR, full * lag[0], BAR, Draw.fade(0xFFFFD9B0, alpha));
        Draw.vertical(g, x, -BAR, full * health, BAR, Draw.fade(0xFFFF5262, alpha), Draw.fade(0xFFDA2032, alpha));
    }
}
