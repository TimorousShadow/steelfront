package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.item.GunItem;
import dev.timorousshadow.steelfront.net.GunPacket;
import dev.timorousshadow.steelfront.net.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public final class GunControl {
    private static float aim, aimO, kick, kickO, sprint, sprintO, bloom;
    private static float recoilUp, recoilSide;
    private static double cooldown;
    private static int burst;
    private static boolean held;

    private GunControl() {
    }

    public static float aim(float partial) {
        float t = Mth.lerp(partial, aimO, aim);
        return t * t * (3 - 2 * t);
    }

    public static float kick(float partial) {
        return Mth.lerp(partial, kickO, kick);
    }

    public static float sprint(float partial) {
        float t = Mth.lerp(partial, sprintO, sprint);
        return t * t * (3 - 2 * t);
    }

    public static float bloom() {
        return bloom;
    }

    public static float reload(ItemStack stack, GunItem gun, float partial) {
        int left = GunItem.reloading(stack);
        return left == 0 ? 0 : Mth.clamp((gun.spec.reload - left + partial) / gun.spec.reload, 0.001f, 1);
    }

    public static void tick(Minecraft mc, LocalPlayer player) {
        aimO = aim;
        kickO = kick;
        sprintO = sprint;
        kick *= 0.45f;
        bloom *= 0.82f;
        cooldown = Math.max(0, cooldown - 1);
        ItemStack stack = player.getMainHandItem();
        boolean active = stack.getItem() instanceof GunItem && mc.screen == null && !player.isPassenger();
        boolean reloading = active && GunItem.reloading(stack) > 0;
        boolean aiming = active && !reloading && mc.options.keyUse.isDown();
        aim = Mth.clamp(aim + (aiming ? 0.24f : -0.28f), 0, 1);
        if (aiming) {
            player.setSprinting(false);
        }
        sprint = Mth.clamp(sprint + (active && player.isSprinting() ? 0.2f : -0.3f), 0, 1);
        float up = recoilUp * 0.55f;
        float side = recoilSide * 0.55f;
        recoilUp -= up;
        recoilSide -= side;
        if (Math.abs(up) > 0.001f) {
            player.setXRot(Mth.clamp(player.getXRot() - up, -90, 90));
            player.setYRot(player.getYRot() + side);
        }
        if (!active) {
            held = false;
            burst = 0;
            return;
        }
        GunItem gun = (GunItem) stack.getItem();
        boolean down = mc.options.keyAttack.isDown();
        String mode = gun.mode(stack);
        if (down && !held) {
            burst = mode.equals("BURST") ? 3 : 1;
            if (GunItem.ammo(stack) == 0 && !reloading) {
                Net.toServer(new GunPacket(gun.reserve(player) > 0 || player.getAbilities().instabuild ? GunPacket.Kind.RELOAD : GunPacket.Kind.FIRE, false));
                burst = 0;
            }
        }
        held = down;
        boolean wants = mode.equals("AUTO") ? down : burst > 0;
        while (wants && cooldown < 1 && !reloading && GunItem.ammo(stack) > 0 && sprint < 0.4f) {
            Net.toServer(new GunPacket(GunPacket.Kind.FIRE, aim > 0.7f));
            cooldown += gun.interval();
            burst--;
            kick = 1;
            bloom = Math.min(1, bloom + 0.35f);
            float control = (aim > 0.7f ? 0.75f : 1) * (player.isCrouching() ? 0.7f : 1);
            recoilUp += gun.spec.recoilUp * control;
            recoilSide += (player.getRandom().nextFloat() * 2 - 0.8f) * gun.spec.recoilSide * control;
            wants = mode.equals("AUTO") || burst > 0;
        }
    }
}
