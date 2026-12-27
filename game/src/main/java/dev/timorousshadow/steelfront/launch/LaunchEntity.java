package dev.timorousshadow.steelfront.launch;

import dev.timorousshadow.steelfront.industry.Fluids;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.net.FxPacket;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public class LaunchEntity extends BlockEntity {
    public enum Step {
        IDLE(0), RAISING(200), FUELLING(200), READY(0), COUNTDOWN(200), LIFTOFF(120), LOWERING(160);

        public final int ticks;

        Step(int ticks) {
            this.ticks = ticks;
        }
    }

    public static final int BUFFER = 100_000, TANK = 16_000, LOAD = 8_000;

    public Step step = Step.IDLE;
    public int left, energy, loaded;
    public boolean stalled, body;
    public String bomb = "", by = "";
    public UUID from, target;
    public boolean aimed;
    public int aimX, aimZ;
    public final FluidTank tank = new FluidTank(TANK, f -> f.getFluid().isSame(Fluids.get("rocket_fuel"))) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    public LaunchEntity(BlockPos pos, BlockState state) {
        super(Industry.RAMP.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LaunchEntity ramp) {
        if (level instanceof ServerLevel server) {
            LaunchControl.tick(server, ramp);
        } else if (!ramp.stalled && ramp.left > 0) {
            ramp.left--;
            if (ramp.step == Step.LIFTOFF) {
                FxPacket.play(level, FxPacket.Kind.ROCKET, ramp.stand().add(0, ramp.climb(1), 0), new Vec3(0, -1, 0), 1);
            }
        }
    }

    public float raised(float partial) {
        float now = Math.max(0, left - (stalled ? 0 : partial));
        float p = switch (step) {
            case IDLE -> 0;
            case RAISING -> 1 - now / step.ticks;
            case LOWERING -> now / step.ticks;
            default -> 1;
        };
        p = Mth.clamp(p, 0, 1);
        return p * p * (3 - 2 * p);
    }

    public double climb(float partial) {
        if (step != Step.LIFTOFF) {
            return 0;
        }
        double t = Math.min(step.ticks, step.ticks - left + partial);
        return 0.014 * t * t;
    }

    public Vec3 stand() {
        Direction facing = getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        return new Vec3(worldPosition.getX() + 0.5 - facing.getStepX() * 1.78, worldPosition.getY() + 0.15, worldPosition.getZ() + 0.5 - facing.getStepZ() * 1.78);
    }

    public void go(Step next, int ticks) {
        step = next;
        left = ticks;
        stalled = false;
        sync();
    }

    public void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putInt("Step", step.ordinal());
        tag.putInt("Left", left);
        tag.putInt("Energy", energy);
        tag.putInt("Loaded", loaded);
        tag.putBoolean("Stalled", stalled);
        tag.putBoolean("Body", body);
        tag.putString("Bomb", bomb);
        tag.putString("By", by);
        if (from != null && target != null) {
            tag.putUUID("From", from);
            tag.putUUID("Target", target);
            tag.putBoolean("Aimed", aimed);
            tag.putInt("AimX", aimX);
            tag.putInt("AimZ", aimZ);
        }
        tag.put("Tank", tank.writeToNBT(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        step = Step.values()[Mth.clamp(tag.getInt("Step"), 0, Step.values().length - 1)];
        left = tag.getInt("Left");
        energy = tag.getInt("Energy");
        loaded = tag.getInt("Loaded");
        stalled = tag.getBoolean("Stalled");
        body = tag.getBoolean("Body");
        bomb = tag.getString("Bomb");
        by = tag.getString("By");
        aimed = tag.getBoolean("Aimed");
        aimX = tag.getInt("AimX");
        aimZ = tag.getInt("AimZ");
        from = tag.hasUUID("From") ? tag.getUUID("From") : null;
        target = tag.hasUUID("Target") ? tag.getUUID("Target") : null;
        tank.readFromNBT(tag.getCompound("Tank"));
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Step", step.ordinal());
        tag.putInt("Left", left);
        tag.putBoolean("Stalled", stalled);
        tag.putBoolean("Body", body);
        tag.putString("Bomb", bomb);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return step == Step.LIFTOFF ? INFINITE_EXTENT_AABB : new AABB(worldPosition).inflate(3, 6, 3);
    }
}
