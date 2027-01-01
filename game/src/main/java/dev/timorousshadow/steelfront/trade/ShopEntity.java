package dev.timorousshadow.steelfront.trade;

import dev.timorousshadow.steelfront.industry.Industry;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ShopEntity extends BlockEntity {
    public static final int ROOM = 1728;
    public UUID owner;
    public String name = "";
    public ItemStack item = ItemStack.EMPTY;
    public int lot = 1, stock, held;
    public boolean linked;
    public UUID team;
    public String teamName = "";
    public long price = 10;

    public ShopEntity(BlockPos pos, BlockState state) {
        super(Industry.SHOP.get(), pos, state);
    }

    public BlockPos chest() {
        return worldPosition.below();
    }

    public Container box() {
        return linked && level != null ? Shops.box(level, chest()) : null;
    }

    public int total() {
        return stock + held;
    }

    public void refresh() {
        Container box = box();
        int now = 0;
        for (int i = 0; box != null && !item.isEmpty() && i < box.getContainerSize(); i++) {
            now += ItemStack.isSameItemSameTags(box.getItem(i), item) ? box.getItem(i).getCount() : 0;
        }
        if (now != held || linked && box == null) {
            held = now;
            linked &= box != null;
            share();
        }
    }

    public void take(int count) {
        int first = Math.min(stock, count);
        stock -= first;
        Container box = box();
        int left = count - first;
        for (int i = 0; box != null && left > 0 && i < box.getContainerSize(); i++) {
            if (ItemStack.isSameItemSameTags(box.getItem(i), item)) {
                left -= box.removeItem(i, left).getCount();
            }
        }
        if (box != null) {
            box.setChanged();
        }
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
        tag.putBoolean("Linked", linked);
        tag.putInt("Held", held);
        if (team != null) {
            tag.putUUID("Team", team);
            tag.putString("TeamName", teamName);
        }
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
        linked = tag.getBoolean("Linked");
        held = tag.getInt("Held");
        team = tag.hasUUID("Team") ? tag.getUUID("Team") : null;
        teamName = tag.getString("TeamName");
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
