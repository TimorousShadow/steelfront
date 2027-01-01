package dev.timorousshadow.steelfront;

import dev.timorousshadow.steelfront.bomb.BombEntity;
import dev.timorousshadow.steelfront.gear.Gear;
import dev.timorousshadow.steelfront.gear.GearItem;
import dev.timorousshadow.steelfront.bomb.BombItem;
import dev.timorousshadow.steelfront.nuclear.ReactorBlock;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import dev.timorousshadow.steelfront.nuclear.TabletItem;
import dev.timorousshadow.steelfront.ballistics.RoundEntity;
import dev.timorousshadow.steelfront.item.GunItem;
import dev.timorousshadow.steelfront.item.InfoItem;
import dev.timorousshadow.steelfront.item.VehicleKitItem;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.world.FabricatorBlock;
import dev.timorousshadow.steelfront.world.FabricatorMenu;
import com.google.gson.reflect.TypeToken;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class Content {
    public static class ItemSpec {
        public String name, info;
        public int stack = 64, uses, food;
        public float sat;
        public boolean drink;
    }

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Steelfront.ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Steelfront.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Steelfront.ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Steelfront.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Steelfront.ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Steelfront.ID);

    public static final Map<String, ItemSpec> ITEM_SPECS = Specs.read("items.json", new TypeToken<LinkedHashMap<String, ItemSpec>>() {}.getType());
    public static final Map<String, RegistryObject<Item>> ITEM = new LinkedHashMap<>();
    public static final Map<String, RegistryObject<EntityType<VehicleEntity>>> VEHICLE = new LinkedHashMap<>();

    public static final ResourceKey<DamageType> SHOT = damage("shot");
    public static final ResourceKey<DamageType> CRUSHED = damage("crushed");
    public static final ResourceKey<DamageType> SPALL = damage("spall");
    public static final ResourceKey<DamageType> RADIATION = damage("radiation");
    public static final ResourceKey<DamageType> THERMAL = damage("thermal");
    private static final Map<String, RegistryObject<SoundEvent>> SOUND = new LinkedHashMap<>();

    public static final RegistryObject<SoundEvent> CANNON = register("cannon");
    public static final RegistryObject<SoundEvent> COAX = register("coax");
    public static final RegistryObject<SoundEvent> BREECH = register("breech");
    public static final RegistryObject<SoundEvent> HATCH = register("hatch");
    public static final RegistryObject<SoundEvent> POUR = register("pour");
    public static final RegistryObject<SoundEvent> RATCHET = register("ratchet");
    public static final RegistryObject<SoundEvent> PENETRATE = register("penetrate");
    public static final RegistryObject<SoundEvent> RIFLE = register("rifle");
    public static final RegistryObject<SoundEvent> DRY = register("dry");
    public static final RegistryObject<SoundEvent> MAG_OUT = register("mag_out");
    public static final RegistryObject<SoundEvent> MAG_IN = register("mag_in");

    public static final RegistryObject<EntityType<RoundEntity>> ROUND = ENTITIES.register("round", () -> EntityType.Builder.<RoundEntity>of(RoundEntity::new, MobCategory.MISC)
        .sized(0.1f, 0.1f).clientTrackingRange(16).updateInterval(200).setShouldReceiveVelocityUpdates(false).fireImmune().noSave().build("round"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.world.NpcEntity>> NPC = ENTITIES.register("npc", () -> EntityType.Builder.<dev.timorousshadow.steelfront.world.NpcEntity>of(dev.timorousshadow.steelfront.world.NpcEntity::new, MobCategory.MISC)
        .sized(0.6f, 1.8f).clientTrackingRange(6).updateInterval(20).build(Steelfront.ID + ":npc"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.build.SeatEntity>> SEAT = ENTITIES.register("seat", () -> EntityType.Builder.<dev.timorousshadow.steelfront.build.SeatEntity>of(dev.timorousshadow.steelfront.build.SeatEntity::new, MobCategory.MISC)
        .sized(0.2f, 0.1f).clientTrackingRange(6).updateInterval(20).noSummon().build(Steelfront.ID + ":seat"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.robot.RobotEntity>> ROBOT = ENTITIES.register("robot", () -> EntityType.Builder.<dev.timorousshadow.steelfront.robot.RobotEntity>of(dev.timorousshadow.steelfront.robot.RobotEntity::new, MobCategory.MISC)
        .sized(0.6f, 1.55f).clientTrackingRange(8).updateInterval(3).build(Steelfront.ID + ":robot"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.world.RotorEntity>> ROTOR = ENTITIES.register("rotor", () -> EntityType.Builder.<dev.timorousshadow.steelfront.world.RotorEntity>of(dev.timorousshadow.steelfront.world.RotorEntity::new, MobCategory.MISC)
        .sized(1, 1).fireImmune().clientTrackingRange(16).updateInterval(40).build(Steelfront.ID + ":rotor"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.scout.DroneEntity>> DRONE = ENTITIES.register("recon_drone", () -> EntityType.Builder.<dev.timorousshadow.steelfront.scout.DroneEntity>of(dev.timorousshadow.steelfront.scout.DroneEntity::new, MobCategory.MISC)
        .sized(0.9f, 0.5f).clientTrackingRange(12).updateInterval(1).build("recon_drone"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.air.ParcelEntity>> PARCEL = ENTITIES.register("parcel", () -> EntityType.Builder.<dev.timorousshadow.steelfront.air.ParcelEntity>of(dev.timorousshadow.steelfront.air.ParcelEntity::new, MobCategory.MISC)
        .sized(0.98f, 0.98f).clientTrackingRange(12).updateInterval(1).build("parcel"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.world.GraveEntity>> GRAVE = ENTITIES.register("grave", () -> EntityType.Builder.<dev.timorousshadow.steelfront.world.GraveEntity>of(dev.timorousshadow.steelfront.world.GraveEntity::new, MobCategory.MISC)
        .sized(0.8f, 0.85f).fireImmune().noSave().clientTrackingRange(6).updateInterval(20).build("grave"));
    public static final Map<String, RegistryObject<Item>> RELIC = new LinkedHashMap<>();
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.relic.RelicEntity>> RELIC_ENTITY = ENTITIES.register("relic", () -> EntityType.Builder.<dev.timorousshadow.steelfront.relic.RelicEntity>of(dev.timorousshadow.steelfront.relic.RelicEntity::new, MobCategory.MISC)
        .sized(0.8f, 0.8f).fireImmune().noSave().noSummon().clientTrackingRange(16).updateInterval(1).build("relic"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.relic.DragonEntity>> DRAGON = ENTITIES.register("relic_dragon", () -> EntityType.Builder.<dev.timorousshadow.steelfront.relic.DragonEntity>of(dev.timorousshadow.steelfront.relic.DragonEntity::new, MobCategory.MISC)
        .sized(2.6f, 2.4f).fireImmune().noSave().noSummon().clientTrackingRange(16).updateInterval(2).build("relic_dragon"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.god.GodEntity>> GOD = ENTITIES.register("osiris", () -> EntityType.Builder.<dev.timorousshadow.steelfront.god.GodEntity>of(dev.timorousshadow.steelfront.god.GodEntity::new, MobCategory.MISC)
        .sized(7f, 22f).fireImmune().noSave().noSummon().clientTrackingRange(16).updateInterval(1).build("osiris"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.god.PillarEntity>> PILLAR = ENTITIES.register("god_pillar", () -> EntityType.Builder.<dev.timorousshadow.steelfront.god.PillarEntity>of(dev.timorousshadow.steelfront.god.PillarEntity::new, MobCategory.MISC)
        .sized(2.4f, 9f).fireImmune().noSave().noSummon().clientTrackingRange(12).updateInterval(1).build("god_pillar"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.god.GuardEntity>> GUARD = ENTITIES.register("sand_guard", () -> EntityType.Builder.<dev.timorousshadow.steelfront.god.GuardEntity>of(dev.timorousshadow.steelfront.god.GuardEntity::new, MobCategory.MISC)
        .sized(0.8f, 2.2f).fireImmune().noSave().noSummon().clientTrackingRange(8).updateInterval(1).build("sand_guard"));
    public static final RegistryObject<EntityType<BombEntity>> BOMB = ENTITIES.register("bomb", () -> EntityType.Builder.<BombEntity>of(BombEntity::new, MobCategory.MISC)
        .sized(0.5f, 0.4f).clientTrackingRange(14).updateInterval(1).fireImmune().build("bomb"));
    public static final RegistryObject<EntityType<dev.timorousshadow.steelfront.launch.MissileEntity>> MISSILE = ENTITIES.register("missile", () -> EntityType.Builder.<dev.timorousshadow.steelfront.launch.MissileEntity>of(dev.timorousshadow.steelfront.launch.MissileEntity::new, MobCategory.MISC)
        .sized(0.5f, 0.5f).clientTrackingRange(32).updateInterval(1).fireImmune().noSave().build("missile"));
    public static final RegistryObject<Block> REACTOR = BLOCKS.register("reactor", ReactorBlock::new);
    public static final RegistryObject<Block> URANIUM_ORE = BLOCKS.register("uranium_ore", () -> new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.IRON_ORE)));
    public static final RegistryObject<Block> DEEP_URANIUM_ORE = BLOCKS.register("deepslate_uranium_ore", () -> new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE)));
    private static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Steelfront.ID);
    public static final RegistryObject<net.minecraft.world.level.block.entity.BlockEntityType<ReactorEntity>> REACTOR_ENTITY = BLOCK_ENTITIES.register("reactor", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(ReactorEntity::new, REACTOR.get(), dev.timorousshadow.steelfront.industry.Industry.BLOCK.get("reactor_simulator").get()).build(null));
    public static final Map<String, RegistryObject<Block>> CROPS = Map.of("coffee_beans", BLOCKS.register("coffee_crop", () -> new dev.timorousshadow.steelfront.farm.HotCropBlock("coffee_beans")), "tea_leaves", BLOCKS.register("tea_crop", () -> new dev.timorousshadow.steelfront.farm.HotCropBlock("tea_leaves")));
    public static final RegistryObject<Block> LADDER = BLOCKS.register("folding_ladder", dev.timorousshadow.steelfront.tool.FoldingLadderBlock::new);
    public static final RegistryObject<Block> FABRICATOR = BLOCKS.register("fabricator", FabricatorBlock::new);
    public static final RegistryObject<MenuType<FabricatorMenu>> FABRICATOR_MENU = MENUS.register("fabricator", () -> IForgeMenuType.create((id, inventory, buf) -> new FabricatorMenu(id, inventory, buf.readBlockPos())));
    public static final RegistryObject<MenuType<dev.timorousshadow.steelfront.gear.PackMenu>> PACK_MENU = MENUS.register("pack", () -> IForgeMenuType.create((id, inventory, buf) -> {
        String back = buf.readUtf();
        String vest = buf.readUtf();
        return new dev.timorousshadow.steelfront.gear.PackMenu(id, inventory, back, vest, new net.minecraft.world.SimpleContainer(dev.timorousshadow.steelfront.gear.Packs.size(back)), new net.minecraft.world.SimpleContainer(dev.timorousshadow.steelfront.gear.Packs.size(vest)));
    }));

    static {
        Specs.VEHICLES.forEach((id, spec) -> {
            VEHICLE.put(id, ENTITIES.register(id, () -> EntityType.Builder.<VehicleEntity>of(VehicleEntity::new, MobCategory.MISC)
                .sized(spec.width, spec.height).clientTrackingRange(16).updateInterval(1).setShouldReceiveVelocityUpdates(false).fireImmune().build(id)));
            item(id, () -> new VehicleKitItem(id));
        });
        Specs.GUNS.forEach((id, spec) -> item(id, () -> new GunItem(spec)));
        item("fabricator", () -> new BlockItem(FABRICATOR.get(), new Item.Properties()));
        item("reactor", () -> new BlockItem(REACTOR.get(), new Item.Properties()));
        item("uranium_ore", () -> new BlockItem(URANIUM_ORE.get(), new Item.Properties()));
        item("deepslate_uranium_ore", () -> new BlockItem(DEEP_URANIUM_ORE.get(), new Item.Properties()));
        Specs.BOMBS.forEach((id, spec) -> {
            if (!spec.hidden) {
                item(id, () -> new BombItem(id));
            }
        });
        Gear.SPECS.keySet().forEach(id -> item(id, () -> new GearItem(id)));
        dev.timorousshadow.steelfront.industry.Industry.items();
        ITEM_SPECS.forEach((id, spec) -> item(id, () -> id.equals("robot") ? new dev.timorousshadow.steelfront.robot.RobotItem(spec) : id.equals("breach_drive") ? new dev.timorousshadow.steelfront.tech.DriveItem(spec) : id.equals("parcel") ? new dev.timorousshadow.steelfront.economy.ParcelItem(spec) : dev.timorousshadow.steelfront.tech.LinkItem.IDS.contains(id) ? new dev.timorousshadow.steelfront.tech.LinkItem(id, spec) : dev.timorousshadow.steelfront.build.KitItem.IDS.contains(id) ? new dev.timorousshadow.steelfront.build.KitItem(id, spec) : id.equals("delivery_drone") ? new dev.timorousshadow.steelfront.air.DeliveryItem(spec) : id.equals("weather_balloon") || id.equals("camera_drone") ? new dev.timorousshadow.steelfront.air.SkyItem(id, spec) : id.equals("newspaper") || id.equals("poster") ? new dev.timorousshadow.steelfront.works.PrintItem(id.equals("poster"), spec) : CROPS.containsKey(id) ? new dev.timorousshadow.steelfront.farm.SeedItem(CROPS.get(id).get(), spec) : dev.timorousshadow.steelfront.tool.ToolItem.IDS.contains(id) ? new dev.timorousshadow.steelfront.tool.ToolItem(id, spec) : dev.timorousshadow.steelfront.body.BodyItem.IDS.contains(id) ? new dev.timorousshadow.steelfront.body.BodyItem(id, spec) : id.equals("iodine_tablets") ? new TabletItem(spec) : id.equals("oil_prospector") ? new dev.timorousshadow.steelfront.item.ProspectorItem(spec) : id.equals("recon_drone") ? new dev.timorousshadow.steelfront.scout.DroneItem(spec) : id.equals("music_player") ? new dev.timorousshadow.steelfront.music.PocketItem(spec) : id.equals("binoculars") ? new dev.timorousshadow.steelfront.item.BinocularsItem(spec) : dev.timorousshadow.steelfront.medical.Medical.CARE.containsKey(id) ? new dev.timorousshadow.steelfront.medical.MedicalItem(id, spec) : new InfoItem(spec)));
        Map<String, Object> sounds = Specs.sounds();
        sounds.keySet().stream().filter(id -> !SOUND.containsKey(id)).toList().forEach(Content::register);
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.steelfront")).icon(() -> new ItemStack(item("m16a2")))
            .displayItems((parameters, output) -> ITEM.values().forEach(o -> output.accept(o.get()))).build());
    }

    private Content() {
    }

    public static void register(IEventBus bus) {
        dev.timorousshadow.steelfront.relic.RelicItem.register();
        dev.timorousshadow.steelfront.god.GodItems.register();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        MENUS.register(bus);
        TABS.register(bus);
        dev.timorousshadow.steelfront.medical.Medical.register(bus);
        dev.timorousshadow.steelfront.industry.Industry.register(bus);
    }

    public static Block block(String id) {
        return dev.timorousshadow.steelfront.industry.Industry.BLOCK.get(id).get();
    }

    public static Item item(String id) {
        return ITEM.get(id).get();
    }

    public static net.minecraft.world.damagesource.DamageSource damage(ResourceKey<DamageType> type, net.minecraft.world.entity.Entity direct, net.minecraft.world.entity.Entity cause) {
        return new net.minecraft.world.damagesource.DamageSource(direct.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), direct, cause);
    }

    public static void relic(String id, Supplier<Item> make) {
        RELIC.put(id, ITEMS.register(id, make));
    }

    public static void item(String id, Supplier<Item> make) {
        ITEM.put(id, ITEMS.register(id, make));
    }

    public static SoundEvent sound(String id) {
        return SOUND.get(id).get();
    }

    private static RegistryObject<SoundEvent> register(String id) {
        return SOUND.computeIfAbsent(id, k -> SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(Steelfront.id(id))));
    }

    private static ResourceKey<DamageType> damage(String id) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Steelfront.id(id));
    }
}
