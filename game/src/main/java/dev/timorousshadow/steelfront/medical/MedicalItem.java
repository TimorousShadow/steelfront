package dev.timorousshadow.steelfront.medical;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.item.InfoItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MedicalItem extends InfoItem {
    public final Medical.Care care;

    public MedicalItem(String id, Content.ItemSpec spec) {
        super(spec);
        care = Medical.CARE.get(id);
    }

    public static Player patient(Player medic) {
        if (medic.isShiftKeyDown()) {
            return medic;
        }
        Vec3 eye = medic.getEyePosition();
        Vec3 reach = medic.getViewVector(1).scale(3);
        var hit = ProjectileUtil.getEntityHitResult(medic, eye, eye.add(reach), medic.getBoundingBox().expandTowards(reach).inflate(1), e -> e instanceof Player p && !p.isSpectator(), 9);
        return hit == null ? medic : (Player) hit.getEntity();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!care.self() && player.isShiftKeyDown()) {
            if (player instanceof ServerPlayer donor) {
                dev.timorousshadow.steelfront.body.Body.donate(donor, stack);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!care.self() && patient(player) == player) {
            player.displayClientMessage(Component.literal("Aim at a teammate within 3 blocks"), true);
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> lines, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        if (!care.self()) {
            lines.add(Component.literal(stack.getTag() != null && stack.getTag().contains("Blood") ? "Type " + stack.getTag().getString("Blood") : "Type O-, fits everyone").withStyle(net.minecraft.ChatFormatting.YELLOW));
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return care.ticks();
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BRUSH;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        if (!level.isClientSide && left % 16 == 8) {
            level.playSound(null, user.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.4f, 1.4f);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof ServerPlayer medic) {
            ServerPlayer patient = (ServerPlayer) patient(medic);
            if (patient == medic && !care.self()) {
                medic.displayClientMessage(Component.literal("Your patient moved away"), true);
            } else if (!care.self() && !dev.timorousshadow.steelfront.body.Body.transfuse(medic, patient, stack)) {
                medic.getCooldowns().addCooldown(this, 20);
            } else if (!Injuries.treat(care, patient)) {
                medic.displayClientMessage(Component.literal("Nothing to treat with this"), true);
            } else {
                if (patient != medic) {
                    dev.timorousshadow.steelfront.quest.Progress.treated(medic, patient);
                    medic.displayClientMessage(Component.literal("Treated " + patient.getGameProfile().getName()), true);
                    patient.displayClientMessage(Component.literal(medic.getGameProfile().getName() + " treated you"), true);
                }
                if (!medic.getAbilities().instabuild) {
                    if (stack.isDamageableItem()) {
                        stack.hurtAndBreak(1, medic, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
                    } else {
                        stack.shrink(1);
                    }
                }
                medic.getCooldowns().addCooldown(this, 20);
            }
        }
        return stack;
    }
}
