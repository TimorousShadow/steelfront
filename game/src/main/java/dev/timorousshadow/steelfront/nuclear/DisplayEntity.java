package dev.timorousshadow.steelfront.nuclear;

import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class DisplayEntity extends BlockEntity {
    public int mode;
    public String title = "";
    public final String[] names = {"", "", ""}, values = {"", "", ""};
    public float bar;
    public boolean alert;
    private int ticks;

    public DisplayEntity(BlockPos pos, BlockState state) {
        super(Industry.DISPLAY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DisplayEntity be) {
        if (be.ticks++ % 20 == 0) {
            be.refresh();
        }
    }

    private void line(int i, String name, String value) {
        names[i] = name;
        values[i] = value;
    }

    private static String big(double value) {
        return value >= 1e6 ? String.format("%.1fM", value / 1e6) : value >= 1e4 ? String.format("%.0fk", value / 1e3) : String.format("%.0f", value);
    }

    public void refresh() {
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putInt("Mode", mode);
        tag.putString("Title", title);
        for (int i = 0; i < 3; i++) {
            tag.putString("Name" + i, names[i]);
            tag.putString("Value" + i, values[i]);
        }
        tag.putFloat("Bar", bar);
        tag.putBoolean("Alert", alert);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        mode = tag.getInt("Mode");
        title = tag.getString("Title");
        for (int i = 0; i < 3; i++) {
            line(i, tag.getString("Name" + i), tag.getString("Value" + i));
        }
        bar = tag.getFloat("Bar");
        alert = tag.getBoolean("Alert");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
