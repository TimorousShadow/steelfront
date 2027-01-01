package dev.timorousshadow.steelfront.industry;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.Steelfront;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import dev.timorousshadow.steelfront.nuclear.ConsoleBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class Industry {
    public enum Kind { SOLAR, WIND, BURNER, BOILER, TURBINE, BATTERY, TANK, PUMP, PUMPJACK, PROCESS, EXTRACTOR, CASK, DEFENSE, RADAR, FARM, COLD, WORKS, GRID, LAB }

    public static class Tank {
        public List<String> fluids = List.of();
        public int capacity = 8000;
        public boolean out;
    }

    public static class Machine {
        public String name, info;
        public Kind kind;
        public int buffer, use, make, flow, in, out;
        public List<Tank> tanks = List.of();
        public Map<String, Integer> fuels = Map.of();

        public boolean gives() {
            return make > 0 || kind == Kind.BATTERY;
        }

        public boolean takes() {
            return use > 0 || kind == Kind.BATTERY;
        }
    }

    public static class Process {
        public String machine;
        public int time;
        public Map<String, Integer> in = Map.of(), out = Map.of(), fluidIn = Map.of(), fluidOut = Map.of();
    }

    public static final Map<String, Machine> MACHINES = Specs.read("machines.json", new TypeToken<LinkedHashMap<String, Machine>>() {}.getType());
    public static final List<Process> PROCESSES = specific(Specs.read("processes.json", new TypeToken<List<Process>>() {}.getType()));
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Steelfront.ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Steelfront.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Steelfront.ID);
    public static final Map<String, RegistryObject<Block>> BLOCK = new LinkedHashMap<>();
    public static final RegistryObject<BlockEntityType<MachineEntity>> MACHINE = ENTITIES.register("machine", () -> BlockEntityType.Builder.of(MachineEntity::new, MACHINES.keySet().stream().map(id -> BLOCK.get(id).get()).toArray(Block[]::new)).build(null));
    public static final RegistryObject<BlockEntityType<ConduitEntity>> CONDUIT = ENTITIES.register("conduit", () -> BlockEntityType.Builder.of(ConduitEntity::new, java.util.stream.Stream.of("overhead_line", "power_cable", "fluid_pipe", "item_tube").map(id -> BLOCK.get(id).get()).toArray(net.minecraft.world.level.block.Block[]::new)).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.nuclear.DisplayEntity>> DISPLAY = ENTITIES.register("status_display", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.nuclear.DisplayEntity::new, BLOCK.get("status_display").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.launch.LaunchEntity>> RAMP = ENTITIES.register("launch_ramp", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.launch.LaunchEntity::new, BLOCK.get("launch_ramp").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.launch.SocketEntity>> SOCKET = ENTITIES.register("launch_socket", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.launch.SocketEntity::new, BLOCK.get("launch_socket").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.launch.DeskEntity>> DESK = ENTITIES.register("launch_desk", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.launch.DeskEntity::new, BLOCK.get("launch_desk").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.tech.ScreenEntity>> SCREEN = ENTITIES.register("info_screen", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.tech.ScreenEntity::new, BLOCK.get("info_screen").get(), BLOCK.get("neon_sign").get(), BLOCK.get("flagpole").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.tech.BigScreenEntity>> BIG_SCREEN = ENTITIES.register("big_screen", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.tech.BigScreenEntity::new, BLOCK.get("big_screen").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.tech.ComputerEntity>> COMPUTER = ENTITIES.register("computer", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.tech.ComputerEntity::new, BLOCK.get("computer").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.trade.CrateEntity>> CRATE = ENTITIES.register("supply_crate", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.trade.CrateEntity::new, BLOCK.get("supply_crate").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.power.PylonEntity>> PYLON = ENTITIES.register("power_pylon", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.power.PylonEntity::new, BLOCK.get("power_pylon").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.trade.ShopEntity>> SHOP = ENTITIES.register("shop_stand", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.trade.ShopEntity::new, BLOCK.get("shop_stand").get()).build(null));
    public static final RegistryObject<BlockEntityType<dev.timorousshadow.steelfront.tech.RackEntity>> RACK = ENTITIES.register("server_rack", () -> BlockEntityType.Builder.of(dev.timorousshadow.steelfront.tech.RackEntity::new, BLOCK.get("server_rack").get()).build(null));
    public static final RegistryObject<MenuType<MachineMenu>> MENU = MENUS.register("machine", () -> IForgeMenuType.create((id, inventory, buf) -> new MachineMenu(id, inventory, buf.readBlockPos())));

    static {
        dev.timorousshadow.steelfront.compat.Drives.join(ENTITIES);
        MACHINES.forEach((id, spec) -> block(id, () -> id.equals("tidal_turbine") || id.equals("underwater_fan") ? new SeaMachineBlock(spec) : new MachineBlock(spec)));
        List<String> ores = Specs.read("ores.json", new TypeToken<List<String>>() {}.getType());
        ores.forEach(id -> block(id, () -> new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.copy(id.startsWith("deepslate") ? net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE : net.minecraft.world.level.block.Blocks.IRON_ORE))));
        BlockBehaviour.Properties concrete = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(4, 30).requiresCorrectToolForDrops().sound(SoundType.STONE);
        block("reinforced_concrete", () -> new Block(concrete));
        block("hazard_concrete", () -> new Block(concrete));
        block("lead_glass", () -> new GlassBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).strength(3, 20)));
        block("control_console", ConsoleBlock::new);
        block("status_display", dev.timorousshadow.steelfront.nuclear.DisplayBlock::new);
        block("warning_siren", () -> new dev.timorousshadow.steelfront.nuclear.WatchBlock(true));
        block("radiation_monitor", () -> new dev.timorousshadow.steelfront.nuclear.WatchBlock(false));
        block("launch_platform", () -> new Block(concrete));
        block("launch_socket", () -> new dev.timorousshadow.steelfront.launch.SocketBlock(concrete));
        block("launch_ramp", dev.timorousshadow.steelfront.launch.RampBlock::new);
        block("launch_desk", dev.timorousshadow.steelfront.launch.DeskBlock::new);
        block("computer", dev.timorousshadow.steelfront.tech.ComputerBlock::new);
        block("info_screen", dev.timorousshadow.steelfront.tech.ScreenBlock::new);
        block("big_screen", dev.timorousshadow.steelfront.tech.BigScreenBlock::new);
        block("server_rack", dev.timorousshadow.steelfront.tech.RackBlock::new);
        block("supply_crate", dev.timorousshadow.steelfront.trade.CrateBlock::new);
        block("shop_stand", dev.timorousshadow.steelfront.trade.ShopBlock::new);
        block("steel_desk", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 0, 16, 16, 16), 0));
        block("sick_bay_bed", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(1, 0, 0, 15, 9, 16), 0));
        block("operating_table", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(1, 0, 0, 15, 14, 16), 0));
        block("decon_shower", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 0, 16, 2, 16), 0));
        for (String colour : List.of("white", "grey", "red", "blue", "green", "yellow")) {
            block("panel_" + colour, () -> new Block(concrete));
        }
        block("runway_light", dev.timorousshadow.steelfront.air.RunwayLight::new);
        block("race_ring", dev.timorousshadow.steelfront.air.GateBlock::new);
        block("lighthouse", () -> new dev.timorousshadow.steelfront.sea.LightBlock(Block.box(1, 0, 1, 15, 30, 15), true));
        block("buoy", () -> new dev.timorousshadow.steelfront.sea.LightBlock(Block.box(3, 0, 3, 13, 17, 13), false));
        block("railway_signal", dev.timorousshadow.steelfront.sea.SignalBlock::new);
        block("overhead_line", () -> new ConduitBlock(Links.Type.POWER));
        block("fusion_magnet", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(1, 0, 1, 15, 14, 15), 0));
        block("reactor_simulator", dev.timorousshadow.steelfront.nuclear.ReactorBlock::new);
        block("power_pylon", dev.timorousshadow.steelfront.power.PylonBlock::new);
        block("conveyor_belt", dev.timorousshadow.steelfront.works.ConveyorBlock::new);
        block("office_chair", () -> new dev.timorousshadow.steelfront.build.SeatBlock(Block.box(2, 0, 2, 14, 16, 14), 0.3));
        block("light_panel", () -> new dev.timorousshadow.steelfront.build.PanelBlock(0, 2, 15));
        block("catwalk", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 14, 0, 16, 16, 16), 0));
        block("blast_door", () -> new dev.timorousshadow.steelfront.build.SlideBlock(40, 1200, 14, false, 6));
        block("sliding_gate", () -> new dev.timorousshadow.steelfront.build.SlideBlock(5, 12, 4, false, 2));
        block("keycard_door", () -> new dev.timorousshadow.steelfront.build.SlideBlock(8, 30, 3, true, 3));
        block("keycard_hatch", dev.timorousshadow.steelfront.build.HatchBlock::new);
        block("steam_drive", dev.timorousshadow.steelfront.compat.Drives::make);
        block("lift_platform", () -> new dev.timorousshadow.steelfront.build.LiftBlock(false));
        block("vehicle_lift", () -> new dev.timorousshadow.steelfront.build.LiftBlock(true));
        block("kitchen_sink", () -> new dev.timorousshadow.steelfront.build.FixtureBlock(Block.box(0, 0, 1, 16, 15, 16), false));
        block("wash_basin", () -> new dev.timorousshadow.steelfront.build.FixtureBlock(Block.box(0, 0, 1, 16, 15, 16), false));
        block("bathtub", () -> new dev.timorousshadow.steelfront.build.FixtureBlock(Block.box(0, 0, 0, 16, 11, 16), false));
        block("bunk_bed", () -> new dev.timorousshadow.steelfront.build.FixtureBlock(Block.box(0, 0, 0, 16, 24, 16), true));
        block("tunnel_support", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 13, 5, 16, 16, 11), 0));
        block("steel_beam", () -> new dev.timorousshadow.steelfront.build.BeamBlock(2, 1));
        block("corrugated_roof", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 0, 16, 2, 16), 0));
        block("filing_cabinet", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(2, 0, 1, 14, 16, 15), 0));
        block("whiteboard", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 13, 16, 16, 16), 0));
        block("kitchen_cupboard", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 1, 16, 16, 16), 0));
        block("kitchen_table", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 0, 16, 15, 16), 0));
        block("toilet", () -> new dev.timorousshadow.steelfront.build.SeatBlock(Block.box(3, 0, 2, 13, 16, 16), 0.25));
        block("barbed_fence", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 0, 16, 16, 16), 0));
        block("road_barrier", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 0, 16, 14, 16), 0));
        block("desk_lamp", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(5, 0, 2, 11, 11, 12), 13));
        block("rusty_plate", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 0, 16, 16, 16), 0));
        block("rusty_beam", () -> new dev.timorousshadow.steelfront.build.BeamBlock(3, 1));
        block("broken_light", () -> new dev.timorousshadow.steelfront.build.PanelBlock(1, 3, 0));
        block("gutted_machine", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 0, 16, 16, 16), 0));
        block("cut_cable", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(6, 0, 3, 10, 3, 16), 0));
        block("faction_vault", () -> new dev.timorousshadow.steelfront.faction.GuardBlock(true));
        block("guard_post", () -> new dev.timorousshadow.steelfront.faction.GuardBlock(false));
        block("cash_machine", dev.timorousshadow.steelfront.economy.CashBlock::new);
        block("inventory_terminal", dev.timorousshadow.steelfront.tech.TerminalBlock::new);
        block("mob_repulsor", dev.timorousshadow.steelfront.world.RepulsorBlock::new);
        block("motion_sensor", dev.timorousshadow.steelfront.tech.SensorBlock::new);
        block("speaker", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(3, 2, 8, 13, 14, 16), 0));
        block("firewall_unit", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(1, 0, 1, 15, 8, 15), 3));
        block("decoy_server", () -> new dev.timorousshadow.steelfront.tech.DecorBlock(Block.box(0, 0, 0, 16, 16, 16), 0));
        block("neon_sign", () -> new dev.timorousshadow.steelfront.build.SignBlock(false));
        block("flagpole", () -> new dev.timorousshadow.steelfront.build.SignBlock(true));
        for (net.minecraft.world.item.DyeColor c : net.minecraft.world.item.DyeColor.values()) {
            block("curtain_" + c.getName(), dev.timorousshadow.steelfront.build.CurtainBlock::new);
        }
        block("signal_cable", () -> new ConduitBlock(Links.Type.SIGNAL));
        block("power_cable", () -> new ConduitBlock(Links.Type.POWER));
        block("fluid_pipe", () -> new ConduitBlock(Links.Type.FLUID));
        block("item_tube", () -> new ConduitBlock(Links.Type.ITEM));
    }

    private static List<Process> specific(List<Process> list) {
        return list.stream().sorted(java.util.Comparator.comparingInt((Process p) -> -p.in.size() - p.fluidIn.size())).toList();
    }

    private Industry() {
    }

    private static void block(String id, java.util.function.Supplier<Block> make) {
        BLOCK.put(id, BLOCKS.register(id, make));
    }

    public static void items() {
        BLOCK.forEach((id, block) -> Content.item(id, () -> id.equals("buoy") ? new net.minecraft.world.item.PlaceOnWaterBlockItem(block.get(), new Item.Properties()) : new BlockItem(block.get(), new Item.Properties())));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        Fluids.register(bus);
    }
}
