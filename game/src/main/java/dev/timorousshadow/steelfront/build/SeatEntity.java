package dev.timorousshadow.steelfront.build;

import dev.timorousshadow.steelfront.Content;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class SeatEntity extends Entity {
    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static boolean sit(Level level, BlockPos pos, double high, float yaw, LivingEntity who) {
        if (who.isPassenger() || who.isShiftKeyDown() || !level.getEntitiesOfClass(SeatEntity.class, new AABB(pos)).isEmpty() || who.distanceToSqr(Vec3.atCenterOf(pos)) > 16) {
            return false;
        }
        SeatEntity seat = new SeatEntity(Content.SEAT.get(), level);
        seat.setPos(pos.getX() + 0.5, pos.getY() + high, pos.getZ() + 0.5);
        level.addFreshEntity(seat);
        who.setYRot(yaw);
        return who.startRiding(seat);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public void tick() {
        if (!level().isClientSide && (getPassengers().isEmpty() || !(level().getBlockState(blockPosition()).getBlock() instanceof SeatBlock))) {
            ejectPassengers();
            discard();
        }
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity who) {
        BlockPos pos = blockPosition();
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos side = pos.relative(d);
            Vec3 at = Vec3.atBottomCenterOf(side);
            if (level().getBlockState(side.below()).isFaceSturdy(level(), side.below(), net.minecraft.core.Direction.UP) && level().noCollision(who, who.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(at))) {
                return at;
            }
        }
        return new Vec3(getX(), pos.getY() + 1, getZ());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
