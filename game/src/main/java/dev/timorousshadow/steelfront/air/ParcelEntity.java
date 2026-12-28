package dev.timorousshadow.steelfront.air;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.trade.CrateEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class ParcelEntity extends Entity {
    private static final EntityDataAccessor<Boolean> DRONE = SynchedEntityData.defineId(ParcelEntity.class, EntityDataSerializers.BOOLEAN);
    public final List<ItemStack> items = new ArrayList<>();
    public boolean leaving;

    public ParcelEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public static ParcelEntity spawn(Level level, Vec3 at, List<ItemStack> items, boolean drone) {
        ParcelEntity p = Content.PARCEL.get().create(level);
        p.setPos(at);
        p.items.addAll(items);
        p.entityData.set(DRONE, drone);
        level.addFreshEntity(p);
        return p;
    }

    public boolean drone() {
        return entityData.get(DRONE);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(DRONE, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (leaving) {
            setPos(getX(), getY() + 0.35, getZ());
            if (tickCount > 70) {
                discard();
            }
            return;
        }
        Vec3 fall = new Vec3(0, drone() ? -0.3 : -0.2, 0);
        setDeltaMovement(fall);
        move(MoverType.SELF, fall);
        if (onGround() || isInWater() || getY() < level().getMinBuildHeight()) {
            land();
        }
    }

    public void land() {
        BlockPos at = blockPosition();
        if (level().getBlockEntity(at.below()) instanceof dev.timorousshadow.steelfront.industry.MachineEntity m && level().getBlockState(at.below()).is(Content.block("delivery_pad"))) {
            for (int i = 0; i < m.items.getSlots(); i++) {
                int slot = i;
                items.replaceAll(s -> {
                    ItemStack there = m.items.getStackInSlot(slot);
                    int room = there.isEmpty() ? s.getMaxStackSize() : ItemStack.isSameItemSameTags(there, s) ? there.getMaxStackSize() - there.getCount() : 0;
                    int n = Math.min(room, s.getCount());
                    if (n > 0) {
                        m.items.setStackInSlot(slot, s.copyWithCount(there.getCount() + n));
                        return s.copyWithCount(s.getCount() - n);
                    }
                    return s;
                });
            }
            items.removeIf(ItemStack::isEmpty);
            m.setChanged();
        }
        for (int up = 0; up < 4 && !items.isEmpty(); up++) {
            BlockPos spot = at.above(up);
            if (level().getBlockState(spot).canBeReplaced()) {
                level().setBlock(spot, Content.block("supply_crate").defaultBlockState(), 3);
                if (level().getBlockEntity(spot) instanceof CrateEntity crate) {
                    for (int i = 0; i < 27 && !items.isEmpty(); i++) {
                        crate.setItem(i, items.remove(0));
                    }
                }
            }
        }
        items.forEach(this::spawnAtLocation);
        items.clear();
        level().playSound(null, at, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.4f, 0.7f);
        discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        items.clear();
        items.addAll(read(tag));
        entityData.set(DRONE, tag.getBoolean("Drone"));
        leaving = tag.getBoolean("Leaving");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        write(tag, items);
        tag.putBoolean("Drone", drone());
        tag.putBoolean("Leaving", leaving);
    }

    static void write(CompoundTag tag, List<ItemStack> items) {
        ListTag list = new ListTag();
        items.forEach(s -> list.add(s.save(new CompoundTag())));
        tag.put("Items", list);
    }

    static List<ItemStack> read(CompoundTag tag) {
        List<ItemStack> out = new ArrayList<>();
        tag.getList("Items", 10).forEach(t -> out.add(ItemStack.of((CompoundTag) t)));
        out.removeIf(ItemStack::isEmpty);
        return out;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
