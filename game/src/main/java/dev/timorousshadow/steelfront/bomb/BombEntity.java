package dev.timorousshadow.steelfront.bomb;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.nuclear.Nuke;
import dev.timorousshadow.steelfront.vehicle.Blast;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class BombEntity extends Entity {
    private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(BombEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> FUSE = SynchedEntityData.defineId(BombEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FALLING = SynchedEntityData.defineId(BombEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SMOKING = SynchedEntityData.defineId(BombEntity.class, EntityDataSerializers.BOOLEAN);
    private UUID owner;
    private int source = -1;
    private boolean checked;
    private boolean doomed;
    private int smoke;
    public float tumble, tumbleO;

    public BombEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, "grenade_frag");
        entityData.define(FUSE, 100);
        entityData.define(FALLING, false);
        entityData.define(SMOKING, false);
    }

    public static BombEntity create(Level level, String id, Vec3 at, Vec3 velocity, LivingEntity owner) {
        BombEntity bomb = new BombEntity(Content.BOMB.get(), level);
        bomb.entityData.set(KIND, id);
        bomb.entityData.set(FUSE, Specs.BOMBS.get(id).fuse);
        bomb.owner = owner == null ? null : owner.getUUID();
        bomb.setPos(at);
        bomb.setDeltaMovement(velocity);
        bomb.face();
        bomb.yRotO = bomb.getYRot();
        bomb.xRotO = bomb.getXRot();
        level.addFreshEntity(bomb);
        return bomb;
    }

    public static BombEntity drop(Level level, String id, Vec3 at, Vec3 velocity, LivingEntity owner, Entity from) {
        BombEntity bomb = create(level, id, at, velocity, owner);
        bomb.entityData.set(FALLING, true);
        bomb.source = from == null ? -1 : from.getId();
        if (Specs.BOMBS.get(id).cluster > 0 || !id.equals("bomblet")) {
            level.playSound(null, bomb, Content.sound("bomb_fall"), SoundSource.PLAYERS, 3, 1);
        }
        return bomb;
    }

    public BombEntity checked() {
        checked = true;
        return this;
    }

    public Specs.Bomb spec() {
        return Specs.BOMBS.getOrDefault(entityData.get(KIND), Specs.BOMBS.get("grenade_frag"));
    }

    public String id() {
        return entityData.get(KIND);
    }

    public int fuse() {
        return entityData.get(FUSE);
    }

    public boolean falling() {
        return entityData.get(FALLING);
    }

    private LivingEntity owner() {
        return owner != null && level() instanceof ServerLevel server && server.getEntity(owner) instanceof LivingEntity living ? living : null;
    }

    private void face() {
        Vec3 v = getDeltaMovement();
        if (v.lengthSqr() > 1e-4) {
            yRotO = getYRot();
            xRotO = getXRot();
            setYRot((float) Math.toDegrees(Math.atan2(-v.x, v.z)));
            setXRot((float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
        }
    }

    @Override
    public void tick() {
        super.tick();
        Specs.Bomb spec = spec();
        tumbleO = tumble;
        if (level().isClientSide) {
            if (spec.kind.equals("THROW") && position().distanceToSqr(xo, yo, zo) > 0.002) {
                tumble += 28;
            }
            if (entityData.get(SMOKING) && tickCount % 2 == 0) {
                FxPacket.play(level(), FxPacket.Kind.SMOKE_SCREEN, position(), Vec3.ZERO, 1);
            }
            if (falling()) {
                FxPacket.play(level(), FxPacket.Kind.BOMB_TRAIL, position(), Vec3.ZERO, 1);
            }
            return;
        }
        if (smoke > 0) {
            if (--smoke == 0) {
                discard();
            }
            return;
        }
        if (falling()) {
            fall(spec);
        } else {
            rest(spec);
        }
        if (getY() < level().getMinBuildHeight() - 16) {
            discard();
        }
    }

    private void fall(Specs.Bomb spec) {
    }

    private void rest(Specs.Bomb spec) {
    }

    private void sound(String id, float volume, float pitch) {
        level().playSound(null, getX(), getY(), getZ(), Content.sound(id), SoundSource.PLAYERS, volume, pitch);
    }

    private void burst() {
        FxPacket.play(level(), FxPacket.Kind.EXPLOSION, position(), Vec3.ZERO, 7);
        discard();
    }

    public void detonate() {
    }

    private void napalm(Vec3 at, Vec3 v, Specs.Bomb spec) {
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player.getItemInHand(hand).is(Content.item("wrench")) && !falling() && !entityData.get(SMOKING)) {
            if (!level().isClientSide) {
                spawnAtLocation(new ItemStack(Content.item(id())));
                player.displayClientMessage(Component.translatable("steelfront.bomb.safe"), true);
                sound("release", 1, 1.2f);
                discard();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource damage, float amount) {
        if (!level().isClientSide && !isRemoved() && damage.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) && amount > 6 && !falling() && spec().nuclear == 0) {
            entityData.set(FUSE, Math.min(fuse(), 3 + random.nextInt(6)));
            if (spec().kind.equals("MINE")) {
                detonate();
            }
        }
        return false;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved() && !falling();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 200 * 200;
    }

    @Override
    public Component getTypeName() {
        return Component.literal(spec().name);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(KIND, tag.getString("Kind"));
        entityData.set(FUSE, tag.getInt("Fuse"));
        entityData.set(FALLING, tag.getBoolean("Falling"));
        smoke = tag.getInt("Smoke");
        entityData.set(SMOKING, smoke > 0);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("Kind", id());
        tag.putInt("Fuse", fuse());
        tag.putBoolean("Falling", falling());
        tag.putInt("Smoke", smoke);
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
