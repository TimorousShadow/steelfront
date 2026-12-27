package dev.timorousshadow.steelfront.trade;

import dev.timorousshadow.steelfront.industry.Industry;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ShopEntity extends BlockEntity {
    public static final int ROOM = 1728;
    public UUID owner;
    public String name = "";
    public ItemStack item = ItemStack.EMPTY;
    public int lot = 1, stock;
    public long price = 10;

    public ShopEntity(BlockPos pos, BlockState state) {
        super(Industry.SHOP.get(), pos, state);
    }

    public void share() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        tag.putString("Name", name);
        tag.put("Item", item.save(new CompoundTag()));
        tag.putInt("Lot", lot);
        tag.putInt("Stock", stock);
        tag.putLong("Price", price);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        name = tag.getString("Name");
        item = ItemStack.of(tag.getCompound("Item"));
        lot = Math.max(1, tag.getInt("Lot"));
        stock = tag.getInt("Stock");
        price = Math.max(1, tag.getLong("Price"));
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
