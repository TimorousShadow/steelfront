package dev.timorousshadow.steelfront.client;

import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.industry.ConduitBlock;
import dev.timorousshadow.steelfront.industry.Links;
import dev.timorousshadow.steelfront.industry.MachineBlock;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public final class Holo {
    public static final class Cell {
        public int x, y, z;
        public String id, face, note;

        Block block() {
            return ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id.contains(":") ? id : "steelfront:" + id));
        }

        public ItemStack item() {
            return id.equals("minecraft:water") ? new ItemStack(Items.WATER_BUCKET) : new ItemStack(block());
        }
    }

    public static final class Setup {
        public String id, name, info, page;
        public int w, d;
        public List<Cell> cells;

        public Map<String, Integer> parts() {
            Map<String, Integer> out = new LinkedHashMap<>();
            cells.forEach(c -> out.merge(c.id, 1, Integer::sum));
            return out;
        }
    }

    public enum State { DONE, MISSING, WRONG, TURN }

    public static final List<Setup> ALL = Specs.read("setups.json", new TypeToken<List<Setup>>() {}.getType());
    private static Setup setup;
    private static BlockPos origin = BlockPos.ZERO;
    private static ResourceLocation world;
    private static int turn, built = -1;
    private static boolean aiming;
    private static Map<BlockPos, BlockState> ghosts = Map.of();
    private static Map<Cell, State> states = Map.of();

    private Holo() {
    }

    public static Setup current() {
        return setup;
    }

    public static boolean aiming() {
        return setup != null && aiming;
    }

    public static void pick(Setup next) {
        LocalPlayer player = Minecraft.getInstance().player;
        setup = next;
        aiming = next != null;
        ghosts = Map.of();
        world = player.level().dimension().location();
        turn = Math.floorMod(player.getDirection().get2DDataValue() - Direction.NORTH.get2DDataValue(), 4);
        follow(player);
    }

    public static void move() {
        aiming = setup != null;
    }

    public static void clear() {
        setup = null;
        aiming = false;
        ghosts = Map.of();
        states = Map.of();
    }

    public static void stand(Setup which, BlockPos at, int turns) {
        pick(which);
        aiming = false;
        turn = turns;
        origin = at;
        build();
    }

    public static BlockPos spot(Cell c) {
        int x = c.x - setup.w / 2;
        int z = c.z - setup.d + 1;
        return switch (turn) {
            case 1 -> origin.offset(-z, c.y, x);
            case 2 -> origin.offset(-x, c.y, -z);
            case 3 -> origin.offset(z, c.y, -x);
            default -> origin.offset(x, c.y, z);
        };
    }

    private static Direction face(Cell c) {
        Direction d = c.face.isEmpty() ? Direction.SOUTH : Direction.byName(c.face);
        for (int i = 0; i < turn; i++) {
            d = d.getClockWise();
        }
        return d;
    }

    private static final class Plan implements BlockGetter {
        final Map<BlockPos, BlockState> blocks = new HashMap<>();
        final Map<BlockPos, net.minecraft.world.level.block.entity.BlockEntity> made = new HashMap<>();

        @Override
        public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(BlockPos pos) {
            BlockState state = getBlockState(pos);
            if (!(state.getBlock() instanceof net.minecraft.world.level.block.EntityBlock maker)) {
                return null;
            }
            return made.computeIfAbsent(pos.immutable(), p -> {
                var be = maker.newBlockEntity(p, state);
                if (be != null) {
                    be.setLevel(Minecraft.getInstance().level);
                }
                return be;
            });
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public net.minecraft.world.level.material.FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public int getHeight() {
            return 384;
        }

        @Override
        public int getMinBuildHeight() {
            return -64;
        }
    }

    private static void build() {
        Plan plan = new Plan();
        for (Cell c : setup.cells) {
            BlockState state = c.block().defaultBlockState();
            if (state.hasProperty(MachineBlock.FACING)) {
                state = state.setValue(MachineBlock.FACING, face(c));
            } else if (state.hasProperty(ChestBlock.FACING)) {
                state = state.setValue(ChestBlock.FACING, face(c));
            }
            plan.blocks.put(spot(c), state);
        }
        Map<BlockPos, BlockState> out = new HashMap<>();
        plan.blocks.forEach((pos, state) -> {
            if (state.getBlock() instanceof ConduitBlock conduit) {
                for (Direction d : Direction.values()) {
                    boolean joins = Links.joins(plan, pos.relative(d), d.getOpposite(), conduit.type);
                    boolean line = plan.getBlockState(pos.relative(d)).getBlock() instanceof ConduitBlock;
                    state = state.setValue(ConduitBlock.SIDES.get(d), !joins ? ConduitBlock.Join.NONE : line ? ConduitBlock.Join.LINE : ConduitBlock.Join.PLUG);
                }
            }
            out.put(pos, state);
        });
        ghosts = out;
        built = turn;
        check();
    }

    private static void check() {
        Minecraft mc = Minecraft.getInstance();
        Map<Cell, State> out = new LinkedHashMap<>();
        for (Cell c : setup.cells) {
            BlockPos pos = spot(c);
            BlockState is = mc.level.getBlockState(pos);
            boolean water = c.id.equals("minecraft:water");
            State s;
            if (water ? is.getFluidState().isSource() && is.is(Blocks.WATER) : is.is(c.block())) {
                boolean off = !c.face.isEmpty() && is.hasProperty(MachineBlock.FACING) && is.getValue(MachineBlock.FACING) != face(c);
                s = off ? State.TURN : State.DONE;
            } else {
                s = is.canBeReplaced() || water ? State.MISSING : State.WRONG;
            }
            out.put(c, s);
        }
        states = out;
    }

    private static void follow(LocalPlayer player) {
        HitResult hit = player.pick(24, 1, false);
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos at = block.getBlockPos();
            at = player.level().getBlockState(at).canBeReplaced() ? at : at.relative(block.getDirection());
            aim(at);
        } else {
            aim(BlockPos.containing(player.position().add(player.getLookAngle().multiply(1, 0, 1).normalize().scale(4))));
        }
    }

    private static void aim(BlockPos at) {
        if (at.equals(origin) && built == turn && !ghosts.isEmpty()) {
            check();
            return;
        }
        origin = at;
        build();
    }

    public static void tick(LocalPlayer player) {
        if (setup == null) {
            return;
        }
        if (!player.level().dimension().location().equals(world)) {
            clear();
        } else if (aiming) {
            follow(player);
        } else if (player.tickCount % 5 == 0) {
            check();
            if (states.values().stream().allMatch(s -> s == State.DONE)) {
                sound(SoundEvents.PLAYER_LEVELUP, 1.2f);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(setup.name + " complete").withStyle(s -> s.withColor(0x25E874).withBold(true)), true);
                clear();
            }
        }
    }

    private static void sound(SoundEvent sound, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch));
    }

    public static boolean use(boolean attack) {
        if (!aiming()) {
            return false;
        }
        if (attack) {
            clear();
        } else {
            aiming = false;
        }
        sound(SoundEvents.UI_BUTTON_CLICK.value(), attack ? 0.7f : 1.3f);
        return true;
    }

    public static boolean scroll(double by) {
        if (!aiming()) {
            return false;
        }
        turn = Math.floorMod(turn + (by > 0 ? 1 : -1), 4);
        sound(SoundEvents.UI_BUTTON_CLICK.value(), 1.6f);
        return true;
    }

    private record Faint(VertexConsumer to, float r, float g, float b, float a) implements VertexConsumer {
        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            to.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            to.color((int) (red * r), (int) (green * g), (int) (blue * b), (int) (alpha * a));
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            to.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            to.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            to.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            to.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            to.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            to.defaultColor(red, green, blue, alpha);
        }

        @Override
        public void unsetDefaultColor() {
            to.unsetDefaultColor();
        }
    }

    public static void world(PoseStack stack, Vec3 camera) {
        Minecraft mc = Minecraft.getInstance();
        if (setup == null || mc.level == null) {
            return;
        }
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        RenderType type = RenderType.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);
        float pulse = 0.5f + 0.12f * (float) Math.sin(net.minecraft.Util.getMillis() / 350.0);
        states.forEach((c, s) -> {
            BlockPos pos = spot(c);
            BlockState state = ghosts.get(pos);
            if (s != State.MISSING || state == null || pos.distToCenterSqr(camera) > 64 * 64 || c.id.equals("minecraft:water")) {
                return;
            }
            stack.pushPose();
            stack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
            VertexConsumer to = new Faint(buffers.getBuffer(type), 0.62f, 0.85f, 1, pulse);
            mc.getBlockRenderer().getModelRenderer().renderModel(stack.last(), to, state, mc.getBlockRenderer().getBlockModel(state), 1, 1, 1, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            stack.popPose();
        });
        buffers.endBatch(type);
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        states.forEach((c, s) -> {
            BlockPos pos = spot(c);
            if (s == State.DONE && !aiming || pos.distToCenterSqr(camera) > 64 * 64) {
                return;
            }
            float[] ink = s == State.DONE ? new float[]{0.15f, 0.91f, 0.45f} : s == State.MISSING ? c.id.equals("minecraft:water") ? new float[]{0.2f, 0.45f, 1} : new float[]{0.55f, 0.8f, 1} : s == State.TURN ? new float[]{1, 0.77f, 0.24f} : new float[]{0.94f, 0.23f, 0.16f};
            double x = pos.getX() - camera.x;
            double y = pos.getY() - camera.y;
            double z = pos.getZ() - camera.z;
            double e = s == State.MISSING ? -0.01 : 0.01;
            LevelRenderer.renderLineBox(stack, lines, x - e, y - e, z - e, x + 1 + e, y + 1 + e, z + 1 + e, ink[0], ink[1], ink[2], s == State.MISSING ? 0.55f : 1);
        });
        buffers.endBatch(RenderType.lines());
    }

    public static void hud(GuiGraphics g, LocalPlayer player, float w, float h) {
        if (setup == null) {
            return;
        }
        if (aiming) {
            boolean clear = states.values().stream().noneMatch(s -> s == State.WRONG);
            String text = "Right click to place   Scroll to turn   Left click to cancel";
            float tw = Draw.width(Face.PIXEL, text, 6.6f) + 18;
            Theme.plate(g, w / 2 - tw / 2, h / 2 + 34, tw, 27, 0.92f);
            Draw.centre(g, Face.PIXEL, text, w / 2, h / 2 + 39.5f, 6.6f, Theme.WHITE);
            Draw.centre(g, Face.TEXT, clear ? "The space is free" : "Red blocks are in the way", w / 2, h / 2 + 50, 6.2f, clear ? Theme.GREEN : 0xFFFF7A6C);
            return;
        }
        Map<String, int[]> parts = new LinkedHashMap<>();
        int done = 0;
        int wrong = 0;
        int turned = 0;
        Map<String, ItemStack> icons = new HashMap<>();
        for (Map.Entry<Cell, State> e : states.entrySet()) {
            int[] n = parts.computeIfAbsent(e.getKey().id, k -> new int[2]);
            icons.putIfAbsent(e.getKey().id, e.getKey().item());
            n[1]++;
            if (e.getValue() == State.DONE) {
                n[0]++;
                done++;
            }
            wrong += e.getValue() == State.WRONG ? 1 : 0;
            turned += e.getValue() == State.TURN ? 1 : 0;
        }
        parts.values().removeIf(n -> n[0] == n[1]);
        int extra = (wrong > 0 ? 1 : 0) + (turned > 0 ? 1 : 0);
        float wide = 152;
        float high = 36 + parts.size() * 15 + extra * 10;
        float x = w - wide - 8;
        float y = Math.max(8, h / 2 - high / 2);
        Theme.plate(g, x, y, wide, high, 0.92f);
        Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, setup.name, 7.6f, 100), x + 9, y + 8, 7.6f, Theme.WHITE);
        Draw.right(g, Face.PIXEL, done + " of " + states.size(), x + wide - 9, y + 8.6f, 6.4f, Theme.YELLOW);
        Draw.rect(g, x + 9, y + 20, wide - 18, 3, 0xFF16171B);
        Draw.rect(g, x + 9, y + 20, (wide - 18) * done / states.size(), 3, Theme.GREEN);
        float ry = y + 28;
        for (Map.Entry<String, int[]> e : parts.entrySet()) {
            ItemStack icon = icons.get(e.getKey());
            int left = e.getValue()[1] - e.getValue()[0];
            int have = player.getInventory().countItem(icon.getItem());
            Draw.item(g, icon, x + 9, ry + 0.5f, 12);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, icon.getHoverName().getString(), 6.6f, 82), x + 25, ry + 6.5f - Draw.half(Face.TEXT, 6.6f), 6.6f, Theme.WHITE);
            boolean enough = have >= left || player.isCreative() || icon.is(Items.WATER_BUCKET) && have > 0;
            Draw.right(g, Face.BOLD, left + " left", x + wide - 9, ry + 6.5f - Draw.half(Face.BOLD, 6.6f), 6.6f, enough ? Theme.GREEN : 0xFFFF7A6C);
            ry += 15;
        }
        if (wrong > 0) {
            Draw.text(g, Face.TEXT, wrong + (wrong == 1 ? " wrong block, shown in red" : " wrong blocks, shown in red"), x + 9, ry + 1, 6.2f, 0xFFFF7A6C);
            ry += 10;
        }
        if (turned > 0) {
            Draw.text(g, Face.TEXT, "Turn the block shown in yellow", x + 9, ry + 1, 6.2f, Theme.YELLOW);
        }
    }
}
