package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.item.InfoItem;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class LinkItem extends InfoItem {
    public static final Set<String> IDS = Set.of("remote_control", "base_tablet");
    private final boolean tablet;

    public LinkItem(String id, Content.ItemSpec spec) {
        super(spec);
        tablet = id.equals("base_tablet");
    }

    private static void tell(Player p, String text) {
        p.displayClientMessage(Component.literal(text), true);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockEntity be = context.getLevel().getBlockEntity(context.getClickedPos());
        if (!(tablet ? be instanceof ComputerEntity : be instanceof MachineEntity m && Computing.switchable(m))) {
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer p) {
            if (!Computing.mayUse(p, be.getBlockPos())) {
                tell(p, "This isn't yours");
            } else {
                CompoundTag tag = context.getItemInHand().getOrCreateTag();
                tag.putLong("At", be.getBlockPos().asLong());
                tag.putString("Level", p.level().dimension().location().toString());
                tell(p, tablet ? "Linked to this computer" : "Linked to this machine");
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            CompoundTag tag = stack.getTag();
            BlockPos at = tag != null && tag.contains("At") ? BlockPos.of(tag.getLong("At")) : null;
            if (at == null) {
                tell(p, tablet ? "Use it on a computer first" : "Use it on a machine first");
            } else if (!level.dimension().location().toString().equals(tag.getString("Level")) || !level.isLoaded(at)) {
                tell(p, "No signal");
            } else if (!Computing.mayUse(p, at)) {
                tell(p, "You no longer have access");
            } else if (!tablet && level.getBlockEntity(at) instanceof MachineEntity m) {
                m.off = !m.off;
                m.setChanged();
                level.playSound(null, p.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.4f, 1.4f);
                tell(p, m.spec.name + (m.off ? " switched off" : " switched on"));
            } else if (tablet && level.getBlockEntity(at) instanceof ComputerEntity c) {
                p.sendSystemMessage(Component.literal("Base: " + c.running + " of " + c.machines + " machines running" + (c.alert ? ", ALARM" : "")));
                p.sendSystemMessage(Component.literal("Power: made " + c.made + ", used " + c.used + " FE/t" + (c.room > 0 ? ", batteries " + Math.round(c.charge() * 100) + "%" : "")));
                if (c.units > 0) {
                    p.sendSystemMessage(Component.literal("Hottest core: " + c.heat + " \u00B0C"));
                }
            } else {
                tell(p, "Nothing there any more");
            }
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
