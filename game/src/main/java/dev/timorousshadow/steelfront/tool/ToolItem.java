package dev.timorousshadow.steelfront.tool;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.item.InfoItem;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.TierSortingRegistry;

public class ToolItem extends InfoItem {
    public static final int ROOM = 200_000;
    public static final Map<String, Integer> COST = Map.of("electric_drill", 100, "chainsaw", 100, "angle_grinder", 200, "welding_torch", 4000);
    public static final Set<String> IDS = Set.of("electric_drill", "chainsaw", "angle_grinder", "welding_torch", "multimeter", "pipe_inspector", "laser_rangefinder", "surveyors_level", "core_sampler", "metal_detector",
        "handheld_radio", "crowbar", "bolt_cutters", "paint_sprayer", "stencil_set", "flare_gun", "block_mover", "head_torch", "grappling_hook", "folding_ladder", "label_maker", "tool_belt", "magnet", "flare", "measuring_wheel", "blueprint_tablet");
    public static final String[] COLOURS = {"white", "light_gray", "gray", "black", "brown", "red", "orange", "yellow", "lime", "green", "cyan", "light_blue", "blue", "purple", "magenta", "pink"};
    public static final String SIGNS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!?+-/<>^#*";
    public static final String[] FLARES = {"Red", "Green", "White", "Yellow", "Blue"};
    public static final int[] TINTS = {0xFF3A20, 0x3CF06A, 0xFFF6E0, 0xFFD23C, 0x4AA8FF};
    public final String id;

    public ToolItem(String id, Content.ItemSpec spec) {
        super(spec);
        this.id = id;
    }

    public boolean powered() {
        return COST.containsKey(id);
    }

    public static int power(ItemStack stack) {
        return stack.getTag() == null ? 0 : stack.getTag().getInt("Power");
    }

    public static boolean on(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().getBoolean("On");
    }

    public static String colour(ItemStack stack) {
        return COLOURS[Math.floorMod(stack.getTag() == null ? 5 : stack.getTag().getInt("Colour"), COLOURS.length)];
    }

    public static String sign(ItemStack stack) {
        return String.valueOf(SIGNS.charAt(Math.floorMod(stack.getTag() == null ? 0 : stack.getTag().getInt("Sign"), SIGNS.length())));
    }

    public static int flare(ItemStack stack) {
        return Math.floorMod(stack.getTag() == null ? 0 : stack.getTag().getInt("Flare"), FLARES.length);
    }

    private boolean ready(ItemStack stack) {
        return !powered() || power(stack) >= COST.get(id);
    }

    private boolean suits(BlockState state) {
        return switch (id) {
            case "electric_drill" -> state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_SHOVEL);
            case "chainsaw" -> state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(BlockTags.LEAVES);
            case "angle_grinder" -> state.getSoundType() == SoundType.METAL || state.getSoundType() == SoundType.NETHERITE_BLOCK || state.is(BlockTags.BEACON_BASE_BLOCKS);
            case "crowbar" -> state.is(BlockTags.PLANKS) || state.is(BlockTags.DOORS) || state.is(BlockTags.TRAPDOORS) || state.is(BlockTags.WOODEN_STAIRS) || state.is(BlockTags.WOODEN_SLABS) || state.getSoundType() == SoundType.GLASS || state.is(Content.block("supply_crate"));
            case "bolt_cutters" -> state.is(Blocks.IRON_BARS) || state.is(Blocks.CHAIN) || state.is(BlockTags.FENCES) || state.is(BlockTags.FENCE_GATES);
            default -> false;
        };
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (!ready(stack) || !suits(state)) {
            return 1;
        }
        return switch (id) {
            case "electric_drill" -> 16;
            case "chainsaw" -> 12;
            case "angle_grinder" -> 40;
            case "crowbar" -> 10;
            default -> 100;
        };
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return ready(stack) && suits(state) && TierSortingRegistry.isCorrectTierForDrops(Tiers.DIAMOND, state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (miner instanceof ServerPlayer player) {
            if (powered() && state.getDestroySpeed(level, pos) > 0 && !player.getAbilities().instabuild && ready(stack)) {
                stack.getOrCreateTag().putInt("Power", power(stack) - COST.get(id));
            }
            if (id.equals("chainsaw")) {
                Tools.fell(player, stack, state, pos);
            }
        }
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (id.equals("head_torch")) {
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer player) {
            return Tools.useOn(this, player, context) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (id.equals("head_torch")) {
            if (player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                player.setItemSlot(EquipmentSlot.HEAD, stack.copyWithCount(1));
                stack.shrink(1);
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
            return InteractionResultHolder.pass(stack);
        }
        if (player instanceof ServerPlayer server) {
            return Tools.use(this, server, stack) ? InteractionResultHolder.consume(stack) : InteractionResultHolder.pass(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayer player) {
            Tools.carry(this, player, stack, selected || player.getOffhandItem() == stack);
        }
    }

    @Override
    public boolean canEquip(ItemStack stack, EquipmentSlot slot, Entity entity) {
        return id.equals("head_torch") && slot == EquipmentSlot.HEAD;
    }

    @Override
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return id.equals("head_torch") ? EquipmentSlot.HEAD : null;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return powered() || super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return powered() ? Math.round(13f * power(stack) / ROOM) : super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return powered() ? 0xF2C230 : super.getBarColor(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return on(stack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean moved) {
        return moved || !old.is(now.getItem());
    }

    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack old, ItemStack now) {
        return !old.is(now.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        String more = powered() ? String.format("Power: %,d of %,d FE", power(stack), ROOM) : stack.getTag() == null ? null : switch (id) {
            case "paint_sprayer" -> "Colour: " + colour(stack).replace('_', ' ');
            case "flare_gun" -> "Colour: " + FLARES[flare(stack)].toLowerCase(java.util.Locale.ROOT);
            case "stencil_set" -> "Stencil: " + sign(stack);
            case "label_maker" -> stack.getTag().contains("Text") ? "Label: " + stack.getTag().getString("Text") : null;
            case "handheld_radio" -> "Channel " + (stack.getTag().getInt("Channel") + 1);
            case "block_mover" -> stack.getTag().contains("Held") ? "Carrying: " + Component.translatable("block.steelfront." + stack.getTag().getString("Held")).getString() : null;
            case "magnet" -> on(stack) ? "On" : "Off";
            case "tool_belt" -> stack.getTag().getList("Slots", 10).stream().filter(t -> !ItemStack.of((net.minecraft.nbt.CompoundTag) t).isEmpty()).count() + " of 4 slots used";
            case "blueprint_tablet" -> stack.getTag().contains("Cells") ? stack.getTag().getInt("Count") + " blocks copied" : null;
            default -> null;
        };
        if (more != null) {
            lines.add(Component.literal(more).withStyle(ChatFormatting.YELLOW));
        }
    }
}
