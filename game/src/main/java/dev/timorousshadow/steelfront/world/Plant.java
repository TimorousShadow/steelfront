package dev.timorousshadow.steelfront.world;

import com.google.gson.Gson;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.industry.ConduitBlock;
import dev.timorousshadow.steelfront.industry.Fluids;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.nuclear.Core;
import dev.timorousshadow.steelfront.nuclear.DisplayEntity;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Plant {
    public static class Stock {
        public int[] at;
        public int energy;
        public Map<String, String> items = Map.of();
        public List<List<String>> fluids = List.of();
        public List<String> rods = List.of(), text = List.of();
        public int mode;
        public List<int[]> rules = List.of();
        public double hold;
    }

    public static class Net {
        public String kind;
        public int[] from;
        public int ends;
    }

    public static class Thing {
        public double[] at;
        public String nbt, vehicle, npc;
        public float yaw, rotor;
    }

    public static class Plan {
        public int[] size, gate;
        public int down;
        public List<String> palette;
        public int[] runs;
        public List<Stock> stock;
        public List<Net> nets;
        public List<Thing> things = List.of();
        public boolean floating;
    }

    private static final Map<String, Plan> PLANS = new java.util.HashMap<>();

    private Plant() {
    }

    public static Plan plan() {
        return null;
    }

    public static Plan plan(String name) {
        return null;
    }

    public static BlockPos origin(ServerLevel level, BlockPos gate) {
        return null;
    }

    public static void build(ServerLevel level, BlockPos origin, boolean running) {
    }

    public static void build(ServerLevel level, BlockPos origin, Plan p, boolean running) {
    }

    private static ItemStack item(String text) {
        return null;
    }

    private static void stock(BlockEntity be, Stock s, boolean running) {
    }

    private static void warm(ReactorEntity reactor, double power) {
    }

    private static int start(CommandSourceStack source, boolean running) throws CommandSyntaxException {
        return 0;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
