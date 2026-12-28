package dev.timorousshadow.steelfront.nuclear;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.industry.Fluids;
import dev.timorousshadow.steelfront.industry.Links;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.vehicle.Blast;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;

public class ReactorEntity extends BlockEntity {
    public record Fuel(String name, double boost, double beta, double life, String spent, boolean natural) {
    }

    public static final Map<String, Fuel> FUELS = new LinkedHashMap<>();
    public static final Set<ReactorEntity> LIVE = Collections.newSetFromMap(new WeakHashMap<>());

    static {
        FUELS.put("leu_fuel_rod", new Fuel("LEU", 1, Core.BETA, 1, "spent_fuel_rod", false));
        FUELS.put("mox_fuel_rod", new Fuel("MOX", 1.18, 0.0046, 0.8, "spent_fuel_rod", false));
        FUELS.put("thorium_fuel_rod", new Fuel("Thorium", 0.82, 0.0075, 1.8, "nuclear_waste", false));
        FUELS.put("breeder_rod", new Fuel("Breeder", 0.9, Core.BETA, 0.4, "spent_breeder_rod", true));
        FUELS.put("fuel_rod", new Fuel("Natural", 0.95, Core.BETA, 0.6, "spent_breeder_rod", true));
    }

    public final Core core = new Core();
    public final String[] slots = {"", "", "", ""};
    public final double[] wear = new double[4];
    public final FluidTank water = tank(64000, "water"), steam = tank(64000, "steam"), heavy = tank(8000, "heavy_water");
    public double target = 1, hold;
    public boolean guard = true;
    public int sides, boiled;
    private int ticks;
    private double piped;
    private List<Links.End> pipes = List.of();
    private final LazyOptional<IFluidHandler> fluidPort = LazyOptional.of(Valve::new);
    private final LazyOptional<IItemHandler> itemPort = LazyOptional.of(Hatch::new);

    public ReactorEntity(BlockPos pos, BlockState state) {
        super(Content.REACTOR_ENTITY.get(), pos, state);
    }

    private static FluidTank tank(int size, String fluid) {
        return new FluidTank(size, f -> Fluids.id(f.getFluid()).equals(fluid));
    }

    public double cooling() {
        return 0.06 + 0.5 * Math.min(1, sides / 4.0) + 0.7 * piped;
    }

    public boolean drill() {
        return getBlockState().is(dev.timorousshadow.steelfront.industry.Industry.BLOCK.get("reactor_simulator").get());
    }

    public boolean insert(String id) {
        return false;
    }

    public boolean spent(int slot) {
        return !slots[slot].isEmpty() && !FUELS.containsKey(slots[slot]);
    }

    private void arrange() {
        int count = 0;
        double boost = 0;
        double beta = 0;
        for (int i = 0; i < 4; i++) {
            Fuel fuel = FUELS.get(slots[i]);
            if (fuel != null) {
                count++;
                boost += (fuel.natural && heavy.getFluidAmount() < 4000 ? 0.45 : fuel.boost) * (1 - 0.3 * wear[i]);
                beta += fuel.beta;
            }
        }
        core.fuel = drill() ? 4 : count;
        core.boost = count == 0 ? 1 : boost / count;
        core.beta = count == 0 ? Core.BETA : beta / count;
    }

    public void unload(Player player) {
        if (core.power > 0.01 || core.heat > 200) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("steelfront.reactor.hot"), true);
            return;
        }
        for (int i = 0; i < 4; i++) {
            if (!slots[i].isEmpty() && (spent(i) || wear[i] < 0.02)) {
                ItemStack rod = new ItemStack(Content.item(slots[i]));
                slots[i] = "";
                if (!player.getInventory().add(rod)) {
                    player.drop(rod, false);
                }
            }
        }
        arrange();
        setChanged();
    }

    public void order(double rods, boolean scram, boolean guard) {
    }

    public void steady(double power, boolean guard) {
    }

    private void regulate() {
    }

    public double leak() {
        if (drill()) {
            return 0;
        }
        double rods = 0;
        for (int i = 0; i < 4; i++) {
            rods += spent(i) ? 0.4 : 0;
        }
        return core.power * 14 + core.decay * 20 + rods;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ReactorEntity be) {
    }

    private void boil() {
    }

    private void age(Level level, BlockPos pos) {
    }

    private void melt() {
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LIVE.remove(this);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (drill()) {
            return super.getCapability(cap, side);
        }
        return cap == ForgeCapabilities.FLUID_HANDLER ? fluidPort.cast() : cap == ForgeCapabilities.ITEM_HANDLER ? itemPort.cast() : super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidPort.invalidate();
        itemPort.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        for (int i = 0; i < 4; i++) {
            tag.putString("Slot" + i, slots[i]);
            tag.putDouble("Wear" + i, wear[i]);
        }
        tag.put("WaterTank", water.writeToNBT(new CompoundTag()));
        tag.put("SteamTank", steam.writeToNBT(new CompoundTag()));
        tag.put("HeavyTank", heavy.writeToNBT(new CompoundTag()));
        tag.putInt("Boiled", boiled);
        tag.putDouble("Rods", core.rods);
        tag.putDouble("Target", target);
        tag.putDouble("Hold", hold);
        tag.putDouble("Precursors", core.precursors);
        tag.putDouble("Power", core.power);
        tag.putDouble("Heat", core.heat);
        tag.putDouble("Decay", core.decay);
        tag.putDouble("Iodine", core.iodine);
        tag.putDouble("Xenon", core.xenon);
        tag.putBoolean("Guard", guard);
        tag.putInt("Water", sides);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        for (int i = 0; i < 4; i++) {
            slots[i] = tag.contains("Fuel") ? i < tag.getInt("Fuel") ? "leu_fuel_rod" : "" : tag.getString("Slot" + i);
            wear[i] = tag.getDouble("Wear" + i);
        }
        water.readFromNBT(tag.getCompound("WaterTank"));
        steam.readFromNBT(tag.getCompound("SteamTank"));
        heavy.readFromNBT(tag.getCompound("HeavyTank"));
        boiled = tag.getInt("Boiled");
        core.rods = tag.getDouble("Rods");
        target = tag.getDouble("Target");
        hold = tag.getDouble("Hold");
        core.precursors = tag.getDouble("Precursors");
        core.power = tag.getDouble("Power");
        core.heat = Math.max(20, tag.getDouble("Heat"));
        core.decay = tag.getDouble("Decay");
        core.iodine = tag.getDouble("Iodine");
        core.xenon = tag.getDouble("Xenon");
        guard = tag.getBoolean("Guard");
        sides = tag.getInt("Water");
        arrange();
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private class Valve implements IFluidHandler {
        private FluidTank of(int i) {
            return i == 0 ? water : i == 1 ? steam : heavy;
        }

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return of(tank).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return of(tank).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank != 1 && of(tank).isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            return water.isFluidValid(stack) ? water.fill(stack, action) : heavy.isFluidValid(stack) ? heavy.fill(stack, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            return steam.drain(stack, action);
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return steam.drain(amount, action);
        }
    }

    private class Hatch implements IItemHandler {
        @Override
        public int getSlots() {
            return 4;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slots[slot].isEmpty() ? ItemStack.EMPTY : new ItemStack(Content.item(slots[slot]));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!slots[slot].isEmpty() || !isItemValid(slot, stack)) {
                return stack;
            }
            if (!simulate) {
                slots[slot] = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath();
                wear[slot] = 0;
                arrange();
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount < 1 || !spent(slot)) {
                return ItemStack.EMPTY;
            }
            ItemStack rod = getStackInSlot(slot);
            if (!simulate) {
                slots[slot] = "";
                arrange();
            }
            return rod;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return FUELS.keySet().stream().anyMatch(id -> stack.is(Content.item(id)));
        }
    }
}
