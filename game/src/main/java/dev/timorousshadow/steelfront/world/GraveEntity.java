package dev.timorousshadow.steelfront.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class GraveEntity extends Entity {
    private static final EntityDataAccessor<String> WHO = SynchedEntityData.defineId(GraveEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> LEFT = SynchedEntityData.defineId(GraveEntity.class, EntityDataSerializers.INT);
    public UUID grave;

    public GraveEntity(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(WHO, "");
        entityData.define(LEFT, 30);
    }

    public void show(String who, int minutes) {
        entityData.set(WHO, who);
        entityData.set(LEFT, minutes);
    }

    public String who() {
        return entityData.get(WHO);
    }

    public int minutes() {
        return entityData.get(LEFT);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p && grave != null) {
            Graves.open(p, grave);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean ignoreExplosion() {
        return true;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
