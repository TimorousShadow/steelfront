package dev.timorousshadow.steelfront.relic;

import dev.timorousshadow.steelfront.Content;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class RelicEntity extends Entity {
    public enum Kind { HAMMER, REST, SPEAR, LIGHT, TIDE, HOLE, METEOR, PORTAL }

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(RelicEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(RelicEntity.class, EntityDataSerializers.FLOAT);
    public UUID owner;
    public Vec3 from = Vec3.ZERO, to = Vec3.ZERO, way = Vec3.ZERO;
    public ServerLevel there;
    public boolean back;
    public int life;
    public final Set<Integer> hit = new HashSet<>();

    public RelicEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setNoGravity(true);
    }

    public static RelicEntity spawn(ServerPlayer owner, ServerLevel level, Kind kind, Vec3 at, float yaw, float pitch, float size) {
        return null;
    }

    public Kind kind() {
        return Kind.values()[entityData.get(KIND)];
    }

    public void kind(Kind kind) {
        entityData.set(KIND, kind.ordinal());
    }

    public float size() {
        return entityData.get(SIZE);
    }

    public void size(float size) {
        entityData.set(SIZE, size);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, 0);
        entityData.define(SIZE, 1f);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            life++;
            Relics.tick(this);
        }
    }

    @Override
    public boolean isPickable() {
        return kind() == Kind.REST;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p && hand == InteractionHand.MAIN_HAND) {
            Relics.lift(p, this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256 * 256;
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
