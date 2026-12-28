package dev.timorousshadow.steelfront.body;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.item.InfoItem;
import dev.timorousshadow.steelfront.medical.MedicalItem;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class BodyItem extends InfoItem {
    public static final Set<String> IDS = Set.of("isotope_therapy", "canteen", "water_filter", "stretcher", "defibrillator", "saline_bag", "antibiotics", "antiseptic_spray", "burn_cream", "eye_wash", "radiation_blocker", "chelation_kit",
        "vitamin_tablets", "oxygen_bottle", "surgical_kit", "cast", "medical_scanner", "triage_tag", "crutches", "thermal_blanket", "hand_warmer", "painkillers");
    private static final Set<String> INSTANT = Set.of("stretcher", "defibrillator", "triage_tag", "medical_scanner", "water_filter");
    private static final Set<String> PASSIVE = Set.of("crutches", "oxygen_bottle");
    private static final Map<String, Integer> SLOW = Map.of("surgical_kit", 160, "chelation_kit", 120, "cast", 80, "saline_bag", 60);
    public static final int CHARGE = 100_000, JOLT = 20_000, AIR = 300, DRINKS = 4;
    public static final String[] TAGS = {"Green", "Yellow", "Red"};
    public final String id;

    public BodyItem(String id, Content.ItemSpec spec) {
        super(spec);
        this.id = id;
    }

    public static int count(ItemStack stack, String key) {
        return stack.getTag() == null ? 0 : stack.getTag().getInt(key);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() instanceof ServerPlayer player && Body.useOn(this, player, context)) {
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (PASSIVE.contains(id)) {
            return InteractionResultHolder.pass(stack);
        }
        if (id.equals("canteen") && Body.water(level, player) || INSTANT.contains(id)) {
            if (player instanceof ServerPlayer server) {
                Body.use(this, server, server, stack);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (id.equals("canteen") && count(stack, "Drinks") == 0) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("Empty. Use it at water to fill it."), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (INSTANT.contains(id) && target instanceof Player) {
            if (player instanceof ServerPlayer medic && target instanceof ServerPlayer patient) {
                Body.use(this, medic, patient, player.getItemInHand(hand));
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return PASSIVE.contains(id) || INSTANT.contains(id) ? 0 : SLOW.getOrDefault(id, 32);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return id.equals("canteen") ? UseAnim.DRINK : id.equals("antibiotics") || id.equals("vitamin_tablets") || id.equals("painkillers") ? UseAnim.EAT : UseAnim.BRUSH;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof ServerPlayer medic) {
            Body.use(this, medic, id.equals("canteen") ? medic : (ServerPlayer) MedicalItem.patient(medic), stack);
        }
        return stack;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return id.equals("canteen") || id.equals("oxygen_bottle") || id.equals("defibrillator") || super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return switch (id) {
            case "canteen" -> Math.round(13f * count(stack, "Drinks") / DRINKS);
            case "oxygen_bottle" -> Math.round(13f * count(stack, "Air") / AIR);
            case "defibrillator" -> Math.round(13f * count(stack, "Power") / CHARGE);
            default -> super.getBarWidth(stack);
        };
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return switch (id) {
            case "canteen" -> count(stack, "Dirty") > 0 ? 0x9A8A4A : 0x4AA3FF;
            case "oxygen_bottle" -> 0x9FE8F0;
            case "defibrillator" -> 0xF2C230;
            default -> super.getBarColor(stack);
        };
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean moved) {
        return moved || !old.is(now.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        String more = switch (id) {
            case "canteen" -> count(stack, "Drinks") == 0 ? "Empty" : count(stack, "Drinks") + " drinks, " + (count(stack, "Dirty") > 0 ? "dirty" : "clean");
            case "oxygen_bottle" -> "Air left: " + count(stack, "Air") / 60 + " min " + count(stack, "Air") % 60 + " s";
            case "defibrillator" -> count(stack, "Power") / JOLT + " uses left";
            case "triage_tag" -> "Colour: " + TAGS[count(stack, "Tag") % 3];
            default -> null;
        };
        if (more != null) {
            lines.add(Component.literal(more).withStyle(ChatFormatting.YELLOW));
        }
    }
}
