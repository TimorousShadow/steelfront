package dev.timorousshadow.steelfront.client;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.client.input.RefitKey;
import com.tacz.guns.inventory.tooltip.AmmoBoxTooltip;
import com.tacz.guns.inventory.tooltip.AmmoStorageTooltip;
import com.tacz.guns.inventory.tooltip.BlockItemTooltip;
import com.tacz.guns.util.AttachmentDataUtils;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class GunTips {
    private static final Map<ResourceLocation, List<String>> FITS = new HashMap<>();

    private GunTips() {
    }

    static String slot(AttachmentType type) {
        return switch (type) {
            case SCOPE -> "Sight";
            case MUZZLE -> "Muzzle";
            case STOCK -> "Stock";
            case GRIP -> "Grip";
            case LASER -> "Laser";
            case EXTENDED_MAG -> "Magazine";
            default -> "Gun";
        };
    }

    static String percent(double value) {
        return String.format(Locale.ROOT, value * 100 == Math.rint(value * 100) ? "%.0f%%" : "%.1f%%", value * 100);
    }

    static String number(double value) {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.format(Locale.ROOT, "%.1f", value);
    }

    static List<String> fits(ItemStack attachment, ResourceLocation id) {
        return FITS.computeIfAbsent(id, key -> {
            List<String> names = new ArrayList<>();
            TimelessAPI.getAllCommonGunIndex().forEach(entry -> {
                ItemStack gun = GunItemBuilder.create().setId(entry.getKey()).build();
                IGun item = IGun.getIGunOrNull(gun);
                if (item != null && item.allowAttachment(gun, attachment)) {
                    names.add(gun.getHoverName().getString());
                }
            });
            return names;
        });
    }

    static String[] fill(ItemStack stack, List<Tips.Row> rows, List<Component> lines) {
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun != null) {
            return gun(stack, gun, rows, lines);
        }
        IAttachment part = IAttachment.getIAttachmentOrNull(stack);
        if (part != null) {
            return part(stack, part, lines);
        }
        var image = stack.getTooltipImage().orElse(null);
        if (image instanceof AmmoBoxTooltip box) {
            lines.add(Component.literal(box.getAmmo().getHoverName().getString()));
            lines.add(Component.literal(box.getCount() + " rounds inside").withStyle(ChatFormatting.GREEN));
            return new String[]{"Ammo box", null};
        }
        if (image instanceof AmmoStorageTooltip crate) {
            crate.getEntries().forEach(e -> lines.add(Component.literal(e.count() + " " + e.getAmmoName().getString())));
            if (crate.getHidden() > 0) {
                lines.add(Component.literal("and " + crate.getHidden() + " more"));
            }
            return new String[]{"Ammo crate", null};
        }
        if (image instanceof BlockItemTooltip block) {
            TimelessAPI.getCommonBlockIndex(block.getBlockId()).map(i -> i.getPojo().getTooltip()).filter(I18n::exists).ifPresent(key -> lines.add(Component.translatable(key)));
            return new String[]{"Bench", null};
        }
        if (stack.getItem() instanceof com.tacz.guns.api.item.IAmmoBox) {
            return new String[]{"Ammo box, empty", null};
        }
        return new String[]{stack.getItem() instanceof IAmmo ? "Ammunition" : stack.getItem() instanceof net.minecraft.world.item.BlockItem ? "Block" : "Gun parts", null};
    }

    private static String[] gun(ItemStack stack, IGun gun, List<Tips.Row> rows, List<Component> lines) {
        var index = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElse(null);
        if (index == null) {
            return new String[]{"Gun", null};
        }
        var data = index.getGunData();
        double damage = AttachmentDataUtils.getDamageWithAttachment(stack, data);
        double pierce = Mth.clamp(AttachmentDataUtils.getArmorIgnoreWithAttachment(stack, data), 0, 1);
        double head = AttachmentDataUtils.getHeadshotMultiplier(stack, data);
        int pellets = data.getBulletData().getBulletAmount();
        int size = AttachmentDataUtils.getAmmoCountWithAttachment(stack, data);
        int chambered = gun.hasBulletInBarrel(stack) ? 1 : 0;
        rows.add(row("Damage", damage / 40, number(damage) + (pellets > 1 ? " all" : "")));
        rows.add(row("Fire rate", data.getRoundsPerMinute() / 1200.0, data.getRoundsPerMinute() + " rpm"));
        rows.add(row("Pierces armour", pierce, percent(pierce)));
        rows.add(row("Headshot", head / 4, "x" + number(head)));
        rows.add(row("Magazine", size / 100.0, size + " rounds"));
        rows.add(row("Weight", AttachmentDataUtils.getWightWithAttachment(stack, data) / 15, number(AttachmentDataUtils.getWightWithAttachment(stack, data)) + " kg"));
        var blast = data.getBulletData().getExplosionData();
        if (blast != null && (blast.isExplode() || AttachmentDataUtils.isExplodeEnabled(stack, data))) {
            lines.add(Component.literal("Explosive, " + number(blast.getDamage()) + " blast damage").withStyle(ChatFormatting.GOLD));
        }
        lines.add(Component.literal("Uses " + com.tacz.guns.api.item.builder.AmmoItemBuilder.create().setId(data.getAmmoId()).build().getHoverName().getString()));
        for (AttachmentType type : AttachmentType.values()) {
            ItemStack fitted = type == AttachmentType.NONE ? ItemStack.EMPTY : gun.getAttachment(stack, type);
            if (!fitted.isEmpty()) {
                lines.add(Component.literal(slot(type) + ": " + fitted.getHoverName().getString()).withStyle(ChatFormatting.GREEN));
            }
        }
        lines.add(Component.literal("Press " + Theme.name(RefitKey.REFIT_KEY) + " to change attachments").withStyle(ChatFormatting.YELLOW));
        String kind = I18n.get("tacz.type." + index.getType() + ".name");
        return new String[]{kind, gun.useInventoryAmmo(stack) ? null : gun.getCurrentAmmoCount(stack) + chambered + " / " + size};
    }

    private static Tips.Row row(String name, double value, String text) {
        return new Tips.Row(name, (float) Mth.clamp(value, 0, 1), text);
    }

    private static String[] part(ItemStack stack, IAttachment part, List<Component> lines) {
        ResourceLocation id = part.getAttachmentId(stack);
        AttachmentType type = part.getType(stack);
        TimelessAPI.getClientAttachmentIndex(id).ifPresent(index -> {
            if (index.getTooltipKey() != null && I18n.exists(index.getTooltipKey())) {
                for (String line : I18n.get(index.getTooltipKey()).split("\n")) {
                    lines.add(Component.literal(line));
                }
            }
            if (type == AttachmentType.SCOPE && index.getZoom() != null) {
                List<String> zoom = new ArrayList<>();
                for (float z : index.getZoom()) {
                    zoom.add("x" + number(z));
                }
                lines.add(Component.literal("Zoom " + String.join(", ", zoom)).withStyle(ChatFormatting.GOLD));
            }
            if (index.hasRangefinder()) {
                lines.add(Component.translatable("tooltip.tacz.attachment.rangefinder").withStyle(ChatFormatting.AQUA));
            }
            if (index.hasImpactPrediction()) {
                lines.add(Component.translatable("tooltip.tacz.attachment.fire_control").withStyle(ChatFormatting.AQUA));
            }
            if (index.getThermalImagingTooltipKey() != null) {
                lines.add(Component.translatable(index.getThermalImagingTooltipKey()).withStyle(ChatFormatting.AQUA));
            }
            if (index.hasAmmoCounter()) {
                lines.add(Component.translatable("tooltip.tacz.attachment.ammo_counter").withStyle(ChatFormatting.AQUA));
            }
            int level = index.getData().getExtendedMagLevel();
            if (type == AttachmentType.EXTENDED_MAG && level > 0) {
                lines.add(Component.literal("Bigger magazine, level " + level).withStyle(ChatFormatting.GREEN));
            }
            index.getData().getModifier().values().forEach(value -> value.getComponents().forEach(c -> lines.add(effect((Component) c))));
        });
        List<String> guns = fits(stack, id);
        lines.add(Component.literal(Screen.hasShiftDown() ? "Fits " + String.join(", ", guns) : "Fits " + guns.size() + (guns.size() == 1 ? " gun" : " guns") + ", hold Shift to list them").withStyle(ChatFormatting.YELLOW));
        return new String[]{slot(type), null};
    }

    private static Component effect(Component line) {
        String text = line.getString().replace("ADS Time", "Aim time");
        if (text.contains("Inaccuracy")) {
            var colour = line.getStyle().getColor();
            boolean better = colour != null && colour.getValue() == ChatFormatting.GREEN.getColor();
            String when = text.contains("Aim") ? "aiming" : text.contains("Sneak") ? "crouching" : text.contains("Lie") ? "crawling" : "firing from the hip";
            text = (better ? "More" : "Less") + " accurate " + when;
        }
        return Component.literal(text).withStyle(line.getStyle());
    }
}
