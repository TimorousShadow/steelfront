package dev.timorousshadow.steelfront.ballistics;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.net.HitReportPacket;
import dev.timorousshadow.steelfront.vehicle.Blast;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.network.NetworkHooks;

public class RoundEntity extends Projectile implements IEntityAdditionalSpawnData {
    private String roundId = "ball_556";
    private int source = -1;
    private double travelled;
    private float energy = 1;
    private int bounces;

    public RoundEntity(EntityType<? extends RoundEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static RoundEntity launch(Level level, String id, Vec3 from, Vec3 direction, LivingEntity shooter, Entity source) {
        return null;
    }

    public Specs.Round round() {
        return Specs.ROUNDS.get(roundId);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 from = position();
        Vec3 motion = getDeltaMovement();
        Vec3 to = from.add(motion);
        if (level().isClientSide) {
            if (round().trail) {
                for (int i = 0; i < 5; i++) {
                    FxPacket.play(level(), FxPacket.Kind.TRAIL, from.lerp(to, i / 5.0), motion.normalize(), 1);
                }
            } else if (round().calibre > 40) {
                for (int i = 0; i < 3; i++) {
                    FxPacket.play(level(), FxPacket.Kind.BOMB_TRAIL, from.lerp(to, i / 3.0), Vec3.ZERO, 1);
                }
            }
            whizz(from, to);
            setPos(to);
            setDeltaMovement(motion.add(0, -round().gravity, 0));
            return;
        }
        BlockHitResult block = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 end = block.getType() == HitResult.Type.MISS ? to : block.getLocation();
        Vec3 dir = motion.normalize();
        VehicleEntity vehicle = null;
        Armor.Result struck = null;
        for (VehicleEntity candidate : level().getEntitiesOfClass(VehicleEntity.class, new AABB(from, end).inflate(5), v -> v.getId() != source || bounces > 0)) {
            float pen = round().penetrationAt(travelled) * energy;
            Armor.Result result = Armor.trace(candidate.spec, candidate.frame(1), from, dir, from.distanceTo(end), round(), pen);
            if (result.outcome() != Armor.Outcome.MISS && (struck == null || result.distance() < struck.distance())) {
                struck = result;
                vehicle = candidate;
            }
        }
        if (struck != null) {
            end = from.add(dir.scale(struck.distance()));
        }
        EntityHitResult living = ProjectileUtil.getEntityHitResult(level(), this, from, end, new AABB(from, end).inflate(1), this::canHitEntity, 0.1f);
        String label = living != null ? "Hit " + living.getEntity().getName().getString() : vehicle != null ? String.format("%s %s, %.0f mm against %.0f mm", struck.outcome().name().toLowerCase(java.util.Locale.ROOT), struck.zone(), struck.penetration(), struck.effective()) : block.getType() != HitResult.Type.MISS ? String.format("Ground, %.0f m", travelled + from.distanceTo(end)) : "";
        dev.timorousshadow.steelfront.panel.DevServer.trace(this, from, living != null ? living.getLocation() : end, 0, label);
        if (living != null) {
            strikeLiving(living.getEntity(), living.getLocation());
        } else if (vehicle != null) {
            strikeVehicle(vehicle, struck, end, dir);
        } else if (block.getType() != HitResult.Type.MISS) {
            strikeBlock(block);
        } else {
            travelled += motion.length();
            setPos(to);
            setDeltaMovement(motion.add(0, -round().gravity, 0));
            if (tickCount > 120 || getY() < level().getMinBuildHeight() - 16) {
                discard();
            }
        }
    }

    private void whizz(Vec3 from, Vec3 to) {
        for (net.minecraft.world.entity.player.Player player : level().players()) {
            Vec3 line = to.subtract(from);
            double t = player.getEyePosition().subtract(from).dot(line) / line.lengthSqr();
            if (tickCount > 1 && t > 0 && t < 1) {
                Vec3 near = from.add(line.scale(t));
                if (near.distanceToSqr(player.getEyePosition()) < 20) {
                    level().playLocalSound(near.x, near.y, near.z, Content.sound("crack"), SoundSource.PLAYERS, 1.4f, 0.85f + random.nextFloat() * 0.3f, false);
                }
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return !(entity instanceof VehicleEntity) && !(entity.getVehicle() instanceof VehicleEntity) && !(entity instanceof RoundEntity) && entity != getOwner() && super.canHitEntity(entity);
    }

    private void strikeLiving(Entity entity, Vec3 at) {
    }

    private void strikeVehicle(VehicleEntity vehicle, Armor.Result result, Vec3 at, Vec3 dir) {
    }

    private void strikeBlock(BlockHitResult hit) {
    }

    private void detonate(Vec3 at) {
    }

    private void sound(SoundEvent event, Vec3 at, float volume) {
        level().playSound(null, at.x, at.y, at.z, event, SoundSource.PLAYERS, volume, 0.9f + random.nextFloat() * 0.2f);
    }

    private void report(HitReportPacket packet) {
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        discard();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buf) {
        buf.writeUtf(roundId);
        Vec3 v = getDeltaMovement();
        buf.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
    }

    @Override
    public void readSpawnData(FriendlyByteBuf buf) {
        roundId = buf.readUtf();
        setDeltaMovement(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }
}
