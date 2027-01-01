package dev.timorousshadow.steelfront.compat.kinetic;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import dev.timorousshadow.steelfront.compat.Drives;
import dev.timorousshadow.steelfront.industry.Fluids;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public class SteamDriveEntity extends GeneratingKineticBlockEntity {
    public final FluidTank steam = new FluidTank(8000, f -> f.getFluid() == Fluids.get("steam"));
    public final FluidTank water = new FluidTank(4000);
    private boolean running;
    private LazyOptional<IFluidHandler> port = LazyOptional.of(Port::new);

    public SteamDriveEntity(BlockPos pos, BlockState state) {
        super(Drives.type.get(), pos, state);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || Math.abs(getGeneratedSpeed()) > Math.abs(getTheoreticalSpeed())) {
            updateGeneratedRotation();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        boolean on = steam.getFluidAmount() >= (running ? Drives.STEAM : Drives.STEAM * 10) && !level.hasNeighborSignal(worldPosition);
        if (on) {
            steam.drain(Drives.STEAM, IFluidHandler.FluidAction.EXECUTE);
            water.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, Drives.WATER), IFluidHandler.FluidAction.EXECUTE);
            setChanged();
        }
        if (on != running) {
            running = on;
            updateGeneratedRotation();
            sendData();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        return running ? convertToDirection(Drives.SPEED, getBlockState().getValue(DirectionalKineticBlock.FACING)) : 0;
    }

    @Override
    public float calculateAddedStressCapacity() {
        lastCapacityProvided = Drives.STRENGTH;
        return Drives.STRENGTH;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> lines, boolean sneaking) {
        super.addToGoggleTooltip(lines, sneaking);
        lines.add(Component.literal("    " + (running ? "Uses " + Drives.STEAM + " mB/t of steam" : "Needs " + Drives.STEAM + " mB/t of steam")).withStyle(running ? ChatFormatting.AQUA : ChatFormatting.RED));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, boolean client) {
        super.write(tag, client);
        tag.put("Steam", steam.writeToNBT(new CompoundTag()));
        tag.put("Water", water.writeToNBT(new CompoundTag()));
        tag.putBoolean("Running", running);
    }

    @Override
    protected void read(CompoundTag tag, boolean client) {
        super.read(tag, client);
        steam.readFromNBT(tag.getCompound("Steam"));
        water.readFromNBT(tag.getCompound("Water"));
        running = tag.getBoolean("Running");
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.FLUID_HANDLER && (side == null || side != getBlockState().getValue(DirectionalKineticBlock.FACING)) ? port.cast() : super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        port.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        port = LazyOptional.of(Port::new);
    }

    private final class Port implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return (tank == 0 ? steam : water).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return (tank == 0 ? steam : water).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && steam.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            return steam.fill(stack, action);
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            return water.drain(stack, action);
        }

        @Override
        public FluidStack drain(int most, FluidAction action) {
            return water.drain(most, action);
        }
    }
}
