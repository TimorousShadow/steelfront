package dev.timorousshadow.steelfront.essentials;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.faction.Ranks;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class Shortcuts {
    private static final class Bench extends CraftingMenu {
        Bench(int id, Inventory mine, Player player) {
            super(id, mine, ContainerLevelAccess.create(player.level(), player.blockPosition()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private Shortcuts() {
    }

    public static GameType mode(String said) {
        return null;
    }

    private static String change(ServerPlayer by, ServerPlayer to, GameType mode) {
        return null;
    }

    private static void same(CommandDispatcher<CommandSourceStack> d, String target, String... names) {
    }

    private static String top(ServerPlayer p) {
        return null;
    }

    private static String hat(ServerPlayer p) {
        return null;
    }

    private static String near(ServerPlayer p) {
        return null;
    }

    public static void register(CommandDispatcher<CommandSourceStack> d) {
    }
}
