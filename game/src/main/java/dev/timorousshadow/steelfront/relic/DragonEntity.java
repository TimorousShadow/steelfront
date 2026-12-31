package dev.timorousshadow.steelfront.relic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class DragonEntity extends Mob {
    public UUID owner;
    public float flap, flapOld;

    public DragonEntity(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noCulling = true;
        setMaxUpStep(1.5f);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 200).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity rider) {
        return getPassengers().size() < 3;
    }

    @Override
    public double getPassengersRidingOffset() {
        return 2.05;
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        int seat = getPassengers().indexOf(rider);
        Vec3 back = Vec3.directionFromRotation(0, yBodyRot).scale(0.9 - seat * 1.1);
        move.accept(rider, getX() + back.x, getY() + getPassengersRidingOffset() + rider.getMyRidingOffset(), getZ() + back.z);
    }

    @Override
    public void travel(Vec3 input) {
        LivingEntity rider = getControllingPassenger();
        if (rider == null) {
            Vec3 now = getDeltaMovement().scale(0.8);
            setDeltaMovement(now.x, onGround() ? 0 : -0.12, now.z);
            move(MoverType.SELF, getDeltaMovement());
            return;
        }
        setRot(rider.getYRot(), rider.getXRot() * 0.5f);
        yBodyRot = yHeadRot = getYRot();
        Vec3 want = rider.getLookAngle().scale(rider.zza > 0 ? 1.15 : rider.zza < 0 ? -0.35 : 0);
        if (isControlledByLocalInstance()) {
            setDeltaMovement(getDeltaMovement().lerp(want, 0.09));
            move(MoverType.SELF, getDeltaMovement());
        }
        calculateEntityAnimation(false);
    }

    @Override
    public void tick() {
        super.tick();
        flapOld = flap;
        double speed = Math.sqrt(distanceToSqr(xo, yo, zo));
        flap += onGround() && speed < 0.05 ? 0.03f : speed > 0.8 && getY() < yo ? 0.05f : 0.24f;
        fallDistance = 0;
        if (!level().isClientSide) {
            Relics.tick(this);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p && hand == InteractionHand.MAIN_HAND) {
            Relics.mount(p, this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL) && super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float far, float scale, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256 * 256;
    }
}
