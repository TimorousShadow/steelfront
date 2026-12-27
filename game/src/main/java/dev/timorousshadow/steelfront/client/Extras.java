package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Parts;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
public final class Extras {
    private static final String[] WINDS = {"South", "South-west", "West", "North-west", "North", "North-east", "East", "South-east"};
    private static final List<Deque<Long>> CLICKS = List.of(new ArrayDeque<>(), new ArrayDeque<>());
    private static long joined = Util.getMillis();

    private Extras() {
    }

    @SubscribeEvent
    public static void join(ClientPlayerNetworkEvent.LoggingIn event) {
        joined = Util.getMillis();
    }

    @SubscribeEvent
    public static void press(InputEvent.MouseButton.Pre event) {
        if (event.getAction() == 1 && event.getButton() < 2 && Minecraft.getInstance().screen == null) {
            CLICKS.get(event.getButton()).add(Util.getMillis());
        }
    }

    @SubscribeEvent
    public static void icons(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay().id().equals(VanillaGuiOverlay.POTION_ICONS.id()) && Layout.on("effects")) {
            event.setCanceled(true);
        }
    }

    private static int rate(int button) {
        Deque<Long> d = CLICKS.get(button);
        while (!d.isEmpty() && Util.getMillis() - d.peek() > 1000) {
            d.poll();
        }
        return d.size();
    }

    private static String value(String id, Minecraft mc, LocalPlayer p) {
        switch (id) {
            case "fps":
                return String.valueOf(mc.getFps());
            case "ping":
                PlayerInfo info = p.connection.getPlayerInfo(p.getUUID());
                return (info == null ? 0 : info.getLatency()) + " ms";
            case "position":
                return p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
            case "facing":
                return WINDS[Math.floorMod(Math.round(p.getYRot() / 45), 8)];
            case "speed":
                var moving = p.getVehicle() != null ? p.getVehicle() : p;
                return String.format("%.1f m/s", Math.hypot(moving.getX() - moving.xo, moving.getZ() - moving.zo) * 20);
            case "biome":
                return p.level().getBiome(p.blockPosition()).unwrapKey().map(k -> Theme.label(k.location().getPath())).orElse("Unknown");
            case "light":
                return String.valueOf(p.level().getMaxLocalRawBrightness(p.blockPosition()));
            case "time":
                int t = (int) ((p.level().getDayTime() + 6000) % 24000);
                return String.format("%02d:%02d", t / 1000, t % 1000 * 60 / 1000);
            case "day":
                return String.valueOf(p.level().getDayTime() / 24000 + 1);
            case "clock":
                return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            case "session":
                long s = (Util.getMillis() - joined) / 1000;
                return s >= 3600 ? s / 3600 + " h " + s % 3600 / 60 + " min" : s / 60 + " min";
            case "online":
                return String.valueOf(p.connection.getOnlinePlayers().size());
            case "clicks":
                return rate(0) + " / " + rate(1);
            case "memory":
                Runtime r = Runtime.getRuntime();
                return (r.totalMemory() - r.freeMemory()) * 100 / r.maxMemory() + "%";
            case "durability":
                ItemStack held = p.getMainHandItem();
                return held.isDamageableItem() ? held.getMaxDamage() - held.getDamageValue() + " / " + held.getMaxDamage() : "None";
            default:
                return mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK ? p.level().getBlockState(hit.getBlockPos()).getBlock().getName().getString() : "None";
        }
    }

    private static void chip(GuiGraphics g, Layout.Element e, String value, float x, float y) {
        Theme.box(g, x, y, 82, 12, Draw.fade(Theme.BACK, Layout.glass()));
        if (Layout.label()) {
            float name = Draw.width(Face.PIXEL, e.name(), 6);
            Draw.text(g, Face.PIXEL, e.name(), x + 5, y + 6 - Draw.half(Face.PIXEL, 6), 6, Theme.MUTED);
            Draw.right(g, Face.PIXEL, Draw.clip(Face.PIXEL, value, 6.4f, 69 - name), x + 77, y + 6 - Draw.half(Face.PIXEL, 6.4f), 6.4f, Layout.colour());
        } else {
            Draw.centre(g, Face.PIXEL, Draw.clip(Face.PIXEL, value, 6.4f, 72), x + 41, y + 6 - Draw.half(Face.PIXEL, 6.4f), 6.4f, Layout.colour());
        }
    }

    private static void key(GuiGraphics g, KeyMapping key, String text, float x, float y, float w, float h) {
        boolean down = key.isDown();
        Theme.box(g, x, y, w, h, down ? Theme.RED : Draw.fade(Theme.BACK, Layout.glass()));
        Draw.centre(g, Face.PIXEL, text, x + w / 2, y + h / 2 - Draw.half(Face.PIXEL, 6.6f), 6.6f, down ? Theme.WHITE : Layout.colour());
    }

    private static String cap(KeyMapping key) {
        String s = Theme.name(key);
        return s.length() > 3 ? s.substring(0, 3) : s;
    }

    public static void render(GuiGraphics g, LocalPlayer player, float partial, float w, float h) {
        Minecraft mc = Minecraft.getInstance();
        for (Layout.Element e : Layout.ALL.values()) {
            if (e.plain() && !e.id().equals("keys") && Layout.on(e.id())) {
                float[] at = e.spot().at(w, h);
                Layout.draw(g, e.id(), w, h, () -> chip(g, e, value(e.id(), mc, player), at[0], at[1]));
            }
        }
        Layout.draw(g, "keys", w, h, () -> {
            float x = w - 200;
            float y = h - 184;
            var o = mc.options;
            key(g, o.keyUp, cap(o.keyUp), x + 23, y, 20, 18);
            key(g, o.keyLeft, cap(o.keyLeft), x, y + 20, 20, 18);
            key(g, o.keyDown, cap(o.keyDown), x + 23, y + 20, 20, 18);
            key(g, o.keyRight, cap(o.keyRight), x + 46, y + 20, 20, 18);
            key(g, o.keyAttack, "Left", x, y + 40, 32, 16);
            key(g, o.keyUse, "Right", x + 34, y + 40, 32, 16);
            key(g, o.keyJump, "Jump", x, y + 58, 66, 12);
        });
        List<ItemStack> worn = new ArrayList<>();
        player.getArmorSlots().forEach(s -> worn.add(0, s));
        if (VehicleControl.riding() == null && Settings.get().footHud && worn.stream().anyMatch(s -> !s.isEmpty())) {
            Layout.draw(g, "armour", w, h, () -> {
                float x = w / 2 - 240;
                float y = h - 25.6f;
                for (int i = 0; i < 4; i++) {
                    float cx = x + 1 + i * 24.4f;
                    Theme.box(g, cx, y, 23, 23, Draw.fade(Theme.BACK, Layout.glass()));
                    ItemStack s = worn.get(i);
                    if (!s.isEmpty()) {
                        Draw.item(g, s, cx + 3.5f, y + 2, 16);
                        if (s.isDamageableItem()) {
                            float left = 1 - s.getDamageValue() / (float) s.getMaxDamage();
                            Draw.lift(g, 220, () -> Parts.bar(g, cx + 3, y + 19, 17, 1.8f, left, 0xFF101115, Theme.lamp(left)));
                        }
                    }
                }
            });
        }
        List<MobEffectInstance> effects = player.getActiveEffects().stream().filter(e -> e.showIcon() && !e.getDescriptionId().startsWith("effect.steelfront.")).sorted().limit(6).toList();
        if (!effects.isEmpty()) {
            Layout.draw(g, "effects", w, h, () -> {
                float y = 147;
                for (MobEffectInstance e : effects) {
                    boolean good = e.getEffect().isBeneficial();
                    Theme.box(g, 8, y, 98, 15, Draw.fade(Theme.BACK, Layout.glass()));
                    g.flush();
                    g.pose().pushPose();
                    g.pose().translate(10, y + 1.5f, 0);
                    g.pose().scale(12 / 18f, 12 / 18f, 1);
                    g.blit(0, 0, 0, 18, 18, mc.getMobEffectTextures().get(e.getEffect()));
                    g.pose().popPose();
                    String time = e.isInfiniteDuration() ? "" : MobEffectUtil.formatDuration(e, 1).getString();
                    String name = e.getEffect().getDisplayName().getString() + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "");
                    float room = 72 - Draw.width(Face.PIXEL, time, 6);
                    Draw.text(g, Face.PIXEL, Draw.clip(Face.PIXEL, name, 6, room), 25, y + 7.5f - Draw.half(Face.PIXEL, 6), 6, good ? Theme.WHITE : 0xFFFF6554);
                    Draw.right(g, Face.PIXEL, time, 102, y + 7.5f - Draw.half(Face.PIXEL, 6), 6, Theme.MUTED);
                    y += 16.5f;
                }
            });
        }
    }
}
