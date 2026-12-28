package dev.timorousshadow.steelfront.robot;

import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

public class RobotEntity extends PathfinderMob {
    public enum Mode { WORK, FOLLOW, STAY }

    public static final int FULL = 3600, SLOTS = 18;
    private static final EntityDataAccessor<Integer> TRADE = SynchedEntityData.defineId(RobotEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LEVEL = SynchedEntityData.defineId(RobotEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> POWER = SynchedEntityData.defineId(RobotEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> STATUS = SynchedEntityData.defineId(RobotEntity.class, EntityDataSerializers.STRING);
    public UUID team, guide;
    public String leader = "";
    public int xp, skills, risk = 1;
    public boolean land;
    public Mode mode = Mode.WORK;
    public BlockPos home = BlockPos.ZERO, goal;
    public int radius = 12, wait, tried, owed, grown, back;
    public long last;
    public final java.util.Map<String, Integer> gains = new java.util.HashMap<>();
    public int loading;
    final java.util.Map<Long, Integer> avoid = new java.util.HashMap<>();
    final java.util.Map<UUID, Integer> shun = new java.util.HashMap<>();
    final java.util.List<BlockPos> veins = new java.util.ArrayList<>();
    double nearest = Double.MAX_VALUE;
    int stuck, asked, errands, binned, lost, idle, chase, corner, leg = -1;
    public int scan;
    public int far;
    boolean storing, resting;
    BlockPos fetch, dug, bin;
    public BlockPos trek;
    UUID mate, called;
    net.minecraft.world.item.Item carry = net.minecraft.world.item.Items.AIR;
    public String shot = "";
    final java.util.Map<Long, Integer> opened = new java.util.HashMap<>();
    public final SimpleContainer bag = new SimpleContainer(SLOTS);

    public RobotEntity(EntityType<? extends RobotEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setMaxUpStep(1);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            setDropChance(slot, 0);
        }
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.FOLLOW_RANGE, 48)
            .add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Arms.Shoot(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6));
    }

    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        return new Doors.Walk(this, level);
    }

    ItemStack tool() {
        return trade() == null ? ItemStack.EMPTY : new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(trade().tool)));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TRADE, -1);
        entityData.define(LEVEL, 1);
        entityData.define(POWER, FULL);
        entityData.define(STATUS, "Choose a job");
    }

    public Trade trade() {
        int i = entityData.get(TRADE);
        return i < 0 || i >= Trade.values().length ? null : Trade.values()[i];
    }

    public int grade() {
        return entityData.get(LEVEL);
    }

    public int power() {
        return entityData.get(POWER);
    }

    public String status() {
        return entityData.get(STATUS);
    }

    public void status(String text) {
        entityData.set(STATUS, text);
    }

    public void power(int value) {
        entityData.set(POWER, Math.max(0, Math.min(most(), value)));
    }

    public void grade(int value) {
        entityData.set(LEVEL, value);
    }

    public boolean knows(int node) {
        return (skills >> node & 1) == 1;
    }

    public int most() {
        return knows(Trade.BATTERY) ? FULL * 3 / 2 : FULL;
    }

    public int reach() {
        return radius + (knows(Trade.REACH) ? 8 : 0) + (knows(Trade.REACH2) ? 8 : 0);
    }

    public int points() {
        int spent = 0;
        for (int i = 0; i < Trade.NODES; i++) {
            spent += knows(i) ? Trade.COST[i] : 0;
        }
        return grade() - spent;
    }

    public void job(Trade trade) {
        entityData.set(TRADE, trade == null ? -1 : trade.ordinal());
        setItemSlot(EquipmentSlot.MAINHAND, tool());
        status(trade == null ? "Choose a job" : "Ready");
    }

    public void fit() {
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(knows(Trade.PLATING) ? 60 : 40);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(knows(Trade.LEGS) ? 0.35 : 0.28);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(trade() == Trade.PROTECTOR && knows(Trade.FIRST) ? 10 : 6);
    }

    public String title() {
        return hasCustomName() ? getCustomName().getString() : trade() == null ? "Robot" : trade().title + " robot";
    }

    public CompoundTag pack(boolean items) {
        CompoundTag t = new CompoundTag();
        t.putString("Trade", trade() == null ? "" : trade().name());
        t.putInt("Grade", grade());
        t.putInt("Xp", xp);
        t.putInt("Skills", skills);
        t.putInt("Power", power());
        t.putInt("Risk", risk);
        t.putInt("Radius", radius);
        if (hasCustomName()) {
            t.putString("Called", getCustomName().getString());
        }
        if (items) {
            t.put("Bag", bag.createTag());
        }
        return t;
    }

    public void unpack(CompoundTag t) {
        String name = t.getString("Trade");
        Trade found = null;
        for (Trade each : Trade.values()) {
            found = each.name().equals(name) ? each : found;
        }
        job(found);
        grade(Math.max(1, Math.min(Trade.TOP, t.getInt("Grade"))));
        xp = t.getInt("Xp");
        skills = t.getInt("Skills");
        risk = Math.max(0, Math.min(2, t.getInt("Risk")));
        radius = t.contains("Radius") ? Math.max(4, Math.min(24, t.getInt("Radius"))) : 12;
        power(t.contains("Power") ? t.getInt("Power") : FULL);
        if (t.contains("Called")) {
            setCustomName(net.minecraft.network.chat.Component.literal(t.getString("Called")));
        }
        bag.fromTag(t.getList("Bag", 10));
        fit();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Robot", pack(true));
        if (guide != null) {
            tag.putUUID("Guide", guide);
        }
        tag.putString("Leader", leader);
        if (team != null) {
            tag.putUUID("Team", team);
        }
        tag.putLong("Post", home.asLong());
        tag.putString("Mode", mode.name().toLowerCase(Locale.ROOT));
        tag.putBoolean("Land", land);
        tag.putLong("Last", last);
        tag.putInt("Owed", owed);
        tag.putInt("Scan", scan);
        tag.putInt("Grown", grown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        unpack(tag.getCompound("Robot"));
        guide = tag.hasUUID("Guide") ? tag.getUUID("Guide") : null;
        leader = tag.getString("Leader");
        team = tag.hasUUID("Team") ? tag.getUUID("Team") : null;
        home = BlockPos.of(tag.getLong("Post"));
        for (Mode each : Mode.values()) {
            mode = each.name().equalsIgnoreCase(tag.getString("Mode")) ? each : mode;
        }
        land = tag.getBoolean("Land");
        last = tag.getLong("Last");
        owed = tag.getInt("Owed");
        scan = Math.max(0, tag.getInt("Scan"));
        grown = tag.getInt("Grown");
        setHealth(Math.min(getMaxHealth(), tag.getFloat("Health")));
    }

    @Override
    protected void customServerAiStep() {
        Arms.hold(this);
        if (tickCount % 4 == 0) {
            Doors.step(this);
        }
        Robots.tick(this);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer server) {
            Robots.touch(this, server);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !(source.getEntity() instanceof ServerPlayer player && Robots.shielded(this, player)) && super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide && !isRemoved() && !dead) {
            Robots.broke(this);
        }
        super.die(source);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return net.minecraft.sounds.SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.IRON_GOLEM_DEATH;
    }
}
