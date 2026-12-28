package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Fit;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Parts;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.item.GunItem;
import dev.timorousshadow.steelfront.item.VehicleKitItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class Tips {
    record Row(String name, float value, String text) {
    }

    private static final float W = 172;

    private Tips() {
    }

    public static void item(GuiGraphics g, ItemStack stack, List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> parts, float mx, float my, int screenW, int screenH) {
        Minecraft mc = Minecraft.getInstance();
        float before = Draw.scale;
        float k = Fit.base(screenW, screenH) * 1.06f;
        List<Row> rows = new ArrayList<>();
        String type = null;
        String side = null;
        if (stack.getItem() instanceof GunItem item) {
            Specs.Gun gun = item.spec;
            Specs.Round round = Specs.ROUNDS.get(gun.round);
            type = gun.type;
            side = GunItem.ammo(stack) + " / " + gun.magazine;
            rows.add(new Row("Damage", round.damage / 20, String.valueOf(Math.round(round.damage))));
            rows.add(new Row("Fire rate", gun.rpm / 1100f, gun.rpm + " rpm"));
            rows.add(new Row("Accuracy", 1 - gun.spreadAim / 1.5f, String.format("%.2f°", gun.spreadAim)));
            rows.add(new Row("Recoil", gun.recoilUp / 3, String.format("%.1f°", gun.recoilUp)));
            rows.add(new Row("Penetration", round.pen / 30, Math.round(round.pen) + " mm"));
        } else if (stack.getItem() instanceof VehicleKitItem item) {
            Specs.Vehicle v = Specs.VEHICLES.get(item.id);
            type = v.type;
            side = Math.round(v.mass) + " t";
            Specs.Zone hull = v.armor.get(0);
            if (v.armed()) {
            rows.add(new Row("Front armour", hull.front / 250, Math.round(hull.front) + " mm"));
            rows.add(new Row("Side armour", hull.side / 250, Math.round(hull.side) + " mm"));
            }
            if (!v.towed) rows.add(new Row("Top speed", v.maxSpeed / (v.armed() ? 90 : 165), Math.round(v.maxSpeed) + " km/h"));
            if (!v.seats.isEmpty()) rows.add(new Row(v.armed() ? "Crew" : "Seats", v.seats.size() / (v.armed() ? 6f : 12f), String.valueOf(v.seats.size())));
            if (v.cargo > 0) rows.add(new Row("Cargo", v.cargo / 54f, v.cargo + " stacks"));
            if (v.tank > 0) rows.add(new Row("Tank", v.tank / 64000f, String.format("%,d mB", v.tank)));
        }
        String space = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()).getNamespace();
        ItemStack shown = stack;
        if (space.equals("minecraft")) {
            type = kind(stack);
            if (stats(stack, rows)) {
                shown = stack.copy();
                shown.hideTooltipPart(ItemStack.TooltipPart.MODIFIERS);
            }
            if (stack.isDamageableItem()) {
                int left = stack.getMaxDamage() - stack.getDamageValue();
                rows.add(new Row("Durability", left / (float) stack.getMaxDamage(), left + " / " + stack.getMaxDamage()));
            }
        }
        List<Component> added = new ArrayList<>();
        if (space.equals("tacz")) {
            String[] about = GunKeys.tip(stack, rows, added);
            type = about[0];
            side = about[1];
        }
        List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> extra = parts.stream().filter(p -> !p.getClass().getName().startsWith("com.tacz.") && !(p instanceof net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip)).toList();
        List<String> lines = new ArrayList<>();
        List<Integer> tints = new ArrayList<>();
        List<Component> all = new ArrayList<>(shown.getTooltipLines(mc.player, mc.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL));
        all.addAll(added);
        for (int i = stack.getItem() instanceof VehicleKitItem ? 3 : 1; i < all.size(); i++) {
            String text = all.get(i).getString();
            if (!text.isBlank()) {
                for (String part : Draw.wrap(Face.TEXT, text, 6.8f, W - 22)) {
                    lines.add(part);
                    tints.add(tint(all.get(i)));
                }
            }
        }
        String name = stack.getHoverName().getString();
        float size = Math.min(10, 10 * (W - 44) / Draw.width(Face.TITLE, name, 10));
        float w = rows.isEmpty() ? Math.min(W, Math.max(Math.max(Draw.width(Face.TITLE, name, size) + 42, 96), lines.stream().map(l -> Draw.width(Face.TEXT, l, 6.8f)).max(Float::compare).orElse(0f) + 20)) : W;
        float h = 34 + (rows.isEmpty() ? 0 : rows.size() * 12 + 7) + (lines.isEmpty() ? 0 : lines.size() * 9.2f + 7);
        for (var part : extra) {
            w = Math.max(w, part.getWidth(mc.font) + 20);
            h += part.getHeight() + 7;
        }
        int hue = stack.getItem() instanceof GunItem || GunKeys.gun(stack) ? 0xFF7A2320 : stack.getItem() instanceof VehicleKitItem ? 0xFF1F5A45 : space.equals("steelfront") || space.equals("tacz") ? 0xFF2A2F86 : switch (stack.getRarity()) {
            case UNCOMMON -> 0xFF66501A;
            case RARE -> 0xFF1D5468;
            case EPIC -> 0xFF5C2466;
            default -> 0xFF3A3A46;
        };
        float x = mx / k + 12;
        float y = my / k - 10;
        if (x + w > screenW / k - 4) {
            x = mx / k - w - 10;
        }
        x = Math.max(4, x);
        y = Math.max(4, Math.min(y, screenH / k - h - 4));
        g.flush();
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.pose().scale(k, k, 1);
        Draw.scale = k;
        int rim = Draw.mix(hue, 0xFFC8CCF0, 0.42f);
        Theme.notched(g, x - 5, y - 5, w + 10, h + 10, 4, 0xFF191A20);
        Draw.vertical(g, x + 1.6f, y + 1.6f, w - 3.2f, h * 0.62f, hue, Draw.fade(hue, 0));
        Theme.open(g, x, y, w, h, 1.6f, rim);
        for (int i = 0; i < 4; i++) {
            Draw.rect(g, i % 2 == 0 ? x + 1.6f : x + w - 3.2f, i < 2 ? y + 1.6f : y + h - 3.2f, 1.6f, 1.6f, rim);
        }
        Draw.item(g, stack.copyWithCount(1), x + 9, y + 8, 20);
        Draw.text(g, Face.TITLE, name, x + 34, y + 9.8f, size, 0x80000000);
        Draw.text(g, Face.TITLE, name, x + 34, y + 9, size, Theme.WHITE);
        Draw.text(g, Face.PIXEL, type == null ? space.equals("steelfront") ? "Steelfront" : space : type, x + 34, y + 21.6f, 6.2f, 0xFFC9C8D8);
        if (side != null) {
            Draw.right(g, Face.PIXEL, side, x + w - 10, y + 21.6f, 6.2f, Theme.WHITE);
        }
        float at = y + 33;
        if (!rows.isEmpty()) {
            Draw.rect(g, x + 8, at, w - 16, 0.8f, 0x30FFFFFF);
            at += 5.5f;
            for (Row row : rows) {
                Draw.text(g, Face.BOLD, row.name, x + 10, at, 6.8f, Theme.WHITE);
                Parts.bar(g, x + 74, at + 1.2f, 46, 3, row.value, 0xFF101116, Theme.GREEN);
                Draw.right(g, Face.PIXEL, row.text, x + w - 10, at + 0.4f, 6.4f, 0xFFD8D7E0);
                at += 12;
            }
        }
        if (!lines.isEmpty()) {
            Draw.rect(g, x + 8, at, w - 16, 0.8f, 0x30FFFFFF);
            at += 5.5f;
            for (int i = 0; i < lines.size(); i++) {
                Draw.text(g, Face.TEXT, lines.get(i), x + 10, at, 6.8f, tints.get(i));
                at += 9.2f;
            }
            at += 1.5f;
        }
        for (var part : extra) {
            g.flush();
            g.pose().pushPose();
            g.pose().translate(x + 10, at + 3, 0);
            part.renderText(mc.font, 0, 0, g.pose().last().pose(), g.bufferSource());
            g.flush();
            part.renderImage(mc.font, 0, 0, g);
            g.pose().popPose();
            at += part.getHeight() + 7;
        }
        g.flush();
        g.pose().popPose();
        Draw.scale = before;
    }

    private static int tint(Component line) {
        Integer colour = line.<Integer>visit((style, text) -> text.isBlank() || style.getColor() == null ? java.util.Optional.empty() : java.util.Optional.of(style.getColor().getValue()), net.minecraft.network.chat.Style.EMPTY).orElse(null);
        return colour == null || colour == 0xAAAAAA || colour == 0x555555 ? 0xFFB9B8C4 : Draw.mix(0xFF000000 | colour, 0xFFFFFFFF, 0.3f);
    }

    private static String number(double value) {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    private static boolean stats(ItemStack stack, List<Row> rows) {
        if (stack.isEdible()) {
            var food = stack.getItem().getFoodProperties(stack, Minecraft.getInstance().player);
            if (food != null) {
                float fill = food.getNutrition() * food.getSaturationModifier() * 2;
                rows.add(new Row("Hunger", food.getNutrition() / 10f, number(food.getNutrition() / 2.0) + " of 10"));
                rows.add(new Row("Saturation", fill / 15, number(fill)));
                if (stack.getTag() != null && stack.getTag().contains("BestBefore") && Minecraft.getInstance().level != null) {
                    long left = stack.getTag().getInt("BestBefore") - Minecraft.getInstance().level.getGameTime() / 24000 + 1;
                    rows.add(new Row("Fresh for", Math.max(0, Math.min(1, left / 4f)), left <= 0 ? "Spoiled" : left == 1 ? "1 day" : left + " days"));
                }
            }
            return false;
        }
        if (stack.hasTag() && stack.getTag().contains("AttributeModifiers")) {
            return false;
        }
        if (stack.getItem() instanceof net.minecraft.world.item.ArmorItem armour) {
            rows.add(new Row("Armour", armour.getDefense() / 8f, number(armour.getDefense())));
            if (armour.getToughness() > 0) {
                rows.add(new Row("Toughness", armour.getToughness() / 3, number(armour.getToughness())));
            }
            float steady = armour.getMaterial().getKnockbackResistance();
            if (steady > 0) {
                rows.add(new Row("Knockback res.", steady * 2.5f, Math.round(steady * 100) + "%"));
            }
            return true;
        }
        var held = stack.getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        var hit = held.get(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        var pace = held.get(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
        if (hit.isEmpty() || pace.isEmpty() || held.size() != 2) {
            return false;
        }
        double damage = 1 + hit.iterator().next().getAmount() + net.minecraft.world.item.enchantment.EnchantmentHelper.getDamageBonus(stack, net.minecraft.world.entity.MobType.UNDEFINED);
        double speed = 4 + pace.iterator().next().getAmount();
        rows.add(new Row("Damage", (float) damage / 12, number(damage)));
        rows.add(new Row("Speed", (float) speed / 4, number(speed)));
        return true;
    }

    private static String kind(ItemStack stack) {
        var item = stack.getItem();
        return stack.isEdible() ? "Food"
                : item instanceof net.minecraft.world.item.ArmorItem || item instanceof net.minecraft.world.item.ShieldItem ? "Armour"
                : item instanceof net.minecraft.world.item.SwordItem || item instanceof net.minecraft.world.item.ProjectileWeaponItem || item instanceof net.minecraft.world.item.TridentItem ? "Weapon"
                : item instanceof net.minecraft.world.item.PotionItem ? "Potion"
                : item instanceof net.minecraft.world.item.EnchantedBookItem ? "Enchanted book"
                : item instanceof net.minecraft.world.item.BlockItem ? "Block"
                : stack.isDamageableItem() ? "Tool" : "Item";
    }
}
