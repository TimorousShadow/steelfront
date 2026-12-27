package dev.timorousshadow.steelfront.client;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.EntityKillByGunEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.block.AbstractGunSmithTableBlock;
import com.tacz.guns.block.AmmoStorageBlock;
import com.tacz.guns.block.GunDisplayCaseBlock;
import com.tacz.guns.client.event.RenderCrosshairEvent;
import com.tacz.guns.client.gui.overlay.DisplayCaseLockHintOverlay;
import com.tacz.guns.client.input.InteractKey;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.config.util.InteractKeyConfigRead;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Parts;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.MinecraftForge;

import java.lang.reflect.Field;

final class GunHud {
    private static final long MARK = 320, TALLY = 3200;
    private static long hit = -9999, kill = -9999;
    private static boolean head, headKill;
    private static int kills;
    private static Field note, noteTime;

    private GunHud() {
    }

    static void start() {
        MinecraftForge.EVENT_BUS.unregister(RenderCrosshairEvent.class);
        MinecraftForge.EVENT_BUS.addListener(GunHud::hurt);
        MinecraftForge.EVENT_BUS.addListener(GunHud::killed);
        try {
            note = DisplayCaseLockHintOverlay.class.getDeclaredField("message");
            noteTime = DisplayCaseLockHintOverlay.class.getDeclaredField("ticksRemaining");
            note.setAccessible(true);
            noteTime.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            note = null;
        }
    }

    static void quiet() {
        if (RenderConfig.RENDER_CREATIVE_PACK_SIDEBAR.get()) {
            RenderConfig.RENDER_CREATIVE_PACK_SIDEBAR.set(false);
        }
        if (RenderConfig.ENABLE_TACZ_ID_IN_TOOLTIP.get()) {
            RenderConfig.ENABLE_TACZ_ID_IN_TOOLTIP.set(false);
        }
    }

    private static void hurt(EntityHurtByGunEvent.Post event) {
        if (event.getLogicalSide().isClient() && event.getAttacker() == Minecraft.getInstance().player) {
            struck(event.isHeadShot());
        }
    }

    private static void killed(EntityKillByGunEvent event) {
        if (event.getLogicalSide().isClient() && event.getAttacker() == Minecraft.getInstance().player) {
            felled(event.isHeadShot());
        }
    }

    static void struck(boolean headshot) {
        hit = Util.getMillis();
        head = headshot;
    }

    static void felled(boolean headshot) {
        long now = Util.getMillis();
        kills = now - kill < TALLY ? kills + 1 : 1;
        kill = now;
        headKill = headshot;
    }

    static void draw(GuiGraphics g, LocalPlayer player, float partial, float w, float h) {
        float cx = w / 2;
        float cy = h / 2;
        ItemStack stack = player.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun != null) {
            cross(g, player, stack, partial, cx, cy);
            marks(g, cx, cy);
            heat(g, stack, gun, cx, cy + 42);
        }
        String[] hint = hint(player, gun != null);
        if (hint != null) {
            Theme.hint(g, hint[0], hint[1], cx - Theme.hintWidth(hint[0], hint[1]) / 2, cy + 20, 1);
        }
        String said = said();
        if (said != null) {
            float tw = Draw.width(Face.TEXT, said, 7) + 14;
            Theme.plate(g, cx - tw / 2, cy + 60, tw, 15, 0.9f);
            Draw.centre(g, Face.TEXT, said, cx, cy + 67.5f - Draw.half(Face.TEXT, 7), 7, Theme.YELLOW);
        }
    }

    private static void cross(GuiGraphics g, LocalPlayer player, ItemStack stack, float partial, float cx, float cy) {
        if (!Minecraft.getInstance().options.getCameraType().isFirstPerson() || IGunOperator.fromLivingEntity(player).getSynReloadState().getStateType().isReloading()) {
            return;
        }
        var operator = IClientPlayerGunOperator.fromLocalPlayer(player);
        var display = TimelessAPI.getGunDisplay(stack).orElse(null);
        boolean always = display != null && display.isShowCrosshair();
        float alpha = always ? 1 : 1 - operator.getClientAimingProgress(partial) * 1.6f;
        if (display != null && display.getAnimationStateMachine() != null) {
            var context = display.getAnimationStateMachine().getContext();
            if (context != null && context.shouldHideCrossHair()) {
                return;
            }
        }
        if (alpha <= 0.05f) {
            return;
        }
        float moving = (float) Math.min(1.5, player.getDeltaMovement().horizontalDistance() * 9);
        float kick = Math.max(0, 1 - (com.tacz.guns.util.time.GunTime.nowMillis() - operator.getDataHolder().clientLastShootTimestamp) / 220f);
        Hud.cross(g, cx, cy, 5 + (moving + Math.min(1, kick)) * 7, alpha);
    }

    private static void marks(GuiGraphics g, float cx, float cy) {
        long now = Util.getMillis();
        boolean dead = now - kill < MARK;
        long since = dead ? now - kill : now - hit;
        if (since < MARK) {
            float t = since / (float) MARK;
            float gap = 5 + (dead ? 5 : 2) * t;
            float size = dead ? 7 : 5;
            int colour = dead || head ? Theme.RED : 0xFFFFFFFF;
            for (int pass = 0; pass < 2; pass++) {
                int c = Draw.fade(pass == 0 ? 0xA0000000 : colour, 1 - t * t);
                float thick = (dead ? 1.8f : 1.2f) + (pass == 0 ? 1.4f : 0);
                for (int i = 0; i < 4; i++) {
                    int sx = i % 2 == 0 ? -1 : 1;
                    int sy = i < 2 ? -1 : 1;
                    Draw.line(g, cx + sx * gap, cy + sy * gap, cx + sx * (gap + size), cy + sy * (gap + size), thick, c);
                }
            }
        }
        long told = now - kill;
        if (told < TALLY) {
            float alpha = Math.min(1, (TALLY - told) / 700f);
            float pop = Math.max(0, 1 - told / 160f);
            String text = kills == 1 ? headKill ? "Headshot" : "Kill" : kills + " kills";
            float size = 9 + pop * 4;
            for (int i = 0; i < 4; i++) {
                Draw.centre(g, Face.PIXEL, text, cx + (i % 2 == 0 ? -0.8f : 0.8f), cy - 38 - size / 2 + (i < 2 ? -0.8f : 0.8f), size, Draw.fade(0xD0101115, alpha));
            }
            Draw.centre(g, Face.PIXEL, text, cx, cy - 38 - size / 2, size, Draw.fade(headKill ? Theme.RED : Theme.WHITE, alpha));
        }
    }

    private static void heat(GuiGraphics g, ItemStack stack, IGun gun, float cx, float y) {
        var data = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).map(i -> i.getGunData().getHeatData()).orElse(null);
        if (data == null || !gun.hasHeatData(stack)) {
            return;
        }
        float value = Math.min(1, gun.getHeatAmount(stack) / data.getHeatMax());
        boolean locked = gun.isOverheatLocked(stack);
        if (value <= 0.01f && !locked) {
            return;
        }
        boolean blink = locked && Util.getMillis() / 250 % 2 == 0;
        int colour = locked ? blink ? Theme.RED : Theme.YELLOW : value < 0.5f ? Theme.WHITE : value < 0.8f ? Theme.YELLOW : Theme.RED;
        Theme.plate(g, cx - 42, y, 84, 17, 0.75f);
        Draw.text(g, Face.PIXEL, locked ? "Overheated" : "Heat", cx - 36, y + 3.4f, 5.8f, locked ? colour : Theme.WHITE);
        Draw.right(g, Face.PIXEL, Math.round(value * 100) + "%", cx + 36, y + 3.4f, 5.8f, colour);
        Parts.bar(g, cx - 36, y + 11, 72, 2.6f, value, 0xFF101116, colour);
    }

    private static String[] hint(LocalPlayer player, boolean armed) {
        Minecraft mc = Minecraft.getInstance();
        if (!armed || mc.screen != null || VehicleControl.looking != null) {
            return null;
        }
        String key = Theme.name(InteractKey.INTERACT_KEY);
        if (mc.hitResult instanceof EntityHitResult at) {
            return InteractKeyConfigRead.canInteractEntity(at.getEntity()) ? new String[]{key, "Interact"} : null;
        }
        if (!(mc.hitResult instanceof BlockHitResult at) || at.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
            return null;
        }
        var state = player.level().getBlockState(at.getBlockPos());
        if (state.getBlock() instanceof AmmoStorageBlock) {
            return new String[]{key, "Take ammo for this gun"};
        }
        if (state.getBlock() instanceof GunDisplayCaseBlock) {
            return state.getValue(GunDisplayCaseBlock.LOCKED) ? null : new String[]{key, "Place or take a gun"};
        }
        if (!InteractKeyConfigRead.canInteractBlock(state)) {
            return null;
        }
        return new String[]{key, state.getBlock() instanceof AbstractGunSmithTableBlock ? "Open the gun bench" : "Use " + state.getBlock().getName().getString().toLowerCase()};
    }

    private static String said() {
        try {
            return note == null || noteTime.getInt(null) <= 0 ? null : ((Component) note.get(null)).getString();
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
