package dev.timorousshadow.steelfront.launch;

import dev.timorousshadow.steelfront.net.FxPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class MissileEntity extends Entity {
    private static final EntityDataAccessor<String> MESH = SynchedEntityData.defineId(MissileEntity.class, EntityDataSerializers.STRING);
    private Vec3 trail;

    public MissileEntity(EntityType<? extends MissileEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public String mesh() {
        return entityData.get(MESH);
    }

    public void mesh(String id) {
        entityData.set(MESH, id);
    }

    public void face(Vec3 dir) {
        setYRot((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
        setXRot((float) -Math.toDegrees(Math.atan2(dir.y, dir.horizontalDistance())));
    }

    @Override
    public void tick() {
        if (!level().isClientSide) {
            if (tickCount++ > 200) {
                discard();
            }
            return;
        }
        Vec3 now = position();
        if (trail != null && trail.distanceToSqr(now) > 0.01) {
            Vec3 back = trail.subtract(now);
            int puffs = Mth.clamp((int) (back.length() / 1.1), 1, 6);
            for (int i = 0; i < puffs; i++) {
                FxPacket.play(level(), FxPacket.Kind.ROCKET, now.add(back.scale((i + 0.5) / puffs)), back.normalize(), 0.4f);
            }
        }
        trail = now;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 512 * 512;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(MESH, "pac3_missile");
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
