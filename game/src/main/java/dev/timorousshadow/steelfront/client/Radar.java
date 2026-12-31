package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.industry.Fluids;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.CardPacket;
import dev.timorousshadow.steelfront.net.FactionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public final class Radar {
    private static final int SIDE = 128, VIEW = 88;
    private static final float SIZE = 88;
    private static final ResourceLocation ID = Steelfront.id("radar");
    private static DynamicTexture texture;
    private static int ox, oz, drawn = -1000;

    private Radar() {
    }

    private static int shade(int colour, float light) {
        int r = Mth.clamp((int) ((colour >> 16 & 255) * light), 0, 255);
        int g = Mth.clamp((int) ((colour >> 8 & 255) * light), 0, 255);
        int b = Mth.clamp((int) ((colour & 255) * light), 0, 255);
        return 0xFF000000 | b << 16 | g << 8 | r;
    }

    static final int VOID = 0xFF17131A;

    static int column(net.minecraft.world.level.Level level, BlockPos.MutableBlockPos p, int x, int z, int from, int before) {
        p.set(x, from == Integer.MAX_VALUE ? level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1 : from, z);
        MapColor colour = level.getBlockState(p).getMapColor(level, p);
        for (int down = 0; colour == MapColor.NONE && down < 12; down++) {
            p.move(0, -1, 0);
            colour = level.getBlockState(p).getMapColor(level, p);
        }
        int y = p.getY();
        float light;
        if (colour == MapColor.WATER) {
            int deep = 0;
            while (deep < 9 && !level.getFluidState(p.move(0, -1, 0)).isEmpty()) {
                deep++;
            }
            light = 0.98f - deep * 0.045f;
        } else {
            int rise = before == Integer.MIN_VALUE ? 0 : Mth.clamp(y - before, -4, 4);
            light = 0.84f + rise * 0.075f + (Math.floorMod(y, 8) == 0 ? -0.05f : 0);
        }
        p.setY(y);
        return colour == MapColor.NONE ? VOID : shade(colour.col, light);
    }

    public static void tick(Minecraft mc, LocalPlayer player) {
        int wait = Quality.now() == Quality.LOW ? 30 : 10;
        int age = Math.abs(player.tickCount - drawn);
        boolean still = Math.abs(player.getBlockX() - SIDE / 2 - ox) < 5 && Math.abs(player.getBlockZ() - SIDE / 2 - oz) < 5;
        if (!Layout.on("map") || age < (still ? wait * 4 : wait)) {
            return;
        }
        drawn = player.tickCount;
        if (texture == null) {
            texture = new DynamicTexture(SIDE, SIDE, false);
            mc.getTextureManager().register(ID, texture);
        }
        NativeImage image = texture.getPixels();
        ox = player.getBlockX() - SIDE / 2;
        oz = player.getBlockZ() - SIDE / 2;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        boolean roof = mc.level.dimensionType().hasCeiling();
        for (int i = 0; i < SIDE; i++) {
            int before = Integer.MIN_VALUE;
            for (int j = 0; j < SIDE; j++) {
                int x = ox + i;
                int z = oz + j;
                image.setPixelRGBA(i, j, column(mc.level, p, x, z, roof ? player.getBlockY() : Integer.MAX_VALUE, before));
                before = p.getY();
            }
        }
        texture.upload();
    }

    private static void letter(GuiGraphics g, String s, float x, float y, int colour) {
        Theme.box(g, x - 5, y - 5, 10, 10, 0xE019181D);
        Draw.centre(g, Face.TITLE, s, x, y - Draw.half(Face.TITLE, 6.4f), 6.4f, colour);
    }

    public static void draw(GuiGraphics g, LocalPlayer player, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (texture == null) {
            return;
        }
        float glass = Layout.glass();
        float left = 11;
        float top = 11;
        float wide = SIZE + 10;
        float high = SIZE + 37;
        Theme.notched(g, left - 5, top - 5, wide + 10, high + 10, 4, Draw.fade(0xFF19181D, glass));
        Theme.inside(g, left, top, wide, high, 1.8f, Draw.fade(0xFF24232B, glass), Draw.fade(0xFF18181D, glass));
        Draw.window(g, left + 1.8f, top + 1.8f, wide - 3.6f, high - 3.6f);
        Draw.glow(g, left + 20, top, 60, 34, 0x26F03A28);
        Draw.unwindow(g);
        Theme.open(g, left, top, wide, high, 1.8f, Theme.FRAME);
        FactionPacket f = FactionPacket.last;
        int here = f.claim(player.getBlockX() >> 4, player.getBlockZ() >> 4);
        String owner = here == 0 ? "Wilderness" : (here & 0xFFFFFF) == dev.timorousshadow.steelfront.world.SafeZone.COLOUR ? "Safe zone" : here >>> 24 == 0xFF ? f.name() : f.others().stream().filter(o -> (o.colour() & 0xFFFFFF) == (here & 0xFFFFFF)).map(FactionPacket.Other::name).findFirst().orElse("Claimed");
        Theme.title(g, Draw.clip(Face.TITLE, owner, 8, SIZE - 2), left + 6, top + 6, 8, here == 0 ? Theme.RED : here | 0xFF000000);
        float x = left + 5;
        float y = top + 19;
        float step = SIZE / VIEW;
        double px = Mth.lerp(partial, player.xo, player.getX());
        double pz = Mth.lerp(partial, player.zo, player.getZ());
        float u = (float) Mth.clamp(px - ox - VIEW / 2.0, 0, SIDE - VIEW);
        float v = (float) Mth.clamp(pz - oz - VIEW / 2.0, 0, SIDE - VIEW);
        Draw.rect(g, x - 1, y - 1, SIZE + 2, SIZE + 2, 0xFF0D0E11);
        Draw.window(g, x, y, SIZE, SIZE);
        g.pose().pushPose();
        g.pose().translate(x - u * step, y - v * step, 0);
        g.pose().scale(step, step, 1);
        g.blit(ID, 0, 0, SIDE, SIDE, 0, 0, SIDE, SIDE, SIDE, SIDE);
        g.pose().popPose();
        double wx = ox + u;
        double wz = oz + v;
        Draw.lift(g, 5, () -> {
            for (int cx = (int) Math.floor(wx) >> 4; cx <= (int) (wx + VIEW) >> 4; cx++) {
                for (int cz = (int) Math.floor(wz) >> 4; cz <= (int) (wz + VIEW) >> 4; cz++) {
                    int c = f.claim(cx, cz);
                    float x0 = x + (float) (cx * 16 - wx) * step;
                    float y0 = y + (float) (cz * 16 - wz) * step;
                    float d = 16 * step;
                    if (c == 0) {
                        Draw.rect(g, x0, y0, d, 0.4f, 0x18000000);
                        Draw.rect(g, x0, y0, 0.4f, d, 0x18000000);
                        continue;
                    }
                    Draw.rect(g, x0, y0, d, d, c & 0xFFFFFF | 0x48000000);
                    int line = c | 0xFF000000;
                    if (f.claim(cx, cz - 1) != c) {
                        Draw.rect(g, x0, y0, d, 1.1f, line);
                    }
                    if (f.claim(cx, cz + 1) != c) {
                        Draw.rect(g, x0, y0 + d - 1.1f, d, 1.1f, line);
                    }
                    if (f.claim(cx - 1, cz) != c) {
                        Draw.rect(g, x0, y0, 1.1f, d, line);
                    }
                    if (f.claim(cx + 1, cz) != c) {
                        Draw.rect(g, x0 + d - 1.1f, y0, 1.1f, d, line);
                    }
                }
            }
            Draw.vertical(g, x, y, SIZE, 9, 0x60000000, 0);
            Draw.vertical(g, x, y + SIZE - 9, SIZE, 9, 0, 0x60000000);
            Draw.sideways(g, x, y, 9, SIZE, 0x60000000, 0);
            Draw.sideways(g, x + SIZE - 9, y, 9, SIZE, 0, 0x60000000);
            letter(g, "N", x + SIZE / 2, y + 6, Theme.RED);
            letter(g, "S", x + SIZE / 2, y + SIZE - 6, Theme.WHITE);
            letter(g, "W", x + 6, y + SIZE / 2, Theme.WHITE);
            letter(g, "E", x + SIZE - 6, y + SIZE / 2, Theme.WHITE);
            for (var strike : dev.timorousshadow.steelfront.net.StrikePacket.LIVE) {
                if (strike.at.mine()) {
                    float sx = x + Mth.clamp((float) (strike.at.x() + 0.5 - wx) * step, 5, SIZE - 5);
                    float sy = y + Mth.clamp((float) (strike.at.z() + 0.5 - wz) * step, 5, SIZE - 5);
                    float pulse = 4 + player.tickCount % 20 * 0.3f;
                    Draw.rhomb(g, sx, sy, pulse, 1.2f, Theme.RED);
                    Draw.diamond(g, sx, sy, 2.4f, Theme.RED);
                }
            }
            for (var mark : dev.timorousshadow.steelfront.net.EventPacket.live) {
                boolean post = mark.kind() == dev.timorousshadow.steelfront.net.EventPacket.Kind.OUTPOST;
                float sx = (float) (mark.x() + 0.5 - wx) * step;
                float sy = (float) (mark.z() + 0.5 - wz) * step;
                if (mark.kind() == dev.timorousshadow.steelfront.net.EventPacket.Kind.STORM || mark.kind() == dev.timorousshadow.steelfront.net.EventPacket.Kind.RADIATION || post && (sx < 0 || sy < 0 || sx > SIZE || sy > SIZE)) {
                    continue;
                }
                sx = x + Mth.clamp(sx, 5, SIZE - 5);
                sy = y + Mth.clamp(sy, 5, SIZE - 5);
                Draw.rect(g, sx - 3.4f, sy - 3.4f, 6.8f, 6.8f, 0xFF101115);
                Draw.rect(g, sx - 2.4f, sy - 2.4f, 4.8f, 4.8f, post ? 0xFF000000 | mark.colour() : Theme.YELLOW);
            }
            for (var mark : dev.timorousshadow.steelfront.net.MarkPackets.Seen.LIVE) {
                float sx = x + Mth.clamp((float) (mark.mark.at().x - wx) * step, 4, SIZE - 4);
                float sy = y + Mth.clamp((float) (mark.mark.at().z - wz) * step, 4, SIZE - 4);
                Draw.diamond(g, sx, sy, 3.4f, 0xFF101115);
                Draw.diamond(g, sx, sy, 2.3f, Theme.YELLOW);
            }
            for (Player other : mc.level.players()) {
                CardPacket.Card card = CardPacket.KNOWN.get(other.getUUID());
                boolean friend = card != null && (card.relation() == Faction.Relation.OWN || card.relation() == Faction.Relation.ALLY);
                float dx = (float) (other.getX() - wx) * step;
                float dy = (float) (other.getZ() - wz) * step;
                if (other != player && friend && dx > 2 && dy > 2 && dx < SIZE - 2 && dy < SIZE - 2) {
                    Draw.diamond(g, x + dx, y + dy, 3, 0xFF101115);
                    Draw.diamond(g, x + dx, y + dy, 2, card.relation() == Faction.Relation.OWN ? Theme.GREEN : Theme.BLUE);
                }
            }
            float ax = x + (float) (px - wx) * step;
            float ay = y + (float) (pz - wz) * step;
            double a = Math.toRadians(player.getViewYRot(partial) + 90);
            for (int pass = 0; pass < 2; pass++) {
                float r = pass == 0 ? 6 : 4.4f;
                Draw.convex(g, pass == 0 ? 0xFF101115 : Theme.WHITE, ax + (float) Math.cos(a) * r, ay + (float) Math.sin(a) * r, ax + (float) Math.cos(a + 2.5) * r, ay + (float) Math.sin(a + 2.5) * r, ax - (float) Math.cos(a) * r * 0.35f, ay - (float) Math.sin(a) * r * 0.35f, ax + (float) Math.cos(a - 2.5) * r, ay + (float) Math.sin(a - 2.5) * r);
            }
        });
        Draw.unwindow(g);
        int clock = (int) ((mc.level.getDayTime() + 6000) % 24000);
        Draw.text(g, Face.PIXEL, "X " + player.getBlockX() + "  Z " + player.getBlockZ(), left + 6, y + SIZE + 5, 6, Theme.WHITE);
        Draw.right(g, Face.PIXEL, String.format("%02d:%02d", clock / 1000, clock % 1000 * 60 / 1000), left + wide - 6, y + SIZE + 5, 6, Theme.MUTED);
    }

    public static void machine(GuiGraphics g, float w) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.hitResult instanceof BlockHitResult hit) || mc.screen != null || !(mc.level.getBlockEntity(hit.getBlockPos()) instanceof MachineEntity m)) {
            return;
        }
        int rows = (m.spec.buffer > 0 ? 1 : 0) + m.tanks.size();
        String name = m.getBlockState().getBlock().getName().getString();
        String state = MachineScreen.state(m.status);
        float wide = Math.max(150, Draw.width(Face.TITLE, name, 9) + Draw.width(Face.PIXEL, state, 6.4f) + 34);
        float x = w - 8 - wide;
        float y = 69;
        Theme.plate(g, x, y, wide, 22 + rows * 13, Layout.glass());
        Theme.title(g, name, x + 8, y + 7, 9, Theme.WHITE);
        Theme.tag(g, state, x + wide - 15 - Draw.width(Face.PIXEL, state, 6.4f), y + 6, MachineScreen.colour(m.status), Theme.WHITE);
        float ry = y + 21;
        if (m.spec.buffer > 0) {
            row(g, "Energy", MachineScreen.count(m.energy) + " FE", m.energy / (float) m.spec.buffer, 0xFF4257E8, x, ry, wide);
            ry += 13;
        }
        for (FluidTank tank : m.tanks) {
            boolean empty = tank.isEmpty();
            row(g, empty ? "Empty" : tank.getFluid().getDisplayName().getString(), MachineScreen.count(tank.getFluidAmount()) + " mB", tank.getFluidAmount() / (float) tank.getCapacity(), empty ? Theme.DIM : Fluids.colour(tank.getFluid().getFluid()) | 0xFF000000, x, ry, wide);
            ry += 13;
        }
    }

    private static void row(GuiGraphics g, String name, String value, float share, int colour, float x, float y, float wide) {
        Draw.text(g, Face.PIXEL, name, x + 8, y, 6, 0xFFB9B8C4);
        Draw.right(g, Face.PIXEL, value, x + wide - 8, y, 6, Theme.WHITE);
        dev.timorousshadow.steelfront.client.ui.Parts.bar(g, x + 8, y + 7.4f, wide - 16, 2.4f, share, 0xFF2A2B33, colour);
    }
}
