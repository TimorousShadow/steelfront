package dev.timorousshadow.steelfront.relic;

import dev.timorousshadow.steelfront.Content;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class RelicItem extends Item {
    private static final String[][] LIST = {
        {"mjolnir", "Mjolnir", "Use: throw it. Sneak and use: set it down. Only devs can lift it."},
        {"gungnir", "Gungnir", "Use: throw it at what you look at. It never misses."},
        {"excalibur", "Excalibur", "Every swing sends out a wave of light."},
        {"poseidon_trident", "Trident of Poseidon", "Use: raise a wave. Hold it to breathe and swim fast."},
        {"gravity_gauntlet", "Gravity gauntlet", "Use: grab, then throw. Sneak and use: let go."},
        {"black_hole_orb", "Black hole orb", "Use: opens a black hole where you look."},
        {"meteor_staff", "Meteor staff", "Use: drops a meteor where you look."},
        {"ban_hammer", "Ban hammer", "Hit a player to launch them, then decide in the staff menu."},
        {"aegis_core", "Aegis core", "Use: suit up, then fire. Sneak and use: take the suit off."},
        {"icarus_wings", "Icarus wings", "Use: put them on or take them off. Double jump to fly."},
        {"hermes_boots", "Hermes boots", "Use: on or off. Run on water and up walls."},
        {"helm_of_hades", "Helm of Hades", "Use: vanish or come back. Other staff still see you."},
        {"storm_cloak", "Storm cloak", "Use: on or off. Lightning answers whoever hits you."},
        {"titan_belt", "Titan belt", "Use: giant, tiny, then normal."},
        {"time_stopper", "Time stopper", "Use: stop time within 32 blocks for 10 seconds."},
        {"portal_ring", "Portal ring", "Sneak and use: pick a player. Use: open the doorway."},
        {"weather_orb", "Weather orb", "Use: change the weather. Sneak and use: change the time."},
        {"midas_glove", "Midas glove", "Use: turns blocks to gold for 15 seconds."},
        {"rewind_watch", "Rewind watch", "Use: undo the last 30 seconds of damage around you."},
        {"dragon_whistle", "Dragon whistle", "Use: call your dragon. While riding: breathe fire. Sneak and use: send it away."}};

    public final String id;
    private final String name, info;

    public RelicItem(String id, String name, String info) {
        super(new Properties().stacksTo(1).fireResistant());
        this.id = id;
        this.name = name;
        this.info = info;
    }

    public static void register() {
        for (String[] each : LIST) {
            Content.relic(each[0], () -> new RelicItem(each[0], each[1], each[2]));
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(name).withStyle(ChatFormatting.GOLD);
    }

    @Override
    public String getDescriptionId() {
        return name;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal(info).withStyle(ChatFormatting.GRAY));
        lines.add(Component.literal("12 more powers on your keys while you hold it").withStyle(ChatFormatting.GRAY));
        String hold = stack.hasTag() && stack.getTag().contains("Lent") ? "Lent to " + stack.getTag().getString("Lent")
            : stack.hasTag() && stack.getTag().getBoolean("Earned") ? "Yours \u2014 earned"
            : id.equals("icarus_wings") ? "Craft your own to fly" : "Devs only";
        lines.add(Component.literal(hold).withStyle(ChatFormatting.DARK_AQUA));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            Relics.use(p, id, stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (entity instanceof ServerPlayer p && id.equals("excalibur")) {
            Relics.swing(p);
        }
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayer p) {
            Relics.carry(p, this, stack, selected);
        }
    }

    @Override
    public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        player.inventoryMenu.sendAllDataToRemote();
        return false;
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        entity.discard();
        return true;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        dev.timorousshadow.steelfront.client.ClientItems.attach(consumer);
    }
}
