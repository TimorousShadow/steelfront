package dev.timorousshadow.steelfront.item;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.ballistics.RoundEntity;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.client.ClientItems;
import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class GunItem extends Item {
    public final Specs.Gun spec;

    public GunItem(Specs.Gun spec) {
        super(new Properties().stacksTo(1));
        this.spec = spec;
    }

    public static int ammo(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt("Ammo") : 0;
    }

    public static int reloading(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt("Reload") : 0;
    }

    public String mode(ItemStack stack) {
        return spec.modes.get((stack.hasTag() ? stack.getTag().getInt("Mode") : 0) % spec.modes.size());
    }

    public boolean fits(ItemStack stack) {
        if (stack.is(Content.item(Specs.ROUNDS.get(spec.round).item))) {
            return true;
        }
        return spec.round.equals("ball_556") && stack.hasTag() && stack.getTag().getString("AmmoId").equals("tacz:556x45")
            && String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem())).equals("tacz:ammo");
    }

    public int reserve(Player player) {
        return player.getInventory().clearOrCountMatchingItems(this::fits, 0, player.inventoryMenu.getCraftSlots());
    }

    public float interval() {
        return 1200f / spec.rpm;
    }

    public void fire(ServerPlayer player, ItemStack stack, boolean aiming) {
    }

    public void beginReload(ServerPlayer player, ItemStack stack) {
    }

    public void nextMode(ServerPlayer player, ItemStack stack) {
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        int left = reloading(stack);
        if (level.isClientSide || left == 0 || !(entity instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag tag = stack.getOrCreateTag();
        if (!selected) {
            tag.putInt("Reload", 0);
            return;
        }
        tag.putInt("Reload", left - 1);
        if (left == spec.reload / 3) {
            play(player, Content.MAG_IN.get(), 0.9f);
        }
        if (left == 1) {
            int need = spec.magazine - tag.getInt("Ammo");
            int got = player.getAbilities().instabuild ? need : player.getInventory().clearOrCountMatchingItems(this::fits, need, player.inventoryMenu.getCraftSlots());
            tag.putInt("Ammo", tag.getInt("Ammo") + got);
        }
    }

    private static void play(Player player, SoundEvent sound, float volume) {
        player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), sound, SoundSource.PLAYERS, volume, 1);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack from, ItemStack to, boolean slotChanged) {
        return slotChanged || from.getItem() != to.getItem();
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return true;
    }

    @Override
    public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState state, Level level, net.minecraft.core.BlockPos pos, Player player) {
        return false;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ClientItems.attach(consumer);
    }
}
