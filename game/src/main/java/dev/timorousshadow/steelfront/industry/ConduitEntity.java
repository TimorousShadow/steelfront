package dev.timorousshadow.steelfront.industry;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class ConduitEntity extends BlockEntity {
    private static boolean busy;
    private final Map<Direction, LazyOptional<?>> ports = new EnumMap<>(Direction.class);
    private List<Links.End> ends = List.of();
    private long looked = -100;
    private int turn;
    private int cuts;

    public boolean cut(Direction side) {
        return (cuts & 1 << side.ordinal()) != 0;
    }

    public void cut(Direction side, boolean on) {
        int next = on ? cuts | 1 << side.ordinal() : cuts & ~(1 << side.ordinal());
        if (next == cuts) {
            return;
        }
        cuts = next;
        looked = -100;
        LazyOptional<?> port = ports.remove(side);
        if (port != null) {
            port.invalidate();
        }
        setChanged();
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        if (cuts != 0) {
            tag.putByte("Cuts", (byte) cuts);
        }
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        cuts = tag.getByte("Cuts") & 63;
    }

    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag() {
        net.minecraft.nbt.CompoundTag tag = super.getUpdateTag();
        tag.putByte("Cuts", (byte) cuts);
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    public ConduitEntity(BlockPos pos, BlockState state) {
        super(Industry.CONDUIT.get(), pos, state);
    }

    private Links.Type type() {
        return ((ConduitBlock) getBlockState().getBlock()).type;
    }

    private List<Links.End> ends(Direction from) {
        if (!(level instanceof ServerLevel server)) {
            return List.of();
        }
        long now = server.getGameTime();
        if (now - looked >= 20 || now < looked) {
            looked = now;
            ends = Links.find(server, worldPosition, type());
        }
        BlockPos source = worldPosition.relative(from);
        List<Links.End> out = ends.stream().filter(e -> !e.pos().equals(source) && server.isLoaded(e.pos())).toList();
        if (out.size() < 2) {
            return out;
        }
        int first = Math.floorMod(turn++, out.size());
        List<Links.End> turned = new java.util.ArrayList<>(out.subList(first, out.size()));
        turned.addAll(out.subList(0, first));
        return turned;
    }

    private <T> T at(Links.End end, Capability<T> kind) {
        BlockEntity be = level.getBlockEntity(end.pos());
        return be == null ? null : be.getCapability(kind, end.side()).orElse(null);
    }

    private int power(Direction from, int most, boolean pretend) {
        if (busy || most <= 0) {
            return 0;
        }
        busy = true;
        try {
            int left = most;
            for (Links.End end : ends(from)) {
                IEnergyStorage to = at(end, ForgeCapabilities.ENERGY);
                if (to != null && to.canReceive()) {
                    left -= to.receiveEnergy(left, pretend);
                }
                if (left <= 0) {
                    break;
                }
            }
            return most - left;
        } finally {
            busy = false;
        }
    }

    private int pour(Direction from, FluidStack fluid, IFluidHandler.FluidAction action) {
        if (busy || fluid.isEmpty()) {
            return 0;
        }
        busy = true;
        try {
            int left = fluid.getAmount();
            for (Links.End end : ends(from)) {
                IFluidHandler to = at(end, ForgeCapabilities.FLUID_HANDLER);
                if (to != null) {
                    left -= to.fill(new FluidStack(fluid, left), action);
                }
                if (left <= 0) {
                    break;
                }
            }
            return fluid.getAmount() - left;
        } finally {
            busy = false;
        }
    }

    private FluidStack draw(Direction from, FluidStack like, int most, IFluidHandler.FluidAction action) {
        if (busy || most <= 0) {
            return FluidStack.EMPTY;
        }
        busy = true;
        try {
            for (Links.End end : ends(from)) {
                IFluidHandler of = at(end, ForgeCapabilities.FLUID_HANDLER);
                FluidStack got = of == null ? FluidStack.EMPTY : like.isEmpty() ? of.drain(most, action) : of.drain(new FluidStack(like, most), action);
                if (!got.isEmpty()) {
                    return got;
                }
            }
            return FluidStack.EMPTY;
        } finally {
            busy = false;
        }
    }

    private ItemStack put(Direction from, ItemStack stack, boolean pretend) {
        if (busy || stack.isEmpty()) {
            return stack;
        }
        busy = true;
        try {
            ItemStack left = stack;
            for (Links.End end : ends(from)) {
                IItemHandler to = at(end, ForgeCapabilities.ITEM_HANDLER);
                if (to != null) {
                    left = ItemHandlerHelper.insertItemStacked(to, left, pretend);
                }
                if (left.isEmpty()) {
                    break;
                }
            }
            return left;
        } finally {
            busy = false;
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> kind, Direction side) {
        if (side != null && !cut(side) && !isRemoved() && kind == type().capability() && type() != Links.Type.SIGNAL) {
            return ports.computeIfAbsent(side, s -> LazyOptional.of(() -> port(s))).cast();
        }
        return super.getCapability(kind, side);
    }

    private Object port(Direction side) {
        return switch (type()) {
            case POWER -> new Power(side);
            case FLUID -> new Fluid(side);
            default -> new Items(side);
        };
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        ports.values().forEach(LazyOptional::invalidate);
        ports.clear();
    }

    private final class Power implements IEnergyStorage {
        private final Direction side;

        private Power(Direction side) {
            this.side = side;
        }

        @Override
        public int receiveEnergy(int most, boolean pretend) {
            return power(side, most, pretend);
        }

        @Override
        public int extractEnergy(int most, boolean pretend) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return 0;
        }

        @Override
        public int getMaxEnergyStored() {
            return 100000;
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return true;
        }
    }

    private final class Fluid implements IFluidHandler {
        private final Direction side;

        private Fluid(Direction side) {
            this.side = side;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return draw(side, FluidStack.EMPTY, 1000, FluidAction.SIMULATE);
        }

        @Override
        public int getTankCapacity(int tank) {
            return 1000;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            return pour(side, stack, action);
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            return stack.isEmpty() ? FluidStack.EMPTY : draw(side, stack, stack.getAmount(), action);
        }

        @Override
        public FluidStack drain(int most, FluidAction action) {
            return draw(side, FluidStack.EMPTY, most, action);
        }
    }

    private final class Items implements IItemHandler {
        private final Direction side;

        private Items(Direction side) {
            this.side = side;
        }

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean pretend) {
            return put(side, stack, pretend);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean pretend) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }
}
