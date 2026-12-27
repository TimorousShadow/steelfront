package dev.timorousshadow.steelfront.scout;

import dev.timorousshadow.steelfront.Content;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class DroneEntity extends Entity {
    public static final int WATCH = 900, REACH = 48, HIGH = 26;
    public UUID owner;
    public Vec3 goal = Vec3.ZERO;
    private int watched;

    public DroneEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        xo = getX();
        yo = getY();
        zo = getZ();
        yRotO = getYRot();
        if (level().isClientSide) {
            return;
        }
        ServerLevel level = (ServerLevel) level();
        if (owner == null || tickCount > 2400) {
            if (owner != null) {
                Scouting.back(level.getServer(), owner);
            }
            discard();
            return;
        }
        ServerPlayer pilot = level.getServer().getPlayerList().getPlayer(owner);
        boolean home = watched >= WATCH;
        Vec3 to = home ? pilot != null && pilot.level() == level ? pilot.position().add(0, 2, 0) : null : goal.add(Math.cos(tickCount / 60.0) * 10, 0, Math.sin(tickCount / 60.0) * 10);
        if (to == null) {
            Scouting.back(level.getServer(), owner);
            discard();
            return;
        }
        double flat = Math.hypot(to.x - getX(), to.z - getZ());
        int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
        double high = home && flat < 12 ? to.y : ground + HIGH;
        Vec3 step = new Vec3(to.x - getX(), 0, to.z - getZ());
        step = step.lengthSqr() > 0.49 ? step.normalize().scale(0.7) : step;
        setPos(getX() + step.x, getY() + Math.max(-0.5, Math.min(0.5, high - getY())), getZ() + step.z);
        setYRot((float) Math.toDegrees(Math.atan2(-step.x, step.z)));
        if (tickCount % 8 == 0) {
            level.playSound(null, blockPosition(), SoundEvents.BEE_LOOP, SoundSource.NEUTRAL, 0.7f, 1.7f);
        }
        if (home && flat < 2 && Math.abs(to.y - getY()) < 3) {
            Scouting.back(level.getServer(), owner);
            discard();
        } else if (!home && flat < 24) {
            if (watched++ % 60 == 20) {
                Scouting.look(level, this);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && !isRemoved()) {
            level().playSound(null, blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 2, 0.8f);
            spawnAtLocation(new ItemStack(Content.item("electronics")));
            Scouting.lost(this, source.getEntity());
            discard();
        }
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        goal = new Vec3(tag.getDouble("GoalX"), tag.getDouble("GoalY"), tag.getDouble("GoalZ"));
        watched = tag.getInt("Watched");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        tag.putDouble("GoalX", goal.x);
        tag.putDouble("GoalY", goal.y);
        tag.putDouble("GoalZ", goal.z);
        tag.putInt("Watched", watched);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
