package dev.timorousshadow.steelfront.launch;

import dev.timorousshadow.steelfront.industry.Industry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class SocketEntity extends BlockEntity {
    private final LazyOptional<Signal> signal = LazyOptional.of(() -> new Signal() {
    });
    private final LazyOptional<IEnergyStorage> power = LazyOptional.of(() -> new IEnergyStorage() {
        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            LaunchEntity ramp = ramp();
            if (ramp == null) {
                return 0;
            }
            int moved = Math.max(0, Math.min(amount, LaunchEntity.BUFFER - ramp.energy));
            if (!simulate && moved > 0) {
                ramp.energy += moved;
                ramp.setChanged();
            }
            return moved;
        }

        @Override
        public int extractEnergy(int amount, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            LaunchEntity ramp = ramp();
            return ramp == null ? 0 : ramp.energy;
        }

        @Override
        public int getMaxEnergyStored() {
            return LaunchEntity.BUFFER;
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return ramp() != null;
        }
    });
    private final LazyOptional<IFluidHandler> fuel = LazyOptional.of(() -> new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            LaunchEntity ramp = ramp();
            return ramp == null ? FluidStack.EMPTY : ramp.tank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return LaunchEntity.TANK;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            LaunchEntity ramp = ramp();
            return ramp != null && ramp.tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            LaunchEntity ramp = ramp();
            return ramp == null ? 0 : ramp.tank.fill(stack, action);
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return FluidStack.EMPTY;
        }
    });

    public SocketEntity(BlockPos pos, BlockState state) {
        super(Industry.SOCKET.get(), pos, state);
    }

    public LaunchEntity ramp() {
        for (BlockPos at : BlockPos.betweenClosed(worldPosition.offset(-2, 1, -2), worldPosition.offset(2, 1, 2))) {
            if (level != null && level.isLoaded(at) && level.getBlockEntity(at) instanceof LaunchEntity ramp) {
                return ramp;
            }
        }
        return null;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (side != Direction.UP) {
            if (cap == Signal.PORT) {
                return signal.cast();
            }
            if (cap == ForgeCapabilities.ENERGY) {
                return power.cast();
            }
            if (cap == ForgeCapabilities.FLUID_HANDLER) {
                return fuel.cast();
            }
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        signal.invalidate();
        power.invalidate();
        fuel.invalidate();
    }
}
