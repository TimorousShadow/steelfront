package dev.timorousshadow.steelfront.bomb;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.client.ClientItems;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class BombItem extends Item {
    private final String id;
    private final Specs.Bomb spec;

    public BombItem(String id) {
        super(new Properties().stacksTo(Specs.BOMBS.get(id).stack));
        this.id = id;
        spec = Specs.BOMBS.get(id);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!spec.kind.equals("THROW")) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle();
            BombEntity.create(level, id, player.getEyePosition().add(look.scale(0.5)), look.scale(0.85).add(0, 0.12, 0).add(player.getDeltaMovement().multiply(1, 0, 1)), player);
            level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), Content.sound("pin"), SoundSource.PLAYERS, 1, 1);
            player.getCooldowns().addCooldown(this, 16);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (spec.kind.equals("THROW")) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (!level.isClientSide) {
            Vec3 at = context.getClickLocation().add(Vec3.atLowerCornerOf(context.getClickedFace().getNormal()).scale(0.26));
            BombEntity bomb = BombEntity.create(level, id, at, Vec3.ZERO, context.getPlayer());
            bomb.setYRot(context.getRotation());
            level.playSound(null, at.x, at.y, at.z, Content.sound("release"), SoundSource.PLAYERS, 1, 1);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("steelfront.bomb.armed", spec.fuse / 20), true);
                if (!context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal(spec.info).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ClientItems.attach(consumer);
    }
}
