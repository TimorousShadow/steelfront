package dev.timorousshadow.steelfront.client;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.client.animation.screen.RefitTransform;
import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.client.input.RefitKey;
import com.tacz.guns.client.sound.SoundPlayManager;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.network.message.ClientMessageInstallVirtualAttachment;
import com.tacz.guns.network.message.ClientMessageRefitGun;
import com.tacz.guns.network.message.ClientMessageSetAttachmentVariant;
import com.tacz.guns.network.message.ClientMessageSetSlotAdapter;
import com.tacz.guns.network.message.ClientMessageUnloadAttachment;
import com.tacz.guns.resource.modifier.AttachmentPropertyManager;
import com.tacz.guns.sound.SoundManager;
import com.tacz.guns.util.AttachmentDataUtils;
import com.tacz.guns.util.LaserColorUtil;
import com.tacz.guns.util.SlotAdapterHelper;
import com.tacz.guns.util.VariantHelper;
import com.tacz.guns.util.VirtualOemAttachment;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RefitScreen extends GunRefitScreen {
    private record Spot(float x, float y, float w, float h, Runnable act) {
    }

    private record Stat(String name, float base, float now, String text, int better) {
    }

    private record Option(int slot, ItemStack stack, boolean stock) {
    }

    private static final java.util.Map<String, String> NAMES = java.util.Map.ofEntries(java.util.Map.entry("ads", "Aim time"), java.util.Map.entry("armor_ignore", "Pierces armour"), java.util.Map.entry("effective_range", "Range"), java.util.Map.entry("hipfire_inaccuracy", "Hip spread"), java.util.Map.entry("sneak_inaccuracy", "Crouch spread"), java.util.Map.entry("lie_inaccuracy", "Crawl spread"), java.util.Map.entry("aim_inaccuracy", "Aim accuracy"), java.util.Map.entry("pierce", "Targets pierced"), java.util.Map.entry("pitch", "Recoil up"), java.util.Map.entry("yaw", "Recoil sideways"), java.util.Map.entry("rpm", "Fire rate"), java.util.Map.entry("ammo_speed", "Bullet speed"));
    private static final float SIDE = 196;
    private final List<Spot> spots = new ArrayList<>();
    private float k = 1, w, h, mx, my, listTop, listH, scroll, most;
    private ItemStack tip = ItemStack.EMPTY;
    private int drag = -1;
    private float barX, barY, barW;
    private AttachmentType barFor;
    private String word;
    private long wordAt;

    @Override
    public void init() {
        clearWidgets();
    }

    private void place(double mouseX, double mouseY) {
        k = Math.min(Fit.base(width, height), Math.min(width / 560f, height / 330f));
        w = width / k;
        h = height / k;
        mx = (float) mouseX / k;
        my = (float) mouseY / k;
    }

    private boolean over(float x, float y, float w, float h) {
        return Theme.over(mx, my, x, y, w, h);
    }

    private void click(float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
    }

    private boolean spot(float x, float y, float w, float h, Runnable act) {
        spots.add(new Spot(x, y, w, h, act));
        return over(x, y, w, h);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        place(mouseX, mouseY);
        spots.clear();
        tip = ItemStack.EMPTY;
        LocalPlayer player = minecraft.player;
        ItemStack stack = player == null ? ItemStack.EMPTY : player.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) {
            onClose();
            return;
        }
        float before = Draw.scale;
        g.flush();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        Draw.scale = k;
        float open = RefitTransform.getOpeningProgress();
        float ease = 1 - (1 - open) * (1 - open) * (1 - open);
        float shift = (1 - ease) * (SIDE + 20);
        g.pose().pushPose();
        g.pose().translate(-shift, 0, 0);
        stats(g, player, stack, gun, 10);
        g.pose().popPose();
        g.pose().pushPose();
        g.pose().translate(shift, 0, 0);
        fittings(g, player, stack, gun, w - SIDE - 10);
        g.pose().popPose();
        if (word != null && Util.getMillis() - wordAt < 2600) {
            float tw = Draw.width(Face.TEXT, word, 7) + 16;
            Theme.plate(g, w / 2 - tw / 2, h - 34, tw, 16, 0.95f);
            Draw.centre(g, Face.TEXT, word, w / 2, h - 26 - Draw.half(Face.TEXT, 7), 7, Theme.YELLOW);
        }
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
        if (!tip.isEmpty() && drag < 0) {
            g.renderTooltip(font, tip, mouseX, mouseY);
        }
    }

    private static List<Stat> read(LocalPlayer player, ItemStack stack, IGun gun) {
        List<Stat> out = new ArrayList<>();
        var index = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElse(null);
        var cache = IGunOperator.fromLivingEntity(player).getCacheProperty();
        if (index == null || cache == null) {
            return out;
        }
        var data = index.getGunData();
        int plain = data.getAmmoAmount();
        int size = AttachmentDataUtils.getAmmoCountWithAttachment(stack, data);
        if (!gun.useInventoryAmmo(stack)) {
            out.add(new Stat("Magazine", plain / 100f, size / 100f, size > plain ? size + " (+" + (size - plain) + ")" : String.valueOf(size), Integer.compare(size, plain)));
        }
        AttachmentPropertyManager.getModifiers().forEach((key, modifier) -> modifier.getPropertyDiagramsData(stack, data, cache).forEach(line -> {
            double change = line.modifier().doubleValue();
            float base = (float) Mth.clamp(line.defaultPercent(), 0, 1);
            String text = change > 0 ? line.positivelyString() : change < 0 ? line.negativeString() : line.defaultString();
            out.add(new Stat(NAMES.getOrDefault(line.titleKey().substring(line.titleKey().lastIndexOf('.') + 1), I18n.get(line.titleKey())), base, change == 0 ? base : (float) Mth.clamp(base + line.modifierPercent(), 0, 1), ChatFormatting.stripFormatting(text), change == 0 ? 0 : change > 0 == line.positivelyBetter() ? 1 : -1));
        }));
        return out;
    }

    private void stats(GuiGraphics g, LocalPlayer player, ItemStack stack, IGun gun, float x) {
        List<Stat> rows = read(player, stack, gun);
        float step = Math.min(13, (h - 90) / Math.max(1, rows.size()));
        float tall = 62 + rows.size() * step;
        float y = Math.max(10, (h - tall) / 2);
        Theme.sheet(g, x, y, SIDE, tall);
        String name = stack.getHoverName().getString();
        float size = Math.min(14, 14 * (SIDE - 24) / Draw.width(Face.TITLE, name, 14));
        Theme.title(g, name, x + 12, y + 11, size, Theme.RED);
        Draw.text(g, Face.PIXEL, "Fire mode", x + 12, y + 33.5f, 6.2f, Theme.MUTED);
        var data = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).map(i -> i.getGunData()).orElse(null);
        if (data != null) {
            float at = x + 54;
            for (var mode : data.getFireModeSet()) {
                boolean on = mode == gun.getFireMode(stack);
                at += Theme.tag(g, Theme.label(mode.name().toLowerCase()), at, y + 31.5f, on ? Theme.YELLOW : 0xFF2E2F38, on ? 0xFF3A2A08 : Theme.MUTED) + 3;
            }
            if (data.getFireModeSet().size() > 1) {
                boolean over = spot(x + 50, y + 29, at - x - 48, 14, () -> {
                    IClientPlayerGunOperator.fromLocalPlayer(player).fireSelect();
                    click(1);
                });
                if (over) {
                    Draw.frame(g, x + 51.5f, y + 29.5f, at - x - 52, 13, 0.7f, Theme.WHITE);
                }
            }
        }
        float at = y + 50;
        float bx = x + 78;
        float bw = 42;
        for (Stat row : rows) {
            float mid = at + step / 2;
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, row.name, 6.2f, 64), x + 12, mid - Draw.half(Face.TEXT, 6.2f), 6.2f, Theme.WHITE);
            int tint = row.better > 0 ? Theme.GREEN : row.better < 0 ? Theme.RED : 0xFFB9B8C4;
            Draw.rect(g, bx, mid - 1.6f, bw, 3.2f, 0xFF0D0E11);
            Draw.rect(g, bx, mid - 1.6f, bw * Math.min(row.base, row.now), 3.2f, 0xFFB9B8C4);
            if (row.better != 0) {
                float from = Math.min(row.base, row.now);
                Draw.rect(g, bx + bw * from, mid - 1.6f, Math.max(1, bw * (Math.max(row.base, row.now) - from)), 3.2f, tint);
            }
            float room = SIDE - 12 - (bx + bw + 4 - x);
            float fit = Math.max(4.8f, Math.min(6, 6 * room / Math.max(1, Draw.width(Face.PIXEL, row.text, 6))));
            Draw.right(g, Face.PIXEL, Draw.clip(Face.PIXEL, row.text, fit, room), x + SIDE - 12, mid - Draw.half(Face.PIXEL, fit), fit, tint);
            at += step;
        }
    }

    private void fittings(GuiGraphics g, LocalPlayer player, ItemStack stack, IGun gun, float x) {
        float y = 10;
        float tall = h - 20;
        Theme.sheet(g, x, y, SIDE, tall);
        Theme.title(g, "Attachments", x + 12, y + 11, 14, Theme.RED);
        boolean shut = spot(x + SIDE - 25, y + 8, 17, 17, () -> {
            click(0.9f);
            onClose();
        });
        Theme.close(g, x + SIDE - 21, y + 11, shut);
        AttachmentType now = RefitTransform.getCurrentTransformType();
        float cell = (SIDE - 24) / 3;
        int i = 0;
        for (AttachmentType type : AttachmentType.values()) {
            if (type == AttachmentType.NONE) {
                continue;
            }
            float cx = x + 12 + i % 3 * cell + cell / 2;
            float cy = y + 32 + i / 3 * 52;
            boolean allowed = gun.allowAttachmentType(stack, type);
            ItemStack fitted = held(gun, stack, type);
            boolean over = allowed ? spot(cx - cell / 2 + 1, cy, cell - 2, 50, () -> choose(type)) : over(cx - cell / 2 + 1, cy, cell - 2, 50);
            Theme.tile(g, cx, cy + 18, 17, !allowed ? 0xFF19191E : over ? 0xFF34353E : 0xFF25262C, now == type ? Theme.RED : 0);
            if (!fitted.isEmpty()) {
                Draw.item(g, fitted, cx - 9, cy + 9, 18);
                if (over) {
                    tip = fitted;
                }
            } else {
                Draw.centre(g, Face.PIXEL, allowed ? "Empty" : "No slot", cx, cy + 18 - Draw.half(Face.PIXEL, 5), 5, Theme.DIM);
            }
            Theme.label(g, GunTips.slot(type), cx - 25, cy + 36, 50, now == type ? Theme.BLUE : Theme.FRAME, allowed ? Theme.WHITE : Theme.DIM);
            i++;
        }
        float at = y + 142;
        float low = y + tall - 12;
        barFor = null;
        if (now == AttachmentType.NONE) {
            if (TimelessAPI.getGunDisplay(stack).map(d -> d.getLaserConfig()).filter(c -> c.canEdit()).isPresent()) {
                low -= 38;
                colours(g, stack, x + 12, low + 4, AttachmentType.NONE);
            }
            List<String> lines = Draw.wrap(Face.TEXT, "Pick a slot to see what you can fit.", 6.8f, SIDE - 28);
            for (int n = 0; n < lines.size(); n++) {
                Draw.centre(g, Face.TEXT, lines.get(n), x + SIDE / 2, at + 10 + n * 9, 6.8f, Theme.MUTED);
            }
            return;
        }
        ItemStack fitted = held(gun, stack, now);
        if (!fitted.isEmpty()) {
            float by = low - 17;
            boolean over = spot(x + 12, by, SIDE - 24, 17, () -> remove(player, fitted, now));
            Theme.button(g, "Remove " + GunTips.slot(now).toLowerCase(), x + 12, by, SIDE - 24, 17, true, over);
            low = by - 5;
            boolean laser = fitted.getItem() instanceof IAttachment part && TimelessAPI.getClientAttachmentIndex(part.getAttachmentId(fitted)).map(d -> d.getLaserConfig()).filter(c -> c.canEdit()).isPresent();
            if (laser) {
                low -= 38;
                colours(g, fitted, x + 12, low + 4, now);
            }
        }
        at = adapters(g, stack, fitted, now, x + 12, at);
        at = variants(g, fitted, now, x + 12, at);
        options(g, player, stack, gun, now, x + 12, at, low);
    }

    private static ItemStack held(IGun gun, ItemStack stack, AttachmentType type) {
        ItemStack fitted = gun.getAttachment(stack, type);
        return fitted.isEmpty() ? gun.getBuiltinAttachment(stack, type) : fitted;
    }

    private void choose(AttachmentType type) {
        AttachmentType next = RefitTransform.getCurrentTransformType() == type ? AttachmentType.NONE : type;
        if (RefitTransform.changeRefitScreenView(next)) {
            scroll = 0;
            click(1);
        }
    }

    private void remove(LocalPlayer player, ItemStack fitted, AttachmentType type) {
        if (player.getInventory().getFreeSlot() == -1 && !VirtualOemAttachment.isMarked(fitted)) {
            word = "Your inventory is full.";
            wordAt = Util.getMillis();
            click(0.6f);
            return;
        }
        SoundPlayManager.playerRefitSound(fitted, player, SoundManager.UNINSTALL_SOUND);
        NetworkHandler.CHANNEL.sendToServer(new ClientMessageUnloadAttachment(player.getInventory().selected, type));
    }

    private float chips(GuiGraphics g, String title, List<String> names, List<Boolean> on, List<Runnable> acts, float x, float y) {
        Draw.text(g, Face.PIXEL, title, x, y, 6, Theme.MUTED);
        float cx = x;
        float cy = y + 9;
        for (int i = 0; i < names.size(); i++) {
            String text = Draw.clip(Face.PIXEL, names.get(i), 5.8f, SIDE - 34);
            float cw = Draw.width(Face.PIXEL, text, 5.8f) + 9;
            if (cx + cw > x + SIDE - 24) {
                cx = x;
                cy += 14;
            }
            Runnable act = acts.get(i);
            boolean over = act == null ? false : spot(cx, cy, cw, 12, act);
            Draw.rect(g, cx, cy, cw, 11, on.get(i) ? Theme.RED : over ? 0xFF565564 : Theme.FRAME);
            Draw.rect(g, cx, cy + 11, cw, 1.2f, on.get(i) ? Theme.RED_DARK : Theme.LIP);
            Draw.text(g, Face.PIXEL, text, cx + 4.5f, cy + 5.5f - Draw.half(Face.PIXEL, 5.8f), 5.8f, act == null && !on.get(i) ? Theme.DIM : Theme.WHITE);
            cx += cw + 3;
        }
        return cy + 18;
    }

    private float adapters(GuiGraphics g, ItemStack stack, ItemStack fitted, AttachmentType type, float x, float y) {
        var list = SlotAdapterHelper.getAvailableSlotAdapters(stack, type);
        if (list.isEmpty()) {
            return y;
        }
        ResourceLocation id = fitted.getItem() instanceof IAttachment part ? part.getAttachmentId(fitted) : null;
        ResourceLocation current = SlotAdapterHelper.getSelectedAvailableSlotAdapter(stack, type);
        List<String> names = new ArrayList<>(List.of("None"));
        List<Boolean> on = new ArrayList<>(List.of(current == null));
        List<Runnable> acts = new ArrayList<>();
        acts.add(id == null || SlotAdapterHelper.allowsDirectAttachment(stack, id) ? () -> adapter(type, null) : null);
        for (var entry : list) {
            names.add(I18n.get(entry.getValue().getPojo().getName()));
            on.add(entry.getKey().equals(current));
            acts.add(id == null || entry.getValue().allowsAttachment(id) ? () -> adapter(type, entry.getKey()) : null);
        }
        return chips(g, "Mount", names, on, acts, x, y);
    }

    private void adapter(AttachmentType type, ResourceLocation id) {
        scroll = 0;
        click(1);
        NetworkHandler.CHANNEL.sendToServer(new ClientMessageSetSlotAdapter(minecraft.player.getInventory().selected, type, id));
    }

    private float variants(GuiGraphics g, ItemStack fitted, AttachmentType type, float x, float y) {
        if (!(fitted.getItem() instanceof IAttachment part)) {
            return y;
        }
        ResourceLocation id = part.getAttachmentId(fitted);
        var list = TimelessAPI.getAllCommonAttachmentVariantIndex().stream().filter(e -> e.getValue().appliesTo(id)).sorted(java.util.Comparator.comparingInt(e -> e.getValue().getSort())).toList();
        if (list.isEmpty()) {
            return y;
        }
        ResourceLocation current = VariantHelper.getVariant(fitted);
        List<String> names = new ArrayList<>(List.of("Standard"));
        List<Boolean> on = new ArrayList<>(List.of(current == null));
        List<Runnable> acts = new ArrayList<>();
        acts.add(() -> variant(type, null));
        for (var entry : list) {
            names.add(I18n.get(entry.getValue().getPojo().getName()));
            on.add(entry.getKey().equals(current));
            acts.add(() -> variant(type, entry.getKey()));
        }
        return chips(g, "Version", names, on, acts, x, y);
    }

    private void variant(AttachmentType type, ResourceLocation id) {
        click(1);
        NetworkHandler.CHANNEL.sendToServer(new ClientMessageSetAttachmentVariant(minecraft.player.getInventory().selected, type, id));
    }

    private static List<Option> find(LocalPlayer player, ItemStack stack, IGun gun, AttachmentType type) {
        List<Option> out = new ArrayList<>();
        Set<ResourceLocation> seen = new HashSet<>();
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack item = inventory.getItem(i);
            IAttachment part = IAttachment.getIAttachmentOrNull(item);
            if (part != null && part.getType(item) == type && gun.allowAttachment(stack, item)) {
                seen.add(part.getAttachmentId(item));
                out.add(new Option(i, item, false));
            }
        }
        ResourceLocation id = gun.getGunId(stack);
        ResourceLocation current = gun.getAttachmentId(stack, type);
        TimelessAPI.getAllCommonAttachmentIndex().stream().filter(e -> e.getValue().getType() == type && VirtualOemAttachment.isAllowedVirtualOem(id, e.getKey(), type) && VirtualOemAttachment.shouldShowIcon(id, e.getKey(), type) && !seen.contains(e.getKey()) && !e.getKey().equals(current)).sorted(java.util.Comparator.comparingInt(e -> e.getValue().getSort())).forEach(e -> {
            ItemStack item = AttachmentItemBuilder.create().setId(e.getKey()).build();
            if (gun.allowAttachment(stack, item)) {
                out.add(0, new Option(-1, item, true));
            }
        });
        return out;
    }

    private void options(GuiGraphics g, LocalPlayer player, ItemStack stack, IGun gun, AttachmentType type, float x, float y, float low) {
        List<Option> list = find(player, stack, gun, type);
        float wide = SIDE - 24;
        Theme.divider(g, "In your inventory", String.valueOf(list.size()), x, y + 1, wide);
        listTop = y + 14;
        listH = Math.max(0, low - listTop);
        most = Math.max(0, list.size() * 21 - listH);
        scroll = Mth.clamp(scroll, 0, most);
        if (list.isEmpty()) {
            List<String> lines = Draw.wrap(Face.TEXT, "Nothing here fits this slot. Make some at a gun bench.", 6.6f, wide - 6);
            for (int n = 0; n < lines.size(); n++) {
                Draw.centre(g, Face.TEXT, lines.get(n), x + wide / 2, listTop + 6 + n * 9, 6.6f, Theme.MUTED);
            }
            return;
        }
        boolean inside = over(x, listTop, wide, listH);
        Draw.window(g, x, listTop, wide, listH);
        float room = most > 0 ? wide - 5 : wide;
        for (int i = 0; i < list.size(); i++) {
            Option option = list.get(i);
            float ry = listTop + i * 21 - scroll;
            if (ry < listTop - 21 || ry > listTop + listH) {
                continue;
            }
            float top = Math.max(ry, listTop);
            float bottom = Math.min(ry + 19, listTop + listH);
            boolean over = bottom > top && spot(x, top, room, bottom - top, () -> fit(player, option, type)) && inside;
            Theme.box(g, x, ry, room, 19, over ? 0xFF383744 : 0xFF22222A);
            Draw.item(g, option.stack, x + 3, ry + 2, 15);
            Draw.text(g, Face.BOLD, Draw.clip(Face.BOLD, option.stack.getHoverName().getString(), 6.2f, room - 56), x + 22, ry + 9.5f - Draw.half(Face.BOLD, 6.2f), 6.2f, Theme.WHITE);
            Draw.right(g, Face.PIXEL, option.stock ? "Built in" : over ? "Fit" : option.stack.getCount() > 1 ? "x" + option.stack.getCount() : "", x + room - 6, ry + 9.5f - Draw.half(Face.PIXEL, 5.6f), 5.6f, over ? Theme.GREEN : Theme.MUTED);
            if (over) {
                tip = option.stack;
            }
        }
        Draw.unwindow(g);
        if (most > 0) {
            float size = listH * listH / (list.size() * 21);
            Draw.rect(g, x + wide - 2, listTop, 2, listH, 0xFF17171B);
            Draw.rect(g, x + wide - 2, listTop + scroll / most * (listH - size), 2, size, 0xFF5C5B6A);
        }
    }

    private void fit(LocalPlayer player, Option option, AttachmentType type) {
        SoundPlayManager.playerRefitSound(option.stack, player, SoundManager.INSTALL_SOUND);
        int held = player.getInventory().selected;
        if (option.stock) {
            NetworkHandler.CHANNEL.sendToServer(new ClientMessageInstallVirtualAttachment(held, type, ((IAttachment) option.stack.getItem()).getAttachmentId(option.stack)));
        } else {
            NetworkHandler.CHANNEL.sendToServer(new ClientMessageRefitGun(option.slot, held, type));
        }
    }

    private void colours(GuiGraphics g, ItemStack item, float x, float y, AttachmentType type) {
        int rgb = LaserColorUtil.getLaserColor(item);
        float[] hsb = Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
        barFor = type;
        barX = x;
        barY = y + 10;
        barW = SIDE - 24;
        Draw.text(g, Face.PIXEL, "Laser colour", x, y, 6, Theme.MUTED);
        Draw.rect(g, x + barW - 16, y - 1, 16, 7, 0xFF000000 | rgb);
        for (int row = 0; row < 2; row++) {
            float ry = barY + row * 11;
            for (int i = 0; i < 24; i++) {
                float a = i / 24f;
                float b = (i + 1) / 24f;
                int from = row == 0 ? Color.HSBtoRGB(a, 1, 1) : Color.HSBtoRGB(hsb[0], a, 1);
                int to = row == 0 ? Color.HSBtoRGB(b, 1, 1) : Color.HSBtoRGB(hsb[0], b, 1);
                Draw.sideways(g, x + barW * a, ry, barW / 24, 8, from, to);
            }
            float knob = x + barW * hsb[row];
            Draw.rect(g, Mth.clamp(knob - 1.8f, x, x + barW - 3.6f), ry - 1.4f, 3.6f, 10.8f, 0xFF000000);
            Draw.rect(g, Mth.clamp(knob - 1, x + 0.8f, x + barW - 2.8f), ry - 0.6f, 2, 9.2f, 0xFFFFFFFF);
        }
    }

    private void slide() {
        ItemStack stack = minecraft.player.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null || barFor == null || drag < 0) {
            return;
        }
        ItemStack item = barFor == AttachmentType.NONE ? stack : gun.getAttachment(stack, barFor);
        int rgb = LaserColorUtil.getLaserColor(item);
        float[] hsb = Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
        hsb[drag] = Mth.clamp((mx - barX) / barW, drag == 1 ? 0.02f : 0, drag == 0 ? 0.998f : 1);
        int next = Color.HSBtoRGB(hsb[0], hsb[1], 1);
        if (barFor == AttachmentType.NONE) {
            gun.setLaserColor(stack, next);
        } else if (item.getItem() instanceof IAttachment part) {
            part.setLaserColor(item, next);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        place(mouseX, mouseY);
        if (barFor != null && over(barX, barY - 1, barW, 21)) {
            drag = my < barY + 9.5f ? 0 : 1;
            slide();
            return true;
        }
        for (Spot spot : List.copyOf(spots)) {
            if (over(spot.x, spot.y, spot.w, spot.h)) {
                spot.act.run();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        place(mouseX, mouseY);
        slide();
        return drag >= 0;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        drag = -1;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll = Mth.clamp(scroll - (float) amount * 21, 0, most);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (RefitKey.REFIT_KEY.matches(key, scan) || minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    public void tap(AttachmentType type, boolean first) {
        if (!first) {
            int i = type.ordinal();
            float cell = (SIDE - 24) / 3;
            mouseClicked((w - SIDE - 10 + 12 + (i % 3 + 0.5f) * cell) * k, (60 + i / 3 * 52) * k, 0);
        } else {
            mouseClicked((w - SIDE - 10 + 40) * k, (listTop + 8) * k, 0);
        }
    }
}
