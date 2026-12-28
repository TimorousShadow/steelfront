package dev.timorousshadow.steelfront.world;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.net.DeskPackets;
import dev.timorousshadow.steelfront.net.Net;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class NpcEntity extends Mob {
    public static class Option {
        public String text, run;
    }

    public static class Role {
        public String name, title, skin;
        public int colour;
        public List<String> lines;
        public List<Option> options;
    }

    public static final Map<String, Role> ROLES = Specs.read("npcs.json", new TypeToken<LinkedHashMap<String, Role>>() {}.getType());
    private static final EntityDataAccessor<String> ROLE = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> REST = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.FLOAT);

    public NpcEntity(EntityType<? extends NpcEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setInvulnerable(true);
        setNoAi(true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ROLE, "guide");
        entityData.define(REST, 0f);
    }

    public void place(String role, float yaw) {
        entityData.set(ROLE, role);
        entityData.set(REST, yaw);
        face(yaw);
    }

    private void face(float yaw) {
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
        yBodyRotO = yHeadRotO = yRotO = yaw;
    }

    public String id() {
        return entityData.get(ROLE);
    }

    public Role role() {
        return ROLES.getOrDefault(id(), ROLES.get("guide"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Role", id());
        tag.putFloat("Rest", entityData.get(REST));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        place(tag.getString("Role"), tag.getFloat("Rest"));
        setNoAi(true);
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(Vec3.ZERO);
        if (!level().isClientSide && id().equals("inspector") && tickCount > 2400) {
            discard();
            return;
        }
        if (level().isClientSide) {
            float rest = entityData.get(REST);
            Player near = level().getNearestPlayer(this, 7);
            float yaw = rest;
            float pitch = 0;
            if (near != null) {
                Vec3 d = near.getEyePosition().subtract(getEyePosition());
                yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
                pitch = (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
                float turn = net.minecraft.util.Mth.wrapDegrees(yaw - rest);
                yaw = Math.abs(turn) > 100 ? rest : rest + net.minecraft.util.Mth.clamp(turn, -70, 70);
            }
            yHeadRot = net.minecraft.util.Mth.approachDegrees(yHeadRot, yaw, 9);
            setXRot(net.minecraft.util.Mth.approachDegrees(getXRot(), pitch, 6));
            yBodyRot = rest;
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer server) {
            Net.toPlayer(server, new DeskPackets.View("npc", id(), "", true, String.valueOf(getId())));
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity other) {
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
