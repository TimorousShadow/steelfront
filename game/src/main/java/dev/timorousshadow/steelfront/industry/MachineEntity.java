package dev.timorousshadow.steelfront.industry;

import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

public class MachineEntity extends BlockEntity {
    public enum Status { IDLE, RUNNING, NO_POWER, NO_INPUT, NO_FUEL, NO_WATER, NO_SUN, NO_SKY, NO_OIL, FULL, STOPPED, NO_SERVER, SAVING }

    public static final java.util.Set<MachineEntity> LIVE = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    public final Industry.Machine spec;
    public final String id;
    public final ItemStackHandler items;
    public final List<FluidTank> tanks = new ArrayList<>();
    public int energy, burn, burnTotal, rate, tally, shown, speed, saving, worn;
    public boolean quiet;
    public float progress;
    public boolean off;
    public long jammed, dark, fed, tracked, counted;
    public int reach, price;
    public java.util.UUID buyer;
    private final java.util.Map<Direction, LazyOptional<IEnergyStorage>> gates = new java.util.EnumMap<>(Direction.class);
    private final java.util.Map<Direction, List<Links.End>> sides = new java.util.EnumMap<>(Direction.class);
    public Status status = Status.IDLE;
    public boolean bombs = true;
    public int planes = 1, wait, hold;
    public float yaw = Float.NaN, pitch, goalYaw = Float.NaN, goalPitch;
    private float sentYaw, sentPitch;
    public int tube;
    public java.util.UUID target;
    public final java.util.Map<java.util.UUID, Integer> seen = new java.util.HashMap<>();
    private int ticks, top = 1, told = -1, sent;
    private boolean halted;
    private float part;
    private Industry.Process process;
    private List<Links.End> power = List.of(), pipes = List.of(), tubes = List.of();
    private final LazyOptional<IEnergyStorage> energyPort = LazyOptional.of(Port::new);
    private final LazyOptional<IItemHandler> itemPort = LazyOptional.of(Hatch::new);
    private final LazyOptional<IFluidHandler> fluidPort = LazyOptional.of(Valve::new);

    public MachineEntity(BlockPos pos, BlockState state) {
        super(Industry.MACHINE.get(), pos, state);
        spec = ((MachineBlock) state.getBlock()).spec;
        id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock()).getPath();
        items = new ItemStackHandler(spec.in + spec.out) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot < spec.in && accepts(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
        for (Industry.Tank tank : spec.tanks) {
            tanks.add(new FluidTank(tank.capacity, f -> tank.fluids.isEmpty() || tank.fluids.contains(Fluids.id(f.getFluid()))) {
                @Override
                protected void onContentsChanged() {
                    setChanged();
                }
            });
        }
    }

    public boolean patriot() {
        return id.equals("pac3_battery");
    }

    public boolean accepts(ItemStack stack) {
        return switch (spec.kind) {
            case BOILER -> id.equals("biomass_boiler") ? stack.is(dev.timorousshadow.steelfront.Content.item("spoiled_food")) || net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.getFloat(stack.getItem()) > 0 : ForgeHooks.getBurnTime(stack, null) > 0;
            case BURNER -> spec.fuels.isEmpty() && ForgeHooks.getBurnTime(stack, null) > 0;
            case DEFENSE -> stack.is(dev.timorousshadow.steelfront.Content.item(patriot() ? "pac3_missile" : "interceptor"));
            case CASK -> dev.timorousshadow.steelfront.nuclear.Radiation.hot(stack);
            case COLD -> stack.isEdible();
            case LAB -> stack.is(dev.timorousshadow.steelfront.Content.item(id.equals("dome_kit") ? "reinforced_concrete" : "nuclear_waste"));
            case PROCESS -> Industry.PROCESSES.stream().anyMatch(p -> p.machine.equals(id) && p.in.keySet().stream().anyMatch(i -> stack.is(Blueprint.resolve(i))));
            default -> true;
        };
    }

    public float flow;

    @Override
    public void onLoad() {
        super.onLoad();
        if (id.equals("underwater_fan")) {
            dev.timorousshadow.steelfront.world.Current.fans(level).add(worldPosition.immutable());
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && id.equals("underwater_fan")) {
            dev.timorousshadow.steelfront.world.Current.fans(level).remove(worldPosition);
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MachineEntity be) {
    }

    public static final float YAW_RATE = 5, PITCH_RATE = 2.5f, REST = 40;

    public void rest() {
        goalYaw = getBlockState().getValue(MachineBlock.FACING).toYRot();
        goalPitch = REST;
        hold = 0;
    }

    public void point(net.minecraft.world.phys.Vec3 at) {
        net.minecraft.world.phys.Vec3 d = at.subtract(worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5);
        goalYaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        goalPitch = Mth.clamp((float) Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())), 10, 58);
        hold = 80;
    }

    public boolean aligned() {
        return !patriot() || Math.abs(Mth.wrapDegrees(goalYaw - yaw)) < 4 && Math.abs(goalPitch - pitch) < 4;
    }

    public void turn() {
        if (Float.isNaN(goalYaw)) {
            rest();
        }
        if (Float.isNaN(yaw)) {
            yaw = goalYaw;
            pitch = goalPitch;
        }
        yaw = Mth.approachDegrees(yaw, goalYaw, YAW_RATE);
        pitch = Mth.approach(pitch, goalPitch, PITCH_RATE);
    }

    private void swing(Level level) {
        if (hold > 0 && --hold == 0) {
            rest();
        }
        turn();
        if (ticks % 3 == 0 && (Math.abs(Mth.wrapDegrees(goalYaw - sentYaw)) > 1 || Math.abs(goalPitch - sentPitch) > 1)) {
            sentYaw = goalYaw;
            sentPitch = goalPitch;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    private void share(Level level) {
    }

    private Status scan(ServerLevel level) {
        return null;
    }

    private Status guard(ServerLevel level) {
        return null;
    }

    private void plume(Level level, boolean lit) {
    }

    private float fast = 1, gain = 1;
    private boolean cut, paused;
    private static final Set<String> MANUAL = Set.of("cooling_tower", "desalination_plant", "water_treatment", "lake_condenser", "emergency_tank", "waste_vault", "cleaner_robot");

    public boolean led() {
        return !MANUAL.contains(id) && switch (spec.kind) {
            case PROCESS, EXTRACTOR, PUMPJACK, FARM, WORKS, LAB -> true;
            default -> false;
        };
    }

    private void step(ServerLevel level) {
    }

    private boolean makes() {
        Industry.Kind k = spec.kind;
        return k == Industry.Kind.SOLAR || k == Industry.Kind.WIND || k == Industry.Kind.BURNER || k == Industry.Kind.BOILER || k == Industry.Kind.TURBINE || k == Industry.Kind.PUMP
            || k == Industry.Kind.PUMPJACK || k == Industry.Kind.PROCESS || k == Industry.Kind.EXTRACTOR || k == Industry.Kind.FARM || k == Industry.Kind.WORKS;
    }

    public int signal() {
        if (spec.buffer > 0 && spec.make > 0 || spec.kind == Industry.Kind.BATTERY) {
            return (int) (15f * energy / spec.buffer);
        }
        if (!tanks.isEmpty()) {
            FluidTank tank = tanks.get(tanks.size() - 1);
            return (int) (15f * tank.getFluidAmount() / tank.getCapacity());
        }
        return ItemHandlerHelper.calcRedstoneFromInventory(items);
    }

    public List<Links.End> ends(Direction side) {
        return sides.getOrDefault(side, List.of());
    }

    public void link(ServerLevel level) {
    }

    public Status generate(float base) {
        return null;
    }

    private Status solar(ServerLevel level) {
        return null;
    }

    private Status wind(ServerLevel level) {
        return null;
    }

    private Status burner() {
        return null;
    }

    private boolean stoke() {
        return false;
    }

    private Status boiler() {
        return null;
    }

    private Status turbine() {
        return null;
    }

    private Status pump(ServerLevel level) {
        return null;
    }

    private Status pumpjack(ServerLevel level) {
        return null;
    }

    private Status draw(FluidStack fluid) {
        return null;
    }

    private Status process() {
        return null;
    }

    private int stock(String item) {
        int count = 0;
        for (int i = 0; i < spec.in; i++) {
            if (items.getStackInSlot(i).is(Blueprint.resolve(item))) {
                count += items.getStackInSlot(i).getCount();
            }
        }
        return count;
    }

    private boolean ready(Industry.Process p) {
        return p.in.entrySet().stream().allMatch(e -> stock(e.getKey()) >= e.getValue())
            && p.fluidIn.entrySet().stream().allMatch(e -> tank(e.getKey(), false, e.getValue()) != null);
    }

    private FluidTank tank(String fluid, boolean out, int amount) {
        for (int i = 0; i < tanks.size(); i++) {
            FluidTank tank = tanks.get(i);
            if (spec.tanks.get(i).out != out) {
                continue;
            }
            FluidStack wanted = new FluidStack(Fluids.get(fluid), amount);
            if (out ? tank.fill(wanted, IFluidHandler.FluidAction.SIMULATE) == amount : tank.getFluid().containsFluid(wanted)) {
                return tank;
            }
        }
        return null;
    }

    private boolean room(Industry.Process p) {
        for (Map.Entry<String, Integer> e : p.fluidOut.entrySet()) {
            if (tank(e.getKey(), true, e.getValue()) == null) {
                return false;
            }
        }
        ItemStackHandler copy = new ItemStackHandler(spec.out);
        for (int i = 0; i < spec.out; i++) {
            copy.setStackInSlot(i, items.getStackInSlot(spec.in + i).copy());
        }
        return p.out.entrySet().stream().allMatch(e -> ItemHandlerHelper.insertItemStacked(copy, new ItemStack(Blueprint.resolve(e.getKey()), e.getValue()), false).isEmpty());
    }

    private void complete(Industry.Process p) {
    }

    private ItemStack store(ItemStack stack) {
        return null;
    }

    private Status extract(ServerLevel level) {
        return null;
    }

    private boolean wanted(ItemStack stack) {
        boolean open = true;
        for (int i = 0; i < spec.in; i++) {
            ItemStack filter = items.getStackInSlot(i);
            if (filter.is(stack.getItem())) {
                return true;
            }
            open &= filter.isEmpty();
        }
        return open;
    }

    private void send(ServerLevel level) {
    }

    private void pour(ServerLevel level, FluidTank tank) {
    }

    private void ship(ServerLevel level, int slot) {
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ENERGY && dev.timorousshadow.steelfront.power.Gate.is(id)) {
            if (side == null || !dev.timorousshadow.steelfront.power.Gate.takes(this, side) && !dev.timorousshadow.steelfront.power.Gate.gives(this, side)) {
                return LazyOptional.empty();
            }
            return gates.computeIfAbsent(side, s -> LazyOptional.of(() -> new dev.timorousshadow.steelfront.power.Gate(this, s))).cast();
        }
        if (cap == ForgeCapabilities.ENERGY && spec.buffer > 0) {
            return energyPort.cast();
        }
        if (cap == ForgeCapabilities.ITEM_HANDLER && spec.in + spec.out > 0) {
            return itemPort.cast();
        }
        if (cap == ForgeCapabilities.FLUID_HANDLER && !tanks.isEmpty()) {
            return fluidPort.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        gates.values().forEach(LazyOptional::invalidate);
        gates.clear();
        energyPort.invalidate();
        itemPort.invalidate();
        fluidPort.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putInt("Energy", energy);
        tag.putInt("Burn", burn);
        tag.putInt("BurnTotal", burnTotal);
        tag.putFloat("Progress", progress);
        tag.putInt("Rate", rate);
        tag.putBoolean("Off", off);
        tag.putInt("Price", price);
        tag.putLong("Counted", counted);
        if (buyer != null) {
            tag.putUUID("Buyer", buyer);
        }
        tag.putInt("Speed", speed);
        tag.putInt("Saving", saving);
        tag.putInt("Worn", worn);
        tag.putBoolean("Quiet", quiet);
        tag.putLong("Jammed", jammed);
        tag.putLong("Dark", dark);
        tag.putInt("Status", status.ordinal());
        if (spec.kind == Industry.Kind.DEFENSE) {
            tag.putBoolean("Bombs", bombs);
            tag.putInt("Planes", planes);
            if (!Float.isNaN(goalYaw)) {
                tag.putFloat("GoalYaw", goalYaw);
                tag.putFloat("GoalPitch", goalPitch);
            }
        }
        tag.put("Items", items.serializeNBT());
        ListTag list = new ListTag();
        tanks.forEach(t -> list.add(t.writeToNBT(new CompoundTag())));
        tag.put("Tanks", list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energy = tag.getInt("Energy");
        burn = tag.getInt("Burn");
        burnTotal = tag.getInt("BurnTotal");
        progress = tag.getFloat("Progress");
        rate = tag.getInt("Rate");
        off = tag.getBoolean("Off");
        price = tag.getInt("Price");
        counted = tag.getLong("Counted");
        buyer = tag.hasUUID("Buyer") ? tag.getUUID("Buyer") : null;
        speed = tag.getInt("Speed");
        saving = tag.getInt("Saving");
        worn = tag.getInt("Worn");
        quiet = tag.getBoolean("Quiet");
        jammed = tag.getLong("Jammed");
        dark = tag.getLong("Dark");
        bombs = !tag.contains("Bombs") || tag.getBoolean("Bombs");
        planes = tag.contains("Planes") ? Mth.clamp(tag.getInt("Planes"), 0, 2) : 1;
        if (tag.contains("GoalYaw")) {
            goalYaw = tag.getFloat("GoalYaw");
            goalPitch = tag.getFloat("GoalPitch");
            hold = 80;
        }
        status = Status.values()[Mth.clamp(tag.getInt("Status"), 0, Status.values().length - 1)];
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(tag.getCompound("Items"));
        for (int i = 0; i < Math.min(saved.getSlots(), items.getSlots()); i++) {
            items.setStackInSlot(i, saved.getStackInSlot(i));
        }
        ListTag list = tag.getList("Tanks", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(list.size(), tanks.size()); i++) {
            tanks.get(i).readFromNBT(list.getCompound(i));
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private class Port implements IEnergyStorage {
        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            int taken = spec.takes() ? Math.min(amount, spec.buffer - energy) : 0;
            if (!simulate) {
                energy += taken;
            }
            return taken;
        }

        @Override
        public int extractEnergy(int amount, boolean simulate) {
            int given = spec.gives() ? Math.min(amount, energy) : 0;
            if (!simulate) {
                energy -= given;
            }
            return given;
        }

        @Override
        public int getEnergyStored() {
            return energy;
        }

        @Override
        public int getMaxEnergyStored() {
            return spec.buffer;
        }

        @Override
        public boolean canExtract() {
            return spec.gives();
        }

        @Override
        public boolean canReceive() {
            return spec.takes();
        }
    }

    private class Hatch implements IItemHandler {
        @Override
        public int getSlots() {
            return items.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= spec.in || spec.kind == Industry.Kind.EXTRACTOR) {
                return stack;
            }
            if (spec.kind == Industry.Kind.PROCESS && items.getStackInSlot(slot).isEmpty()) {
                for (int i = 0; i < spec.in; i++) {
                    if (ItemHandlerHelper.canItemStacksStack(items.getStackInSlot(i), stack)) {
                        return stack;
                    }
                }
            }
            return items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < spec.in ? ItemStack.EMPTY : items.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return spec.kind != Industry.Kind.EXTRACTOR && items.isItemValid(slot, stack);
        }
    }

    private class Valve implements IFluidHandler {
        @Override
        public int getTanks() {
            return tanks.size();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tanks.get(tank).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tanks.get(tank).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tanks.get(tank).isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            boolean storage = spec.kind == Industry.Kind.TANK;
            FluidTank empty = null;
            for (int i = 0; i < tanks.size(); i++) {
                FluidTank tank = tanks.get(i);
                if (spec.tanks.get(i).out && !storage || !tank.isFluidValid(stack)) {
                    continue;
                }
                if (tank.getFluid().isFluidEqual(stack)) {
                    return tank.fill(stack, action);
                }
                empty = tank.isEmpty() && empty == null ? tank : empty;
            }
            return empty == null ? 0 : empty.fill(stack, action);
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            for (int i = 0; i < tanks.size(); i++) {
                if (spec.tanks.get(i).out && tanks.get(i).getFluid().isFluidEqual(stack)) {
                    return tanks.get(i).drain(stack, action);
                }
            }
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            for (int i = 0; i < tanks.size(); i++) {
                if (spec.tanks.get(i).out && !tanks.get(i).isEmpty()) {
                    return tanks.get(i).drain(amount, action);
                }
            }
            return FluidStack.EMPTY;
        }
    }
}
