package dev.timorousshadow.steelfront.god;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class GodEntity extends Mob {
    private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(GodEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(GodEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHIELD = SynchedEntityData.defineId(GodEntity.class, EntityDataSerializers.BOOLEAN);
    public int since;
    public float walk, walkOld;

    public GodEntity(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        noCulling = true;
        setMaxUpStep(3);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1024).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FOLLOW_RANGE, 96);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(POSE, 0);
        entityData.define(PHASE, 1);
        entityData.define(SHIELD, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (POSE.equals(key)) {
            since = tickCount;
        }
    }

    public Pose pose() {
        return Pose.values()[entityData.get(POSE) & 255];
    }

    public void pose(Pose pose) {
        entityData.set(POSE, (entityData.get(POSE) + 256 & ~255) | pose.ordinal());
    }

    public int phase() {
        return entityData.get(PHASE);
    }

    public void phase(int phase) {
        entityData.set(PHASE, phase);
    }

    public boolean shield() {
        return entityData.get(SHIELD);
    }

    public void shield(boolean on) {
        entityData.set(SHIELD, on);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !level().isClientSide && God.hurt(this, source, amount);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            God.tick(this);
        }
        walkOld = walk;
        walk += (float) Math.sqrt((getX() - xo) * (getX() - xo) + (getZ() - zo) * (getZ() - zo));
    }
}
