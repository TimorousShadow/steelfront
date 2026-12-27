package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gameplay.ClientAmmoCount;
import com.tacz.guns.client.input.InteractKey;
import com.tacz.guns.client.input.MeleeKey;
import com.tacz.guns.util.AttachmentDataUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.ModList;
import org.lwjgl.glfw.GLFW;

public class GunKeys {
    private static final boolean LOADED = ModList.get().isLoaded("tacz");

    private static boolean settled;

    private GunKeys() {
    }

    public static void settle() {
        if (!LOADED || settled) {
            return;
        }
        settled = true;
        GunHud.quiet();
        Inner.unbind();
        shaders();
        if (Settings.get().gunKeys) {
            return;
        }
        Settings.get().gunKeys = true;
        Settings.save();
        Inner.settle();
    }

    private static void shaders() {
        if (Settings.get().shaderKeys) {
            return;
        }
        Settings.get().shaderKeys = true;
        Settings.save();
        for (KeyMapping key : Minecraft.getInstance().options.keyMappings) {
            if (key.getName().startsWith("iris.keybind.") && key.isDefault()) {
                key.setKey(InputConstants.UNKNOWN);
            }
        }
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
    }

    public static void start() {
        if (LOADED) {
            GunHud.start();
        }
    }

    public static void draw(net.minecraft.client.gui.GuiGraphics g, net.minecraft.client.player.LocalPlayer player, float partial, float w, float h) {
        if (LOADED) {
            GunHud.draw(g, player, partial, w, h);
        }
    }

    public static void demo(boolean kill) {
        GunHud.struck(true);
        if (kill) {
            GunHud.felled(false);
            GunHud.felled(false);
        }
    }

    public static boolean refitting(net.minecraft.client.gui.screens.Screen screen) {
        return LOADED && Inner.refitting(screen);
    }

    public static net.minecraft.client.gui.screens.Screen replace(net.minecraft.client.gui.screens.Screen next) {
        return LOADED ? Inner.replace(next) : next;
    }

    public static boolean gun(net.minecraft.world.item.ItemStack stack) {
        return LOADED && Inner.gun(stack);
    }

    public static String[] tip(net.minecraft.world.item.ItemStack stack, java.util.List<Tips.Row> rows, java.util.List<net.minecraft.network.chat.Component> lines) {
        return GunTips.fill(stack, rows, lines);
    }

    public static boolean holding() {
        return LOADED && Inner.holding();
    }

    public static Hud.Rounds rounds(net.minecraft.client.player.LocalPlayer player) {
        return Inner.rounds(player);
    }

    public static boolean melee(KeyMapping key) {
        return holding() && Inner.melee(key);
    }

    private static class Inner {
        private static long longest;

        static void settle() {
            if (InteractKey.INTERACT_KEY.isDefault()) {
                InteractKey.INTERACT_KEY.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_I));
                KeyMapping.resetMapping();
                Minecraft.getInstance().options.save();
            }
        }

        static void unbind() {
            var config = com.tacz.guns.client.input.ConfigKey.OPEN_CONFIG_KEY;
            if (config.isDefault()) {
                config.setKeyModifierAndCode(net.minecraftforge.client.settings.KeyModifier.NONE, InputConstants.UNKNOWN);
                KeyMapping.resetMapping();
                Minecraft.getInstance().options.save();
            }
        }

        static boolean gun(net.minecraft.world.item.ItemStack stack) {
            return stack.getItem() instanceof IGun;
        }

        static boolean refitting(net.minecraft.client.gui.screens.Screen screen) {
            return screen instanceof com.tacz.guns.client.gui.GunRefitScreen;
        }

        static net.minecraft.client.gui.screens.Screen replace(net.minecraft.client.gui.screens.Screen next) {
            var player = Minecraft.getInstance().player;
            if (next.getClass() == com.tacz.guns.client.gui.GunRefitScreen.class) {
                return new RefitScreen();
            }
            if (next.getClass() == com.tacz.guns.client.gui.GunSmithTableScreen.class) {
                return new BenchScreen((com.tacz.guns.inventory.GunSmithTableMenu) ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) next).getMenu(), next.getTitle());
            }
            if (next.getClass() == com.tacz.guns.client.gui.AmmoStorageScreen.class) {
                return new AmmoCrateScreen((com.tacz.guns.inventory.AmmoStorageMenu) ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) next).getMenu(), player.getInventory(), next.getTitle());
            }
            return next;
        }

        static boolean holding() {
            var player = Minecraft.getInstance().player;
            return player != null && IGun.mainHandHoldGun(player);
        }

        static Hud.Rounds rounds(net.minecraft.client.player.LocalPlayer player) {
            var stack = player.getMainHandItem();
            IGun gun = IGun.getIGunOrNull(stack);
            var index = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElse(null);
            if (index == null) {
                return null;
            }
            var data = index.getGunData();
            var state = IGunOperator.fromLivingEntity(player).getSynReloadState();
            long left = state.getStateType().isReloading() ? state.getCountDown() : 0;
            longest = left <= 0 ? 0 : Math.max(longest, left);
            float reload = left <= 0 ? 0 : Math.max(0.01f, 1 - (float) left / longest);
            int spare = gun.useInventoryAmmo(stack) ? 0 : ClientAmmoCount.getCached(player, stack, gun);
            int ammo = gun.useInventoryAmmo(stack) ? ClientAmmoCount.getCached(player, stack, gun) : gun.getCurrentAmmoCount(stack);
            return new Hud.Rounds(stack.getHoverName().getString(), ammo + (gun.hasBulletInBarrel(stack) ? 1 : 0), AttachmentDataUtils.getAmmoCountWithAttachment(stack, data), reload, data.getFireModeSet().stream().map(Enum::name).toList(), gun.getFireMode(stack).name(), spare);
        }

        static boolean melee(KeyMapping key) {
            return key.same(MeleeKey.MELEE_KEY);
        }
    }
}
