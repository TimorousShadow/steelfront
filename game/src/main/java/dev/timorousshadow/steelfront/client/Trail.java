package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class Trail {
    private record Step(BlockPos at, double cost) {
    }

    private static List<BlockPos> path = List.of();
    private static BlockPos target;
    private static String label = "";

    private Trail() {
    }

    public static void clear() {
        path = List.of();
        target = null;
    }

    static BlockPos target() {
        return target;
    }

    static int length() {
        return path.size();
    }

    private static boolean open(Level level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty();
    }

    private static boolean stand(Level level, BlockPos p) {
        return open(level, p) && open(level, p.above()) && !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty();
    }

    static List<BlockPos> find(Level level, BlockPos from, BlockPos to) {
        Map<BlockPos, BlockPos> came = new HashMap<>();
        Map<BlockPos, Double> cost = new HashMap<>();
        PriorityQueue<Step> open = new PriorityQueue<>(Comparator.comparingDouble(Step::cost));
        open.add(new Step(from, 0));
        cost.put(from, 0.0);
        came.put(from, null);
        BlockPos best = from;
        for (int n = 0; n < 1400 && !open.isEmpty(); n++) {
            BlockPos at = open.poll().at;
            if (at.distSqr(to) < best.distSqr(to)) {
                best = at;
            }
            if (at.distSqr(to) <= 2) {
                break;
            }
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos side = at.relative(d);
                BlockPos next = null;
                if (stand(level, side)) {
                    next = side;
                } else if (open(level, at.above(2)) && stand(level, side.above())) {
                    next = side.above();
                } else if (open(level, side) && open(level, side.above())) {
                    for (int down = 1; down <= 3 && next == null; down++) {
                        next = stand(level, side.below(down)) ? side.below(down) : null;
                    }
                }
                if (next == null) {
                    continue;
                }
                double c = cost.get(at) + 1 + Math.abs(next.getY() - at.getY()) * 0.4;
                if (c < cost.getOrDefault(next, Double.MAX_VALUE)) {
                    cost.put(next, c);
                    came.put(next, at);
                    open.add(new Step(next, c + Math.sqrt(next.distSqr(to))));
                }
            }
        }
        List<BlockPos> path = new ArrayList<>();
        for (BlockPos p = best; p != null; p = came.get(p)) {
            path.add(p);
        }
        Collections.reverse(path);
        return path;
    }

    private static BlockPos edge(LocalPlayer player) {
        Level level = player.level();
        BlockPos best = null;
        double near = Double.MAX_VALUE;
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * i / 8;
            for (int far = 2; far < 70 && far < near; far++) {
                int x = Mth.floor(player.getX() + Math.cos(a) * far);
                int z = Mth.floor(player.getZ() + Math.sin(a) * far);
                if (level.getChunkSource().hasChunk(x >> 4, z >> 4) && level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) < player.getY() - 16) {
                    near = far;
                    best = new BlockPos(x, player.getBlockY(), z);
                }
            }
        }
        return best;
    }

    private static BlockPos near(LocalPlayer player, int reach, int tall, java.util.function.Predicate<BlockPos> test) {
        BlockPos best = null;
        for (BlockPos p : BlockPos.betweenClosed(player.blockPosition().offset(-reach, -tall, -reach), player.blockPosition().offset(reach, tall, reach))) {
            if ((best == null || p.distSqr(player.blockPosition()) < best.distSqr(player.blockPosition())) && test.test(p)) {
                best = p.immutable();
            }
        }
        return best;
    }

    private static boolean bare(Level level, BlockPos p) {
        for (Direction d : Direction.values()) {
            if (level.getBlockState(p.relative(d)).isAir()) {
                return true;
            }
        }
        return false;
    }

    public static void tick(LocalPlayer player) {
        if (!QuestScreen.active()) {
            clear();
            return;
        }
        if (player.tickCount % 20 == 0) {
            Level level = player.level();
            target = null;
            switch (QuestScreen.step()) {
                case 0 -> {
                    target = player.onGround() ? edge(player) : null;
                    label = "Jump here";
                }
                case 2 -> {
                    target = near(player, 20, 14, p -> level.getBlockState(p).is(BlockTags.IRON_ORES) && bare(level, p));
                    label = "Iron ore";
                }
                case 3 -> {
                    target = near(player, 20, 5, p -> level.getBlockState(p).is(Blocks.CRAFTING_TABLE));
                    label = "Crafting table";
                }
                default -> {
                }
            }
            path = target == null || !player.onGround() ? List.of() : find(level, player.blockPosition(), target);
        }
    }

    private static void arrow(GuiGraphics g, Vec3 mid, Vec3 way, float alpha, float w, float h) {
        Vec3 side = new Vec3(-way.z, 0, way.x).scale(0.34);
        Vec3 tip = mid.add(way.scale(0.34));
        Vec3 back = mid.subtract(way.scale(0.3));
        Vec3 notch = mid.subtract(way.scale(0.04));
        float[] t = Hud.project(tip, w, h);
        float[] l = Hud.project(back.add(side), w, h);
        float[] r = Hud.project(back.subtract(side), w, h);
        float[] n = Hud.project(notch, w, h);
        if (t == null || l == null || r == null || n == null) {
            return;
        }
        int colour = Draw.fade(0xFFFFC43D, alpha);
        for (float[] s : new float[][]{l, r}) {
            boolean turn = (s[0] - t[0]) * (n[1] - t[1]) - (s[1] - t[1]) * (n[0] - t[0]) > 0;
            if (turn) {
                Draw.convex(g, colour, t[0], t[1], s[0], s[1], n[0], n[1]);
            } else {
                Draw.convex(g, colour, t[0], t[1], n[0], n[1], s[0], s[1]);
            }
        }
    }

    static void marker(GuiGraphics g, LocalPlayer player, float partial, Vec3 at, String name, int colour, float w, float h) {
        double far = at.distanceTo(player.position());
        Vec3 eye = Hud.eye();
        Vec3 seen = far > 160 ? eye.add(at.subtract(eye).normalize().scale(160)) : at;
        float turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(at.z - eye.z, at.x - eye.x)) - 90 - player.getViewYRot(partial));
        float[] p = Math.abs(turn) > 80 ? null : Hud.project(seen, w, h);
        if (p == null || p[0] < 14 || p[0] > w - 14) {
            float sx = w / 2 + (turn < 0 ? -w * 0.2f : w * 0.2f);
            float dir = turn < 0 ? -1 : 1;
            Draw.diamond(g, sx, h * 0.46f, 7, 0xC0101115);
            Draw.convex(g, colour, sx + dir * 4, h * 0.46f, sx - dir * 2.4f, h * 0.46f - 3.6f * dir, sx - dir * 2.4f, h * 0.46f + 3.6f * dir);
            return;
        }
        float py = Mth.clamp(p[1], 40, h - 90);
        Draw.diamond(g, p[0], py, 5.6f, 0xD0101115);
        Draw.diamond(g, p[0], py, 4, colour);
        String text = name + "  " + (int) far + " m";
        float tw = Draw.width(Face.TEXT, text, 6.4f) + 8;
        Draw.rect(g, p[0] - tw / 2, py + 8, tw, 10, 0xB0101115);
        Draw.centre(g, Face.TEXT, text, p[0], py + 13 - Draw.half(Face.TEXT, 6.4f), 6.4f, Theme.WHITE);
    }

    static void points(GuiGraphics g, LocalPlayer player, float partial, float w, float h) {
        for (Atlas.Point p : Atlas.all()) {
            if (p.shown && p.world.equals(Atlas.world())) {
                marker(g, player, partial, new Vec3(p.x + 0.5, p.y + 1.5, p.z + 0.5), p.name, 0xFF000000 | p.colour, w, h);
            }
        }
        Locator.draw(g, player, partial, w, h);
    }

    public static void draw(GuiGraphics g, LocalPlayer player, float partial, float w, float h) {
        points(g, player, partial, w, h);
        if (target == null) {
            return;
        }
        float time = (player.tickCount + partial) / 5;
        for (int i = 1; i < Math.min(18, path.size()); i++) {
            Vec3 a = Vec3.atBottomCenterOf(path.get(i - 1));
            Vec3 b = Vec3.atBottomCenterOf(path.get(i));
            if (b.distanceToSqr(player.position()) > 1.6) {
                float wave = 0.45f + 0.55f * Math.max(0, Mth.cos(time - i * 0.9f));
                arrow(g, b.add(0, 0.06, 0), new Vec3(b.x - a.x, 0, b.z - a.z).normalize(), wave * (1 - i / 20f), w, h);
            }
        }
        marker(g, player, partial, Vec3.atCenterOf(target).add(0, 1.2, 0), label, 0xFFFFC43D, w, h);
    }
}
