package dev.timorousshadow.steelfront.world;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

public class RotorEntity extends Entity {
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(RotorEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TURN = SynchedEntityData.defineId(RotorEntity.class, EntityDataSerializers.FLOAT);

    public RotorEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
    }

    public void set(float radius, float turn) {
        entityData.set(RADIUS, radius);
        entityData.set(TURN, turn);
    }

    public float radius() {
        return entityData.get(RADIUS);
    }

    public float turn() {
        return entityData.get(TURN);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(RADIUS, 4f);
        entityData.define(TURN, 1f);
    }

    @Override
    public void tick() {
        if (level().isClientSide && random.nextInt(3) == 0) {
            double a = random.nextDouble() * Math.PI * 2;
            double r = Math.sqrt(random.nextDouble()) * radius();
            level().addParticle(ParticleTypes.CLOUD, true, getX() + Math.cos(a) * r, getY() - 5, getZ() + Math.sin(a) * r, 0, -0.9, 0);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        set(tag.getFloat("Radius"), tag.getFloat("Turn"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Radius", radius());
        tag.putFloat("Turn", turn());
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(radius());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 300 * 300;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
