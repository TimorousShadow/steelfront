package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.ballistics.Frame;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.industry.ConduitBlock;
import dev.timorousshadow.steelfront.industry.Links;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.item.GunItem;
import dev.timorousshadow.steelfront.net.DevPackets;
import dev.timorousshadow.steelfront.net.FactionPacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.panel.DevServer;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class DevPanel {
    public enum Layer {
        READOUT("Readout", "Server and client numbers on screen"),
        SHOTS("Shot paths", "Where every shot went and what it hit"),
        AIM("Aim path", "Where your gun would hit right now"),
        RADIATION("Radiation", "Dose rate on the ground, reactor leaks"),
        ARMOUR("Armour and modules", "Vehicle hit zones with their thickness"),
        BOXES("Hitboxes", "Every entity within 64 blocks"),
        NETWORKS("Networks", "Cables, pipes, tubes and machine states"),
        OIL("Oil fields", "How rich each chunk is"),
        LAND("Faction land", "Borders of claimed chunks");

        public final String title, info;

        Layer(String title, String info) {
            this.title = title;
            this.info = info;
        }
    }

    private record Segment(DevPackets.Trace trace, long at) {
    }

    private record Label(Vec3 at, String text, int colour) {
    }

    private record Pipe(BlockPos from, BlockPos to, Links.Type type) {
    }

    private static final class Lines extends RenderType {
        static final RenderType THROUGH = create("steelfront_lines", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 65536, false, false,
            CompositeState.builder().setShaderState(RENDERTYPE_LINES_SHADER).setLineState(new LineStateShard(java.util.OptionalDouble.of(2.5))).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setDepthTestState(NO_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).createCompositeState(false));
        static final RenderType FLOOR = create("steelfront_floor", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).createCompositeState(false));

        private Lines() {
            super("", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 0, false, false, () -> {
            }, () -> {
            });
        }
    }

    public static final Set<Layer> ON = EnumSet.noneOf(Layer.class);
    public static DevPackets.Data data;
    public static boolean refused;
    private static final ArrayDeque<Segment> TRACES = new ArrayDeque<>();
    private static final List<Label> LABELS = new ArrayList<>();
    private static List<Pipe> pipes = List.of();
    private static List<MachineEntity> machines = List.of();
    private static boolean watching;
    private static VertexConsumer lines, floor;
    private static Matrix4f pose;
    private static Matrix3f normal;

    private DevPanel() {
    }

    public static void receive(DevPackets.Data packet) {
        refused = !packet.allowed();
        data = refused ? null : packet;
        if (refused) {
            ON.clear();
            watching = false;
        }
    }

    public static void receive(DevPackets.Trace trace) {
        TRACES.add(new Segment(trace, Util.getMillis()));
        while (TRACES.size() > 3000) {
            TRACES.poll();
        }
    }

    public static void clear() {
        ON.clear();
        TRACES.clear();
        LABELS.clear();
        pipes = List.of();
        machines = List.of();
        data = null;
        refused = false;
        watching = false;
    }

    public static int shots() {
        return TRACES.size();
    }

    public static void forget() {
        TRACES.clear();
    }

    public static void tick(Minecraft mc, LocalPlayer player) {
        boolean want = !ON.isEmpty() || mc.screen instanceof DevScreen;
        if (want != watching && !(want && refused)) {
            watching = want;
            Net.toServer(new DevPackets.Ask(want ? DevPackets.Order.WATCH : DevPackets.Order.STOP));
        }
        while (!TRACES.isEmpty() && Util.getMillis() - TRACES.peek().at > 20000) {
            TRACES.poll();
        }
        if (ON.contains(Layer.NETWORKS) && player.tickCount % 20 == 0) {
            scan(mc, player.blockPosition());
        }
    }

    private static void scan(Minecraft mc, BlockPos centre) {
        List<Pipe> found = new ArrayList<>();
        List<MachineEntity> near = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-20, -8, -20), centre.offset(20, 8, 20))) {
            net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(p);
            if (state.getBlock() instanceof ConduitBlock conduit) {
                BlockPos at = p.immutable();
                for (Direction side : Direction.values()) {
                    if (Links.joins(mc.level, at.relative(side), side.getOpposite(), conduit.type)) {
                        found.add(new Pipe(at, at.relative(side), conduit.type));
                    }
                }
            } else if (state.hasBlockEntity() && mc.level.getBlockEntity(p) instanceof MachineEntity machine) {
                near.add(machine);
            }
        }
        pipes = found;
        machines = near;
    }

    private static void line(Vec3 a, Vec3 b, int c) {
        Vec3 n = b.subtract(a).normalize();
        lines.vertex(pose, (float) a.x, (float) a.y, (float) a.z).color(c).normal(normal, (float) n.x, (float) n.y, (float) n.z).endVertex();
        lines.vertex(pose, (float) b.x, (float) b.y, (float) b.z).color(c).normal(normal, (float) n.x, (float) n.y, (float) n.z).endVertex();
    }

    private static void box(Vec3[] v, int c) {
        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit < 8; bit <<= 1) {
                if ((i & bit) == 0) {
                    line(v[i], v[i | bit], c);
                }
            }
        }
    }

    private static void box(AABB b, int c) {
        Vec3[] v = new Vec3[8];
        for (int i = 0; i < 8; i++) {
            v[i] = new Vec3((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ);
        }
        box(v, c);
    }

    private static double ground(Minecraft mc, double x, double z) {
        return mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) + 0.06;
    }

    private static void patch(double x, double y, double z, double size, int c) {
        for (double[] p : new double[][]{{0, 0}, {0, size}, {size, size}, {size, 0}}) {
            floor.vertex(pose, (float) (x + p[0]), (float) y, (float) (z + p[1])).color(c).endVertex();
        }
    }

    public static int dose(double rate) {
        float t = Mth.clamp((float) (Math.log10(Math.max(rate, 0.001)) + 1.5f) / 3.5f, 0, 1);
        return t < 0.5f ? Draw.mix(0xFF25E874, 0xFFFFC43D, t * 2) : Draw.mix(0xFFFFC43D, 0xFFF03A28, t * 2 - 1);
    }

    public static void world(PoseStack stack, Vec3 camera, float partial) {
        LABELS.clear();
        Minecraft mc = Minecraft.getInstance();
        if (ON.isEmpty() || mc.player == null || data == null) {
            return;
        }
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        stack.pushPose();
        stack.translate(-camera.x, -camera.y, -camera.z);
        pose = stack.last().pose();
        normal = stack.last().normal();
        floor = buffers.getBuffer(Lines.FLOOR);
        floors(mc);
        buffers.endBatch(Lines.FLOOR);
        lines = buffers.getBuffer(Lines.THROUGH);
        if (ON.contains(Layer.SHOTS)) {
            traces();
        }
        if (ON.contains(Layer.AIM)) {
            aim(mc, partial);
        }
        if (ON.contains(Layer.RADIATION)) {
            for (DevPackets.Leak leak : data.leaks()) {
                Vec3 at = leak.pos().getCenter();
                double reach = Math.min(32, Math.sqrt(leak.leak() / 0.1));
                ring(at, reach, 0xFFFFC43D);
                ring(at, Math.sqrt(leak.leak()), 0xFFF03A28);
                LABELS.add(new Label(at.add(0, 1.2, 0), String.format("Leak %.1f Sv/h, %.0f C", leak.leak(), leak.heat()), Theme.YELLOW));
            }
            for (DevPackets.Zone zone : data.zones()) {
                LABELS.add(new Label(new Vec3(zone.x(), ground(mc, zone.x(), zone.z()) + 3, zone.z()), String.format("Fallout %.1f Sv/h", zone.strength()), Theme.RED));
            }
        }
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e.distanceToSqr(mc.player) > 64 * 64) {
                continue;
            }
            if (ON.contains(Layer.BOXES) && e != mc.player) {
                Vec3 shift = e.getPosition(partial).subtract(e.position());
                box(e.getBoundingBox().move(shift), 0xFFFFFFFF);
                line(e.getEyePosition(partial), e.getEyePosition(partial).add(e.getViewVector(partial).scale(2)), 0xFF6FA8DC);
            }
            if (ON.contains(Layer.ARMOUR) && e instanceof VehicleEntity vehicle) {
                armour(vehicle, partial);
            }
        }
        if (ON.contains(Layer.NETWORKS)) {
            for (Pipe pipe : pipes) {
                line(pipe.from.getCenter(), pipe.to.getCenter(), pipe.type == Links.Type.POWER ? 0xFFFFC43D : pipe.type == Links.Type.FLUID ? 0xFF4F9FF0 : 0xFFE070A8);
            }
            for (MachineEntity m : machines) {
                boolean good = m.status == MachineEntity.Status.RUNNING;
                boolean calm = m.status == MachineEntity.Status.IDLE || m.status == MachineEntity.Status.NO_INPUT || m.status == MachineEntity.Status.FULL;
                int c = good ? Theme.GREEN : calm ? Theme.BLUE : Theme.RED;
                box(new AABB(m.getBlockPos()).inflate(0.03), c);
                if (m.getBlockPos().distSqr(mc.player.blockPosition()) < 144) {
                    LABELS.add(new Label(m.getBlockPos().getCenter().add(0, 0.9, 0), MachineScreen.state(m.status), c));
                }
            }
        }
        if (ON.contains(Layer.LAND)) {
            land(mc);
        }
        buffers.endBatch(Lines.THROUGH);
        stack.popPose();
    }

    private static void floors(Minecraft mc) {
        Vec3 me = mc.player.position();
        if (ON.contains(Layer.RADIATION) && !data.zones().isEmpty()) {
            int bx = Mth.floor(me.x / 3) * 3;
            int bz = Mth.floor(me.z / 3) * 3;
            for (int x = bx - 72; x <= bx + 72; x += 3) {
                for (int z = bz - 72; z <= bz + 72; z += 3) {
                    double rate = 0;
                    for (DevPackets.Zone zone : data.zones()) {
                        double far = (Mth.square(x + 1.5 - zone.x()) + Mth.square(z + 1.5 - zone.z())) / (zone.radius() * zone.radius());
                        rate += zone.strength() * Math.exp(-far * 1.8);
                    }
                    if (rate > 0.03) {
                        patch(x + 0.1, ground(mc, x + 1.5, z + 1.5), z + 0.1, 2.8, Draw.fade(dose(rate), 0.42f));
                    }
                }
            }
        }
        if (ON.contains(Layer.OIL)) {
            int side = DevServer.REACH * 2 + 1;
            for (int i = 0; i < data.oil().length; i++) {
                if (data.oil()[i] > 0) {
                    int cx = (data.cx() - DevServer.REACH + i % side) * 16;
                    int cz = (data.cz() - DevServer.REACH + i / side) * 16;
                    float rich = data.oil()[i] / 100f;
                    for (int k = 0; k < 16; k++) {
                        double x = cx + k % 4 * 4;
                        double z = cz + k / 4 * 4;
                        patch(x + 0.2, ground(mc, x + 2, z + 2) + 0.03, z + 0.2, 3.6, Draw.fade(Draw.mix(0xFF6B4A2C, 0xFFFF9A1E, rich), 0.25f + rich * 0.45f));
                    }
                    LABELS.add(new Label(new Vec3(cx + 8, ground(mc, cx + 8, cz + 8) + 2, cz + 8), "Oil " + data.oil()[i] + "%", 0xFFFF9A1E));
                }
            }
        }
    }

    private static void ring(Vec3 at, double r, int c) {
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            double b = Math.PI * 2 * (i + 1) / 48;
            line(at.add(Math.cos(a) * r, 0, Math.sin(a) * r), at.add(Math.cos(b) * r, 0, Math.sin(b) * r), c);
        }
    }

    private static void traces() {
        long now = Util.getMillis();
        for (Segment s : TRACES) {
            float life = 1 - (now - s.at) / 20000f;
            DevPackets.Trace t = s.trace;
            if (life <= 0) {
                continue;
            }
            if (t.shot() < 0) {
                ring(t.from(), t.blast(), Draw.fade(0xFFFF8A3C, life));
                LABELS.add(new Label(t.from().add(0, 1, 0), t.label(), Draw.fade(0xFFFF8A3C, life)));
                continue;
            }
            int hue = Mth.hsvToRgb((t.shot() * 0.381966f) % 1, 0.75f, 1) | 0xFF000000;
            line(t.from(), t.to(), Draw.fade(hue, 0.25f + life * 0.75f));
            if (!t.label().isEmpty()) {
                box(new AABB(t.to(), t.to()).inflate(0.12), Draw.fade(0xFFFFFFFF, life));
                LABELS.add(new Label(t.to().add(0, 0.4, 0), t.label(), Draw.fade(hue, life)));
            }
        }
    }

    private static void aim(Minecraft mc, float partial) {
        VehicleEntity vehicle = VehicleControl.riding() != null ? VehicleControl.riding() : VehicleControl.looking;
        Vec3 at;
        Vec3 dir;
        Specs.Round round;
        if (vehicle != null && vehicle.spec.turret != null && vehicle.spec.gun != null) {
            Frame frame = vehicle.frame(partial);
            at = frame.gunToWorld(vehicle.spec.turret.muzzle);
            dir = frame.gunDirection();
            round = Specs.ROUNDS.get(vehicle.shell());
        } else if (mc.player.getMainHandItem().getItem() instanceof GunItem gun) {
            dir = mc.player.getViewVector(partial);
            at = mc.player.getEyePosition(partial).add(dir).add(0, -0.12, 0);
            round = Specs.ROUNDS.get(gun.spec.round);
        } else {
            return;
        }
        if (round == null || round.velocity <= 0) {
            return;
        }
        Vec3 motion = dir.scale(round.velocity);
        double run = 0;
        for (int i = 0; i < 80; i++) {
            Vec3 to = at.add(motion);
            net.minecraft.world.phys.BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(at, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
            boolean stop = hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS;
            to = stop ? hit.getLocation() : to;
            run += at.distanceTo(to);
            line(at, to, i % 2 == 0 ? 0xFFFFFFFF : 0xFFF03A28);
            if (stop) {
                ring(to, 0.6, 0xFFF03A28);
                LABELS.add(new Label(to.add(0, 0.8, 0), String.format("%.0f m, %.2f s, %.0f mm", run, i / 20f, round.penetrationAt(run)), Theme.WHITE));
                return;
            }
            at = to;
            motion = motion.add(0, -round.gravity, 0);
        }
    }

    private static void armour(VehicleEntity vehicle, float partial) {
        Frame frame = vehicle.frame(partial);
        for (int pass = 0; pass < 2; pass++) {
            for (Specs.Zone zone : pass == 0 ? vehicle.spec.armor : vehicle.spec.modules) {
                Specs.Zone shape = zone.from == null ? null : zone;
                if (shape == null) {
                    continue;
                }
                Vec3[] v = new Vec3[8];
                Vec3 centre = Vec3.ZERO;
                for (int i = 0; i < 8; i++) {
                    float[] p = {(i & 1) == 0 ? zone.from[0] : zone.to[0], (i & 2) == 0 ? zone.from[1] : zone.to[1], (i & 4) == 0 ? zone.from[2] : zone.to[2]};
                    v[i] = zone.turret ? frame.turretToWorld(p) : frame.hullToWorld(p);
                    centre = centre.add(v[i].scale(0.125));
                }
                float strong = Mth.clamp(zone.front / 400, 0, 1);
                int c = pass == 0 ? Draw.fade(Draw.mix(0xFF6FA8DC, 0xFF8B6CF0, strong), 0.8f) : Theme.lamp(vehicle.condition(zone.name));
                box(v, c);
                if (pass == 1) {
                    LABELS.add(new Label(centre, Theme.label(zone.name) + " " + Math.round(vehicle.condition(zone.name) * 100) + "%", c));
                } else {
                    LABELS.add(new Label(v[2].add(v[3]).scale(0.5), String.format("%s %.0f/%.0f/%.0f", Theme.label(zone.name), zone.front, zone.side, zone.rear), 0xFFB9D4F0));
                }
            }
        }
    }

    private static void land(Minecraft mc) {
        FactionPacket f = FactionPacket.last;
        double y = mc.player.getY();
        for (int x = f.cx() - 8; x <= f.cx() + 8; x++) {
            for (int z = f.cz() - 8; z <= f.cz() + 8; z++) {
                int own = f.claim(x, z);
                if (own == 0) {
                    continue;
                }
                int c = own | 0xFF000000;
                int[][] sides = {{0, -1, 0, 0, 16, 0}, {0, 1, 0, 16, 16, 16}, {-1, 0, 0, 0, 0, 16}, {1, 0, 16, 0, 16, 16}};
                for (int[] s : sides) {
                    if (f.claim(x + s[0], z + s[1]) != own) {
                        for (int up = -2; up <= 6; up += 2) {
                            line(new Vec3(x * 16 + s[2], y + up, z * 16 + s[3]), new Vec3(x * 16 + s[4], y + up, z * 16 + s[5]), c);
                        }
                    }
                }
            }
        }
    }

    public static void overlay(GuiGraphics g, float w, float h) {
        if (ON.isEmpty() || data == null) {
            return;
        }
        List<float[]> used = new ArrayList<>();
        LABELS.sort(java.util.Comparator.comparingDouble(l -> l.at.distanceToSqr(Hud.eye())));
        for (Label label : LABELS) {
            float[] at = Hud.project(label.at, w, h);
            if (at == null || used.size() > 90) {
                continue;
            }
            float tw = Draw.width(Face.PIXEL, label.text, 5.6f) + 6;
            float[] spot = {at[0] - tw / 2, at[1] - 4.5f, tw};
            if (used.stream().anyMatch(o -> spot[0] < o[0] + o[2] && o[0] < spot[0] + spot[2] && Math.abs(o[1] - spot[1]) < 10)) {
                continue;
            }
            used.add(spot);
            float alpha = (label.colour >>> 24) / 255f;
            Draw.rect(g, spot[0], spot[1], tw, 9, Draw.fade(0xD0101115, alpha));
            Draw.text(g, Face.PIXEL, label.text, spot[0] + 3, spot[1] + 2.6f, 5.6f, label.colour);
        }
        if (ON.contains(Layer.READOUT)) {
            List<String[]> rows = rows();
            float x = 8;
            float y = 104;
            float high = 21 + rows.size() * 9.4f + data.look().size() * 9.4f;
            float wide = 150;
            for (String line : data.look()) {
                wide = Math.max(wide, Draw.width(Face.TEXT, line, 6.2f) + 18);
            }
            Theme.plate(g, x, y, wide, high, 0.92f);
            Theme.tag(g, "Dev", x + 7, y + 5, Theme.RED, Theme.WHITE);
            y += 18;
            for (String[] row : rows) {
                Draw.text(g, Face.PIXEL, row[0], x + 8, y, 6.2f, 0xFFB9B8C4);
                Draw.right(g, Face.PIXEL, row[1], x + 142, y, 6.2f, Theme.WHITE);
                y += 9.4f;
            }
            for (String line : data.look()) {
                Draw.text(g, Face.TEXT, line, x + 8, y, 6.2f, Theme.YELLOW);
                y += 9.4f;
            }
        }
    }

    public static List<String[]> rows() {
        Minecraft mc = Minecraft.getInstance();
        Runtime run = Runtime.getRuntime();
        BlockPos p = mc.player.blockPosition();
        DevPackets.Data d = data;
        return List.of(
            new String[]{"Server tick", String.format("%.1f ms, %.0f tps", d.tick(), Math.min(20, 1000 / Math.max(50, d.tick())))},
            new String[]{"Frames", mc.getFps() + " fps"},
            new String[]{"Memory", (run.totalMemory() - run.freeMemory() >> 20) + " of " + (run.maxMemory() >> 20) + " MB"},
            new String[]{"Entities", String.valueOf(d.entities())},
            new String[]{"Vehicles, shots", d.vehicles() + ", " + d.shots()},
            new String[]{"Chunks loaded", String.valueOf(d.chunks())},
            new String[]{"Position", p.getX() + " " + p.getY() + " " + p.getZ()},
            new String[]{"Fallout zones", String.valueOf(d.zones().size())},
            new String[]{"Reactors", String.valueOf(d.leaks().size())});
    }
}
