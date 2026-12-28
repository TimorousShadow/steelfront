package dev.timorousshadow.steelfront.power;

import dev.timorousshadow.steelfront.industry.MachineBlock;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraftforge.energy.IEnergyStorage;

public record Gate(MachineEntity m, Direction side) implements IEnergyStorage {
    private static final List<String> IDS = List.of("transformer_station", "circuit_breaker", "power_meter", "load_priority", "backup_switch");

    public static boolean is(String id) {
        return IDS.contains(id);
    }

    public static boolean takes(MachineEntity m, Direction side) {
        Direction front = m.getBlockState().getValue(MachineBlock.FACING);
        return side == front.getOpposite() || m.id.equals("backup_switch") && side == front.getClockWise();
    }

    public static boolean gives(MachineEntity m, Direction side) {
        Direction front = m.getBlockState().getValue(MachineBlock.FACING);
        return side == front || m.id.equals("load_priority") && (side == front.getClockWise() || side == front.getCounterClockWise());
    }

    @Override
    public int receiveEnergy(int amount, boolean simulate) {
        if (!canReceive()) {
            return 0;
        }
        boolean main = side == m.getBlockState().getValue(MachineBlock.FACING).getOpposite();
        long now = m.getLevel().getGameTime();
        if (!main && now - m.fed < 40) {
            return 0;
        }
        int taken = Math.max(0, Math.min(amount, m.spec.buffer - m.energy));
        if (!simulate && taken > 0) {
            m.energy += taken;
            m.fed = main ? now : m.fed;
        }
        return taken;
    }

    @Override
    public int extractEnergy(int amount, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return m.energy;
    }

    @Override
    public int getMaxEnergyStored() {
        return m.spec.buffer;
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return takes(m, side) && !m.off && m.jammed <= m.getLevel().getGameTime();
    }
}
