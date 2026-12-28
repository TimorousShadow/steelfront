package dev.timorousshadow.steelfront.robot;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ShootResult;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.util.AttachmentDataUtils;
import java.util.EnumSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Arms {
    private static final int LOAD = 50, REST = 9;
    private static final double FAR = 40;

    private Arms() {
    }

    private static boolean loaded(ItemStack gun) {
        return false;
    }

    private static ItemStack rounds(RobotEntity r, ItemStack gun) {
        return null;
    }

    static ItemStack best(RobotEntity r) {
        return null;
    }

    static boolean armed(RobotEntity r) {
        return false;
    }

    static void hold(RobotEntity r) {
    }

    private static boolean clear(RobotEntity r, LivingEntity target) {
        return false;
    }

    static class Shoot extends Goal {
        private final RobotEntity r;
        private int seen, rest;

        Shoot(RobotEntity r) {
            this.r = r;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return r.getTarget() != null && r.getTarget().isAlive() && armed(r);
        }

        @Override
        public void stop() {
            seen = 0;
            IGunOperator.fromLivingEntity(r).aim(false);
            r.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = r.getTarget();
            ItemStack gun = r.getMainHandItem();
            IGun kind = IGun.getIGunOrNull(gun);
            if (target == null || kind == null) {
                return;
            }
            r.getLookControl().setLookAt(target, 60, 60);
            double far = r.distanceTo(target);
            boolean see = far < FAR && r.getSensing().hasLineOfSight(target);
            seen = see ? seen + 1 : 0;
            if (!see || !clear(r, target)) {
                if (r.tickCount % 10 == 0) {
                    r.getNavigation().moveTo(target, 1.15);
                }
                return;
            }
            if (far < 5 && !(target instanceof ServerPlayer)) {
                if (r.tickCount % 10 == 0) {
                    Vec3 away = r.position().add(r.position().subtract(target.position()).normalize().scale(5));
                    r.getNavigation().moveTo(away.x, away.y, away.z, 1.1);
                }
            } else {
                r.getNavigation().stop();
            }
            IGunOperator gunner = IGunOperator.fromLivingEntity(r);
            if (!loaded(gun)) {
                reload(gun, kind);
                return;
            }
            gunner.aim(true);
            if (seen < 12 || --rest > 0) {
                return;
            }
            Vec3 way = target.getBoundingBox().getCenter().add(0, target.getBbHeight() * 0.2, 0).subtract(r.getEyePosition());
            float yaw = (float) Math.toDegrees(Mth.atan2(-way.x, way.z));
            float pitch = (float) -Math.toDegrees(Mth.atan2(way.y, way.horizontalDistance()));
            r.setYRot(yaw);
            r.yBodyRot = r.yHeadRot = yaw;
            r.setXRot(pitch);
            ShootResult result = gunner.shoot(() -> pitch, () -> yaw);
            r.shot = result.name();
            if (result == ShootResult.SUCCESS) {
                rest = REST;
            } else if (result == ShootResult.NEED_BOLT) {
                gunner.bolt();
            } else if (result == ShootResult.NOT_DRAW) {
                gunner.draw(r::getMainHandItem);
            }
        }

        private void reload(ItemStack gun, IGun kind) {
            if (r.loading++ < LOAD) {
                return;
            }
            r.loading = 0;
            var index = TimelessAPI.getCommonGunIndex(kind.getGunId(gun));
            ItemStack ammo = rounds(r, gun);
            if (index.isEmpty() || ammo.isEmpty()) {
                hold(r);
                return;
            }
            int most = AttachmentDataUtils.getAmmoCountWithAttachment(gun, index.get().getGunData());
            int put = 0;
            while (put < most && !ammo.isEmpty()) {
                int n = Math.min(most - put, ammo.getCount());
                ammo.shrink(n);
                put += n;
                ammo = rounds(r, gun);
            }
            kind.setCurrentAmmoCount(gun, put);
            r.bag.setChanged();
        }
    }
}
