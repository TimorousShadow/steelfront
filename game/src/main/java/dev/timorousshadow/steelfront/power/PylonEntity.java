package dev.timorousshadow.steelfront.power;

import dev.timorousshadow.steelfront.industry.Industry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class PylonEntity extends BlockEntity {
    public static final int MOST = 4, REACH = 48;
    public final List<BlockPos> lines = new ArrayList<>();

    public PylonEntity(BlockPos pos, BlockState state) {
        super(Industry.PYLON.get(), pos, state);
    }

    public void changed() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    public void cut() {
        for (BlockPos at : lines) {
            if (level.isLoaded(at) && level.getBlockEntity(at) instanceof PylonEntity other) {
                other.lines.remove(worldPosition);
                other.changed();
            }
        }
        lines.clear();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putLongArray("Lines", lines.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        lines.clear();
        Arrays.stream(tag.getLongArray("Lines")).limit(MOST).mapToObj(BlockPos::of).forEach(lines::add);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(REACH);
    }
}
