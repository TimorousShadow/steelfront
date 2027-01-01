package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Parts;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.industry.Fluids;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.launch.LaunchEntity;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import dev.timorousshadow.steelfront.tech.ComputerEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.fml.ModList;

public final class LookAt {
    private record Row(String name, String value, float share, int colour) {
    }

    private LookAt() {
    }

    private static String source(ResourceLocation id) {
        return id.getNamespace().equals("minecraft") ? "Minecraft" : ModList.get().getModContainerById(id.getNamespace()).map(m -> m.getModInfo().getDisplayName()).orElse(id.getNamespace());
    }

    private static String tool(BlockState state) {
        String tool = state.is(BlockTags.MINEABLE_WITH_PICKAXE) ? "pickaxe" : state.is(BlockTags.MINEABLE_WITH_AXE) ? "axe" : state.is(BlockTags.MINEABLE_WITH_SHOVEL) ? "shovel" : state.is(BlockTags.MINEABLE_WITH_HOE) ? "hoe" : "";
        String grade = state.is(BlockTags.NEEDS_DIAMOND_TOOL) ? "diamond " : state.is(BlockTags.NEEDS_IRON_TOOL) ? "iron " : state.is(BlockTags.NEEDS_STONE_TOOL) ? "stone " : "";
        return tool.isEmpty() ? "" : grade + tool;
    }

    private static void rows(BlockEntity be, List<Row> rows) {
        if (be instanceof MachineEntity m) {
            if (m.spec.buffer > 0) {
                rows.add(new Row("Energy", MachineScreen.count(m.energy) + " / " + MachineScreen.count(m.spec.buffer) + " FE", m.energy / (float) m.spec.buffer, 0xFF4257E8));
            }
            for (FluidTank tank : m.tanks) {
                boolean empty = tank.isEmpty();
                rows.add(new Row(empty ? "Empty tank" : tank.getFluid().getDisplayName().getString(), MachineScreen.count(tank.getFluidAmount()) + " / " + MachineScreen.count(tank.getCapacity()) + " mB",
                    tank.getFluidAmount() / (float) tank.getCapacity(), empty ? Theme.DIM : Fluids.colour(tank.getFluid().getFluid()) | 0xFF000000));
            }
            if (m.progress > 0) {
                rows.add(new Row("Progress", Math.round(Math.min(1, m.progress) * 100) + "%", Math.min(1, m.progress), 0xFF1E8A4C));
            }
        } else if (be instanceof ReactorEntity r) {
            rows.add(new Row("Power", Math.round(r.core.power * 100) + " MW", (float) Math.min(1, r.core.power / 2.5), 0xFF4257E8));
            rows.add(new Row("Core heat", Math.round(r.core.heat) + " \u00B0C", (float) Math.min(1, r.core.heat / 1200), r.core.heat > 800 ? Theme.RED : 0xFFE0A21E));
        } else if (be instanceof ComputerEntity c && c.room > 0) {
            rows.add(new Row("Batteries", Math.round(c.charge() * 100) + "%", c.charge(), 0xFF1E8A4C));
        }
    }

    public static void render(GuiGraphics g, LocalPlayer player, float w, float h) {
        Minecraft mc = Minecraft.getInstance();
        boolean sample = mc.screen instanceof LayoutScreen;
        if (mc.screen != null && !sample || !sample && dev.timorousshadow.steelfront.client.god.GodHud.loud()) {
            return;
        }
        HitResult hit = mc.hitResult;
        ItemStack icon = ItemStack.EMPTY;
        String name;
        String below;
        String tag = "";
        int tagged = Theme.FRAME;
        int ink = 0xFFB9B8C4;
        List<Row> rows = new ArrayList<>();
        if (hit instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity alive && !(alive instanceof Player) && !alive.isInvisible()) {
            name = alive.getDisplayName().getString();
            below = source(BuiltInRegistries.ENTITY_TYPE.getKey(alive.getType()));
            if (alive.getPickResult() != null) {
                icon = alive.getPickResult();
            }
            rows.add(new Row("Health", Math.round(alive.getHealth()) + " / " + Math.round(alive.getMaxHealth()), alive.getHealth() / alive.getMaxHealth(), Theme.RED));
        } else if (hit instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK && !mc.level.getBlockState(b.getBlockPos()).isAir()) {
            BlockPos pos = b.getBlockPos();
            BlockState state = mc.level.getBlockState(pos);
            icon = state.getCloneItemStack(b, mc.level, pos, player);
            name = icon.isEmpty() ? state.getBlock().getName().getString() : icon.getHoverName().getString();
            below = source(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
            String tool = tool(state);
            if (state.getDestroySpeed(mc.level, pos) < 0) {
                below += "  Unbreakable";
            } else if (!tool.isEmpty()) {
                boolean fine = player.hasCorrectToolForDrops(state);
                below += (fine ? "  Best with " : "  Needs ") + (tool.matches("[aeiou].*") ? "an " : "a ") + tool;
                ink = fine ? ink : 0xFFFF9A8C;
            }
            BlockEntity be = mc.level.getBlockEntity(pos);
            rows(be, rows);
            if (be instanceof MachineEntity m) {
                tag = MachineScreen.state(m.status);
                tagged = MachineScreen.colour(m.status);
            } else if (be instanceof LaunchEntity l) {
                tag = !l.body ? "No rocket" : l.bomb.isEmpty() ? "No warhead" : l.step == LaunchEntity.Step.READY ? "Ready" : "Loaded";
            } else if (be instanceof ComputerEntity c) {
                tag = c.alert ? "Alarm" : c.running + " of " + c.machines + " running";
                tagged = c.alert ? Theme.RED : Theme.FRAME;
            }
            for (Property<?> p : state.getProperties()) {
                if (p.getName().equals("age") && p instanceof IntegerProperty age && state.is(BlockTags.CROPS)) {
                    int most = age.getPossibleValues().stream().mapToInt(i -> i).max().orElse(1);
                    float grown = state.getValue(age) / (float) most;
                    rows.add(new Row("Growth", grown >= 1 ? "Ready" : Math.round(grown * 100) + "%", grown, 0xFF1E8A4C));
                }
            }
        } else if (sample) {
            icon = new ItemStack(net.minecraft.world.item.Items.GRASS_BLOCK);
            name = "Grass block";
            below = "Minecraft  Best with a shovel";
        } else {
            return;
        }
        final ItemStack shown = icon;
        final String title = Draw.clip(Face.TITLE, name, 9, 190);
        final String detail = below;
        final String label = tag;
        final int fill = tagged;
        final int tint = ink;
        Layout.draw(g, "look", w, h, () -> panel(g, shown, title, detail, label, fill, tint, rows, w, h));
    }

    private static void panel(GuiGraphics g, ItemStack icon, String name, String below, String tag, int fill, int ink, List<Row> rows, float w, float h) {
        float text = icon.isEmpty() ? 9 : 31;
        float side = tag.isEmpty() ? 0 : Draw.width(Face.PIXEL, tag, 6.4f) + 7 + 10;
        float wide = Math.max(rows.isEmpty() ? 96 : 150, Math.max(text + Draw.width(Face.TITLE, name, 9) + side, text + Draw.width(Face.TEXT, below, 6.4f)) + 9);
        float high = 31 + rows.size() * 13 + (rows.isEmpty() ? 0 : 1);
        float x = w / 2 - wide / 2;
        float y = Layout.ALL.get("look").spot().at(w, h)[1];
        Theme.plate(g, x, y, wide, high, Layout.glass());
        if (!icon.isEmpty()) {
            Draw.item(g, icon, x + 8, y + 7.5f, 16);
        }
        Theme.title(g, name, x + text, y + 7, 9, Layout.colour());
        Draw.text(g, Face.TEXT, below, x + text, y + 20.5f, 6.4f, ink);
        if (!tag.isEmpty()) {
            Theme.tag(g, tag, x + wide - side + 1, y + 6, fill, Theme.WHITE);
        }
        float at = y + 32;
        for (Row row : rows) {
            Draw.text(g, Face.PIXEL, row.name, x + 9, at, 6, 0xFFB9B8C4);
            Draw.right(g, Face.PIXEL, row.value, x + wide - 9, at, 6, Theme.WHITE);
            Parts.bar(g, x + 9, at + 7.4f, wide - 18, 2.4f, row.share, 0xFF2A2B33, row.colour);
            at += 13;
        }
    }
}
