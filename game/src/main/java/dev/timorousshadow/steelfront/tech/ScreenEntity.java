package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.industry.Industry;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ScreenEntity extends BlockEntity {
    public static final int LINES = 4, LONG = 24;
    public static final int[] COLOURS = {0xFF4257E8, 0xFFF03A28, 0xFFE0A21E, 0xFF1E8A4C, 0xFF5B5A67};
    public final String[] text = {"", "", "", ""};
    public int colour;

    public ScreenEntity(BlockPos pos, BlockState state) {
        super(Industry.SCREEN.get(), pos, state);
    }

    public static String tidy(String line) {
        String clean = line.replaceAll("[\\p{Cntrl}\u00A7]", "");
        return clean.length() > LONG ? clean.substring(0, LONG) : clean;
    }

    public void write(List<String> lines, int colour) {
        for (int i = 0; i < LINES; i++) {
            text[i] = i < lines.size() ? tidy(lines.get(i)) : "";
        }
        this.colour = Mth.clamp(colour, 0, COLOURS.length - 1);
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        for (int i = 0; i < LINES; i++) {
            tag.putString("Text" + i, text[i]);
        }
        tag.putInt("Colour", colour);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        for (int i = 0; i < LINES; i++) {
            text[i] = tidy(tag.getString("Text" + i));
        }
        colour = Mth.clamp(tag.getInt("Colour"), 0, COLOURS.length - 1);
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
