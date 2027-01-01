package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.fx.Fx;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.item.GunItem;
import dev.timorousshadow.steelfront.net.GunPacket;
import dev.timorousshadow.steelfront.net.HitReportPacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.vehicle.VehicleAction;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    public static final KeyMapping RELOAD = key("reload", GLFW.GLFW_KEY_R);
    public static final KeyMapping MODE = key("mode", GLFW.GLFW_KEY_B);
    public static final KeyMapping SEAT = key("seat", GLFW.GLFW_KEY_G);
    public static final KeyMapping ENGINE = key("engine", GLFW.GLFW_KEY_X);
    public static final KeyMapping RANGE = key("range", GLFW.GLFW_KEY_Z);
    public static final KeyMapping COAX = key("coax", GLFW.GLFW_KEY_C);
    public static final KeyMapping WHEEL = key("wheel", GLFW.GLFW_KEY_V);
    public static final KeyMapping PAGE = key("page", GLFW.GLFW_KEY_H);
    public static final KeyMapping LAYOUT = key("layout", GLFW.GLFW_KEY_RIGHT_SHIFT);
    public static final KeyMapping SETTINGS = key("settings", GLFW.GLFW_KEY_K);

    public static final KeyMapping GEAR = key("gear", GLFW.GLFW_KEY_M);
    public static final KeyMapping PACK = key("pack", GLFW.GLFW_KEY_I);
    public static final KeyMapping NVG = key("nvg", GLFW.GLFW_KEY_N);

    public static final KeyMapping FACTION = key("faction", GLFW.GLFW_KEY_O);
    public static final KeyMapping DEV = key("dev", GLFW.GLFW_KEY_J);
    public static final KeyMapping MAP = key("map", GLFW.GLFW_KEY_COMMA);
    public static final KeyMapping PLANS = key("plans", GLFW.GLFW_KEY_PERIOD);
    public static final KeyMapping BANK = key("bank", GLFW.GLFW_KEY_Y);
    public static final KeyMapping MOD = key("mod", GLFW.GLFW_KEY_U);

    private ClientSetup() {
    }

    private static KeyMapping key(String id, int code) {
        return new KeyMapping("key.steelfront." + id, InputConstants.Type.KEYSYM, code, "key.categories.steelfront");
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(dev.timorousshadow.steelfront.compat.Eyes::join);
        event.enqueueWork(() -> {
            Report.watch(Thread.currentThread());
            GunKeys.start();
            RelicFx.start();
            dev.timorousshadow.steelfront.client.god.GodHud.start();
            dev.timorousshadow.steelfront.client.god.GodFx.start();
            dev.timorousshadow.steelfront.net.RelicPackets.Ready.listener = RelicKeys::ready;
            net.minecraft.client.renderer.item.ItemProperties.register(Content.item("mob_repulsor"), new net.minecraft.resources.ResourceLocation(Steelfront.ID, "tier"), (stack, level, entity, seed) -> {
                var tag = stack.getTagElement("BlockStateTag");
                return tag == null ? 0.25f : switch (tag.getString("tier")) {
                    case "2" -> 0.5f;
                    case "3" -> 0.75f;
                    case "4" -> 1;
                    default -> 0.25f;
                };
            });
            MenuScreens.register(Content.PACK_MENU.get(), PackScreen::new);
            MenuScreens.register(Content.FABRICATOR_MENU.get(), FabricatorScreen::new);
            MenuScreens.register(dev.timorousshadow.steelfront.industry.Industry.MENU.get(), MachineScreen::new);
        });
        Vault.listen();
        HitReportPacket.listener = Hud::receive;
        dev.timorousshadow.steelfront.net.ChatPacket.listener = Chat::receive;
        dev.timorousshadow.steelfront.net.ChatPacket.Marks.listener = Chat::marks;
        dev.timorousshadow.steelfront.net.ChatPacket.Typist.listener = Typing::take;
        dev.timorousshadow.steelfront.net.DevPackets.Data.listener = DevPanel::receive;
        dev.timorousshadow.steelfront.net.DevPackets.Trace.listener = DevPanel::receive;
        dev.timorousshadow.steelfront.net.LaunchPackets.Desk.listener = LaunchScreen::receive;
        dev.timorousshadow.steelfront.net.DeskPackets.View.listener = DeskScreen::take;
        dev.timorousshadow.steelfront.net.TechPackets.View.listener = ComputerScreen::receive;
        dev.timorousshadow.steelfront.net.ArcadePackets.View.listener = DeskTop::receive;
        dev.timorousshadow.steelfront.net.ProgressPackets.View.listener = ProgressScreen::receive;
        dev.timorousshadow.steelfront.net.TradePackets.View.listener = TreatyScreen::receive;
        dev.timorousshadow.steelfront.trade.ShopBlock.open = pos -> Minecraft.getInstance().setScreen(new ShopScreen(pos));
        dev.timorousshadow.steelfront.net.QuestPackets.View.listener = QuestScreen::receive;
        dev.timorousshadow.steelfront.net.TechPackets.Trace.listener = HackScreen::receive;
        dev.timorousshadow.steelfront.tech.RackBlock.open = pos -> Minecraft.getInstance().setScreen(new RackScreen(pos));
        dev.timorousshadow.steelfront.tech.ComputerBlock.open = pos -> Minecraft.getInstance().setScreen(new DeskTop(pos));
        dev.timorousshadow.steelfront.tech.ScreenBlock.open = pos -> {
            if (Minecraft.getInstance().level.getBlockEntity(pos) instanceof dev.timorousshadow.steelfront.tech.ScreenEntity screen) {
                Minecraft.getInstance().setScreen(new TextScreen(screen));
            }
        };
        dev.timorousshadow.steelfront.net.NoticePacket.listener = Notice::receive;
        dev.timorousshadow.steelfront.net.FeedPacket.listener = KillFeed::receive;
        Jukebox.load();
        Cinema.load();
        dev.timorousshadow.steelfront.net.LinkPacket.listener = LinkScreen::receive;
        dev.timorousshadow.steelfront.net.MovePacket.listener = HomeScreen::move;
        dev.timorousshadow.steelfront.net.GravePacket.listener = Atlas::graves;
        dev.timorousshadow.steelfront.net.FxPacket.listener = Fx::play;
        dev.timorousshadow.steelfront.net.FieldPacket.listener = Fields::receive;
        dev.timorousshadow.steelfront.net.FieldPacket.seen = Fields::seen;
        dev.timorousshadow.steelfront.nuclear.ReactorBlock.open = pos -> Minecraft.getInstance().setScreen(new ReactorScreen(pos));
        dev.timorousshadow.steelfront.nuclear.ConsoleBlock.open = pos -> {
            java.util.List<net.minecraft.core.BlockPos> units = ReactorScreen.units(pos);
            if (units.isEmpty()) {
                Minecraft.getInstance().player.displayClientMessage(net.minecraft.network.chat.Component.translatable("steelfront.console.none"), true);
            } else {
                Minecraft.getInstance().setScreen(new ReactorScreen(units, pos));
            }
        };
        VehicleEntity.obscured = vehicle -> vehicle == VehicleControl.riding() && VehicleControl.sighted();
        if (System.getProperty("steelfront.shots") != null) {
            try {
                Class.forName("dev.timorousshadow.steelfront.devtools.Shots").getMethod("start").invoke(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            net.minecraft.client.renderer.entity.player.PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new GearLayer(renderer));
                renderer.addLayer(new RelicLayer(renderer));
            }
        }
    }

    @SubscribeEvent
    public static void models(net.minecraftforge.client.event.ModelEvent.RegisterAdditional event) {
        for (String type : Plugs.TYPES) {
            event.register(Plugs.part(type, "wire"));
            event.register(Plugs.part(type, "core"));
            event.register(Plugs.part(type, "band"));
        }
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        Content.VEHICLE.values().forEach(type -> event.registerEntityRenderer(type.get(), VehicleRenderer::new));
        event.registerBlockEntityRenderer(dev.timorousshadow.steelfront.industry.Industry.MACHINE.get(), MachineRenderer::new);
        event.registerBlockEntityRenderer(dev.timorousshadow.steelfront.industry.Industry.DISPLAY.get(), DisplayRenderer::new);
        event.registerBlockEntityRenderer(dev.timorousshadow.steelfront.industry.Industry.SCREEN.get(), ScreenRenderer::new);
        event.registerBlockEntityRenderer(dev.timorousshadow.steelfront.industry.Industry.BIG_SCREEN.get(), BigScreenRenderer::new);
        event.registerBlockEntityRenderer(dev.timorousshadow.steelfront.industry.Industry.COMPUTER.get(), ScreenRenderer::new);
        event.registerBlockEntityRenderer(dev.timorousshadow.steelfront.Content.REACTOR_ENTITY.get(), ReactorRenderer::new);
        event.registerBlockEntityRenderer(net.minecraft.world.level.block.entity.BlockEntityType.JUKEBOX, JukeboxRenderer::new);
        event.registerBlockEntityRenderer(dev.timorousshadow.steelfront.industry.Industry.RAMP.get(), LaunchRenderer::new);
        event.registerEntityRenderer(Content.ROUND.get(), RoundRenderer::new);
        event.registerEntityRenderer(Content.BOMB.get(), BombRenderer::new);
        event.registerEntityRenderer(Content.DRONE.get(), DroneRenderer::new);
        event.registerEntityRenderer(Content.PARCEL.get(), ParcelRenderer::new);
        event.registerEntityRenderer(Content.GRAVE.get(), GraveRenderer::new);
        event.registerEntityRenderer(Content.RELIC_ENTITY.get(), RelicRenderer::new);
        event.registerEntityRenderer(Content.DRAGON.get(), DragonRenderer::new);
        event.registerEntityRenderer(Content.GOD.get(), dev.timorousshadow.steelfront.client.god.GodRenderer::new);
        event.registerEntityRenderer(Content.PILLAR.get(), dev.timorousshadow.steelfront.client.god.PillarRenderer::new);
        event.registerEntityRenderer(Content.GUARD.get(), dev.timorousshadow.steelfront.client.god.GuardRenderer::new);
        event.registerBlockEntityRenderer(dev.timorousshadow.steelfront.industry.Industry.PYLON.get(), PylonRenderer::new);
        event.registerBlockEntityRenderer(dev.timorousshadow.steelfront.industry.Industry.SHOP.get(), ShopRenderer::new);
        if (dev.timorousshadow.steelfront.compat.Drives.here()) {
            SteamDriveRenderer.join(event);
        }
        event.registerEntityRenderer(Content.NPC.get(), NpcRenderer::new);
        event.registerEntityRenderer(Content.ROBOT.get(), RobotRenderer::new);
        event.registerEntityRenderer(Content.SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(Content.ROTOR.get(), RotorRenderer::new);
        event.registerEntityRenderer(Content.MISSILE.get(), MissileRenderer::new);
    }

    @SubscribeEvent
    public static void layers(net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(RobotModel.LAYER, RobotModel::build);
    }

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) MeshModel::reload);
        event.registerReloadListener((ResourceManagerReloadListener) manager -> Draw.load());
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        for (KeyMapping key : new KeyMapping[]{PLANS, MAP, RELOAD, MODE, SEAT, ENGINE, RANGE, COAX, WHEEL, PAGE, SETTINGS, LAYOUT, GEAR, PACK, NVG, FACTION, DEV, BANK, MOD}) {
            event.register(key);
        }
        for (KeyMapping key : RelicKeys.KEYS) {
            event.register(key);
        }
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "hud", Hud::render);
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "god", (gui, g, partial, w, h) -> dev.timorousshadow.steelfront.client.god.GodHud.render(g, partial, w, h));
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "relic", (gui, g, partial, w, h) -> {
            RelicFx.hud(g, partial, w, h);
            if (!Minecraft.getInstance().options.hideGui) {
                RelicKeys.hud(g, w, h);
            }
        });
    }

    @SubscribeEvent
    public static void shaders(RegisterShadersEvent event) throws java.io.IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), Steelfront.id("sdf"), DefaultVertexFormat.POSITION_COLOR_TEX), s -> Draw.shader = s);
    }

    @Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
    public static final class Game {
        private static final Set<ResourceLocation> HIDDEN = Set.of(VanillaGuiOverlay.CROSSHAIR.id(), VanillaGuiOverlay.HOTBAR.id(), VanillaGuiOverlay.EXPERIENCE_BAR.id(), VanillaGuiOverlay.FOOD_LEVEL.id(), VanillaGuiOverlay.ITEM_NAME.id(), VanillaGuiOverlay.ARMOR_LEVEL.id(), VanillaGuiOverlay.MOUNT_HEALTH.id(), VanillaGuiOverlay.PLAYER_HEALTH.id(), VanillaGuiOverlay.JUMP_BAR.id());

        private static final Set<ResourceLocation> FOOT = Set.of(VanillaGuiOverlay.HOTBAR.id(), VanillaGuiOverlay.EXPERIENCE_BAR.id(), VanillaGuiOverlay.FOOD_LEVEL.id(), VanillaGuiOverlay.ITEM_NAME.id(), VanillaGuiOverlay.ARMOR_LEVEL.id(), VanillaGuiOverlay.AIR_LEVEL.id(), VanillaGuiOverlay.PLAYER_HEALTH.id());

        private Game() {
        }

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (event.phase == TickEvent.Phase.END) {
                LinkScreen.tick(Minecraft.getInstance());
                Jukebox.tick();
                Cinema.tick();
                Typing.tick();
                Locator.tick();
            }
            if (event.phase != TickEvent.Phase.END || player == null || mc.level == null || mc.isPaused()) {
                return;
            }
            Fx.tick();
            Torches.tick(mc);
            Vitals.tick(mc, player);
            VehicleSound.update(mc);
            RadHud.tick(mc, player);
            Radar.tick(mc, player);
            Atlas.tick(mc, player);
            Trail.tick(player);
            TutorialScreen.tick(mc);
            UpdateScreen.greet(mc);
            while (MAP.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new MapScreen());
                }
            }
            DevPanel.tick(mc, player);
            Holo.tick(player);
            while (PLANS.consumeClick()) {
                mc.setScreen(new HoloScreen());
            }
            while (BANK.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new MoneyScreen("account"));
                    DeskScreen.ask("look", "", "", 0, 0, 0);
                }
            }
            while (MOD.consumeClick()) {
                if (mc.screen == null && player.hasPermissions(2)) {
                    mc.setScreen(new ModScreen());
                    DeskScreen.ask("modlook", "", "", 0, 0, 0);
                }
            }
            while (FACTION.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new FactionScreen());
                }
            }
            while (DEV.consumeClick()) {
                if (mc.screen == null) {
                    DevPanel.refused = false;
                    mc.setScreen(new DevScreen());
                    DeskScreen.ask("devlook", "", "", 0, 0, 0);
                }
            }
            while (GEAR.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new GearScreen());
                }
            }
            while (PACK.consumeClick()) {
                Net.toServer(new dev.timorousshadow.steelfront.net.GearPackets.Order(dev.timorousshadow.steelfront.net.GearPackets.Order.Kind.PACK, "", 0));
            }
            while (NVG.consumeClick()) {
                Net.toServer(new dev.timorousshadow.steelfront.net.GearPackets.Order(dev.timorousshadow.steelfront.net.GearPackets.Order.Kind.NVG, "", 0));
            }
            Optics.tick(mc, player);
            Alert.tick();
            Notice.tick();
            VehicleControl.tick(mc, player);
            GunControl.tick(mc, player);
            VehicleEntity vehicle = VehicleControl.riding();
            while (RELOAD.consumeClick()) {
                if (vehicle != null) {
                    VehicleControl.send(vehicle, VehicleAction.NEXT_SHELL, 0);
                } else if (player.getMainHandItem().getItem() instanceof GunItem) {
                    Net.toServer(new GunPacket(GunPacket.Kind.RELOAD, false));
                }
            }
            while (MODE.consumeClick()) {
                if (vehicle == null && player.getMainHandItem().getItem() instanceof GunItem) {
                    Net.toServer(new GunPacket(GunPacket.Kind.MODE, false));
                }
            }
            while (SEAT.consumeClick()) {
                if (vehicle != null) {
                    VehicleControl.send(vehicle, VehicleAction.NEXT_SEAT, 0);
                }
            }
            while (ENGINE.consumeClick()) {
                if (vehicle != null) {
                    VehicleControl.send(vehicle, VehicleAction.ENGINE, 0);
                }
            }
            GunKeys.settle();
            while (WHEEL.consumeClick()) {
                if (mc.screen == null && (vehicle != null || !GunKeys.melee(WHEEL))) {
                    mc.setScreen(new WheelScreen());
                }
            }
            while (PAGE.consumeClick()) {
                VehicleEntity subject = vehicle != null ? vehicle : VehicleControl.looking;
                if (subject != null && !subject.wrecked()) {
                    mc.setScreen(new VehicleScreen(subject));
                }
            }
            while (LAYOUT.consumeClick()) {
                mc.setScreen(new LayoutScreen(null));
            }
            while (SETTINGS.consumeClick()) {
                mc.setScreen(new SettingsScreen());
            }
            while (RANGE.consumeClick()) {
                if (vehicle != null && vehicle.controlsGun(player)) {
                    VehicleControl.measure(vehicle);
                }
            }
        }

        @SubscribeEvent
        public static void click(InputEvent.InteractionKeyMappingTriggered event) {
            LocalPlayer player = Minecraft.getInstance().player;
            boolean gun = player.getMainHandItem().getItem() instanceof GunItem;
            if (VehicleControl.riding() == null && (event.isAttack() || event.isUseItem()) && Holo.use(event.isAttack())) {
                cancel(event);
            } else if (VehicleControl.riding() != null || gun && event.isAttack()) {
                cancel(event);
            } else if (event.isUseItem() && VehicleControl.looking != null) {
                VehicleAction action = VehicleControl.looking.primary(player);
                if (action != null) {
                    VehicleControl.send(VehicleControl.looking, action, 0);
                }
                cancel(event);
            } else if (gun && event.isUseItem() && !(Minecraft.getInstance().hitResult instanceof net.minecraft.world.phys.BlockHitResult hit && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && player.distanceToSqr(hit.getLocation()) < 9)) {
                cancel(event);
            }
        }

        @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
        public static void message(RenderGuiOverlayEvent.Pre event) {
            if (!event.isCanceled() && event.getOverlay().id().equals(VanillaGuiOverlay.RECORD_OVERLAY.id())) {
                event.getGuiGraphics().pose().pushPose();
                event.getGuiGraphics().pose().translate(0, VehicleControl.riding() != null ? -Hud.chatLift() * 0.6f : 0, 0);
            }
        }

        @SubscribeEvent
        public static void message(RenderGuiOverlayEvent.Post event) {
            if (event.getOverlay().id().equals(VanillaGuiOverlay.RECORD_OVERLAY.id())) {
                event.getGuiGraphics().pose().popPose();
            }
        }

        @SubscribeEvent
        public static void scroll(InputEvent.MouseScrollingEvent event) {
            if (Optics.scroll(event.getScrollDelta()) || Holo.scroll(event.getScrollDelta())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void frame(TickEvent.RenderTickEvent event) {
            if (event.phase == TickEvent.Phase.START) {
                Cinema.frame();
            }
            if (event.phase == TickEvent.Phase.START && Minecraft.getInstance().player != null) {
                Optics.steady(Minecraft.getInstance().player);
            }
        }

        private static void cancel(InputEvent.InteractionKeyMappingTriggered event) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }

        @SubscribeEvent
        public static void camera(ViewportEvent.ComputeCameraAngles event) {
            float partial = (float) event.getPartialTick();
            VehicleControl.camera(event.getCamera(), partial);
            VehicleEntity vehicle = VehicleControl.riding();
            if (vehicle != null && vehicle.spec.flight != null && !event.getCamera().isDetached()) {
                event.setRoll(event.getRoll() - net.minecraft.util.Mth.lerp(partial, vehicle.bodyRollO, vehicle.bodyRoll) * 0.6f);
            }
            net.minecraft.world.phys.Vec3 shake = Fx.shake(partial).scale(Minecraft.getInstance().options.screenEffectScale().get());
            event.setYaw(event.getYaw() + (float) shake.x);
            event.setPitch(event.getPitch() + (float) shake.y);
            event.setRoll(event.getRoll() + (float) shake.z);
        }

        @SubscribeEvent
        public static void fov(ViewportEvent.ComputeFov event) {
            if (!event.usedConfiguredFov()) {
                return;
            }
            LocalPlayer player = Minecraft.getInstance().player;
            float partial = (float) event.getPartialTick();
            float zoom = VehicleControl.zoom(partial);
            double wide = event.getFOV();
            if (Optics.on()) {
                event.setFOV(event.getFOV() / Optics.power(partial));
            } else if (zoom > 0) {
                event.setFOV(event.getFOV() * (1 - zoom * 0.86));
            } else if (player != null && player.getMainHandItem().getItem() instanceof GunItem gun) {
                event.setFOV(event.getFOV() * (1 - GunControl.aim(partial) * (1 - gun.spec.zoom)));
            }
            MeshModel.zoom = (float) (wide / event.getFOV());
        }

        @SubscribeEvent
        public static void level(RenderLevelStageEvent event) {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
                Hud.remember(event.getProjectionMatrix(), event.getPoseStack().last().pose(), event.getCamera().getPosition());
                Holo.world(event.getPoseStack(), event.getCamera().getPosition());
                Fields.world(event.getPoseStack(), event.getCamera().getPosition());
                DevPanel.world(event.getPoseStack(), event.getCamera().getPosition(), event.getPartialTick());
            }
        }

        @SubscribeEvent
        public static void overlay(RenderGuiOverlayEvent.Pre event) {
            LocalPlayer player = Minecraft.getInstance().player;
            boolean crosshair = event.getOverlay().id().equals(VanillaGuiOverlay.CROSSHAIR.id());
            ResourceLocation id = event.getOverlay().id();
            boolean foot = VehicleControl.riding() == null && player != null && !player.isSpectator() && Settings.get().footHud && FOOT.contains(id);
            if (VehicleControl.riding() != null && HIDDEN.contains(id) || foot || id.getPath().startsWith("tac_") || crosshair && player != null && (player.getMainHandItem().getItem() instanceof GunItem || Optics.on() || GunKeys.holding())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void chat(net.minecraftforge.client.event.CustomizeGuiOverlayEvent.Chat event) {
            event.setPosY(event.getPosY() - (int) Math.round(Hud.chatLift() * Minecraft.getInstance().gui.getChat().getScale()));
        }

        @SubscribeEvent
        public static void tooltip(net.minecraftforge.client.event.RenderTooltipEvent.Pre event) {
            if (!event.getItemStack().isEmpty()) {
                Tips.item(event.getGraphics(), event.getItemStack(), event.getComponents(), event.getX(), event.getY(), event.getScreenWidth(), event.getScreenHeight());
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void roster(net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre event) {
            if (event.getOverlay().id().equals(net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.PLAYER_LIST.id()) && Minecraft.getInstance().player != null) {
                event.setCanceled(true);
                if (Minecraft.getInstance().options.keyPlayerList.isDown()) {
                    Roster.draw(event.getGuiGraphics());
                }
            }
        }

        @SubscribeEvent
        public static void helpCommands(net.minecraftforge.client.event.RegisterClientCommandsEvent event) {
            var mc = Minecraft.getInstance();
            var wiki = net.minecraft.commands.Commands.literal("wiki").executes(c -> {
                mc.tell(() -> mc.setScreen(new WikiScreen(null)));
                return 1;
            });
            Guide.PAGES.forEach(p -> wiki.then(net.minecraft.commands.Commands.literal(p.id).executes(c -> {
                mc.tell(() -> mc.setScreen(new WikiScreen(p.id)));
                return 1;
            })));
            event.getDispatcher().register(wiki);
            event.getDispatcher().register(net.minecraft.commands.Commands.literal("map").executes(c -> {
                mc.tell(() -> mc.setScreen(new MapScreen()));
                return 1;
            }));
            event.getDispatcher().register(net.minecraft.commands.Commands.literal("robots").executes(c -> {
                mc.tell(() -> mc.setScreen(new MapScreen().robots()));
                return 1;
            }));
            event.getDispatcher().register(net.minecraft.commands.Commands.literal("blueprint").executes(c -> {
                mc.tell(() -> mc.setScreen(new HoloScreen()));
                return 1;
            }));
            event.getDispatcher().register(net.minecraft.commands.Commands.literal("discord").executes(c -> {
                mc.tell(() -> mc.setScreen(new DiscordScreen()));
                return 1;
            }));
            event.getDispatcher().register(net.minecraft.commands.Commands.literal("sendlog").executes(c -> {
                mc.tell(() -> mc.setScreen(new ReportScreen(null)));
                return 1;
            }));
            event.getDispatcher().register(net.minecraft.commands.Commands.literal("updates").executes(c -> {
                mc.tell(() -> mc.setScreen(new UpdateScreen()));
                return 1;
            }));
            for (String name : new String[]{"recipe", "recipes"}) {
                event.getDispatcher().register(net.minecraft.commands.Commands.literal(name).executes(c -> {
                    mc.tell(() -> mc.setScreen(new RecipeScreen(null, mc.player.getMainHandItem())));
                    return 1;
                }).then(net.minecraft.commands.Commands.argument("item", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c -> {
                    String text = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "item");
                    mc.tell(() -> {
                        RecipeScreen screen = new RecipeScreen(null, net.minecraft.world.item.ItemStack.EMPTY);
                        screen.find(text);
                        mc.setScreen(screen);
                    });
                    return 1;
                })));
            }
        }

        @SubscribeEvent
        public static void recipesChanged(net.minecraftforge.client.event.RecipesUpdatedEvent event) {
            Guide.forget();
        }

        @SubscribeEvent
        public static void opening(net.minecraftforge.client.event.ScreenEvent.Opening event) {
            net.minecraft.client.gui.screens.Screen next = event.getNewScreen();
            if (HomeScreen.on() && (next instanceof net.minecraft.client.gui.screens.TitleScreen || next instanceof net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen || next instanceof net.minecraft.client.gui.screens.worldselection.SelectWorldScreen || next instanceof net.minecraft.client.gui.screens.worldselection.CreateWorldScreen)) {
                event.setNewScreen(new HomeScreen());
                return;
            }
            if (next != null && GunKeys.replace(next) != next) {
                event.setNewScreen(GunKeys.replace(next));
                return;
            }
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && Settings.get().footHud && event.getNewScreen() != null && event.getNewScreen().getClass() == net.minecraft.client.gui.screens.inventory.InventoryScreen.class) {
                event.setNewScreen(new KitScreen(player));
            } else if (Skin.replace(next) != next) {
                event.setNewScreen(Skin.replace(next));
            }
        }

        @SubscribeEvent
        public static void closed(net.minecraftforge.client.event.ScreenEvent.Init.Post event) {
            if (HomeScreen.on() && event.getScreen() instanceof net.minecraft.client.gui.screens.DisconnectedScreen) {
                event.getListenersList().stream().filter(net.minecraft.client.gui.components.Button.class::isInstance).map(net.minecraft.client.gui.components.Button.class::cast).findFirst().ifPresent(b -> {
                    b.setMessage(net.minecraft.network.chat.Component.literal("Back to menu"));
                    event.addListener(net.minecraft.client.gui.components.Button.builder(net.minecraft.network.chat.Component.literal("Send game log"), press -> Minecraft.getInstance().setScreen(new ReportScreen(event.getScreen())))
                        .bounds(b.getX(), b.getY() + b.getHeight() + 4, b.getWidth(), b.getHeight()).build());
                });
            }
        }

        @SubscribeEvent
        public static void letGo(net.minecraftforge.client.event.ScreenEvent.MouseButtonReleased.Post event) {
            if (event.getScreen() instanceof net.minecraft.client.gui.screens.DisconnectedScreen) {
                event.getScreen().setFocused(null);
            }
        }

        @SubscribeEvent
        public static void flash(net.minecraftforge.client.event.RenderGuiEvent.Pre event) {
            LocalPlayer me = Minecraft.getInstance().player;
            if (me != null && dev.timorousshadow.steelfront.gear.Gear.state(me, dev.timorousshadow.steelfront.gear.Gear.NVG) && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                RadHud.goggles(event.getGuiGraphics(), event.getWindow().getGuiScaledWidth(), event.getWindow().getGuiScaledHeight());
            }
            float flash = Fx.flash(event.getPartialTick()) * (Minecraft.getInstance().options.hideLightningFlash().get() ? 0.15f : 1);
            if (flash > 0.01f) {
                event.getGuiGraphics().fill(0, 0, event.getWindow().getGuiScaledWidth(), event.getWindow().getGuiScaledHeight(), (int) (flash * 255) << 24 | 0xFFF8E8);
            }
        }

        @SubscribeEvent
        public static void hand(RenderHandEvent event) {
            if (Optics.on()) {
                event.setCanceled(true);
                return;
            }
            if (VehicleControl.riding() != null) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void player(RenderPlayerEvent.Pre event) {
            if (event.getEntity().getVehicle() instanceof VehicleEntity ride && !ride.spec.open) {
                event.setCanceled(true);
            }
            if (GearLayer.covers(event.getEntity())) {
                event.getRenderer().getModel().cloak.visible = false;
            }
        }

        private static final java.util.Map<java.util.UUID, net.minecraft.world.item.ItemStack[]> BARED = new java.util.HashMap<>();

        @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
        public static void bare(RenderPlayerEvent.Pre event) {
            var player = event.getEntity();
            if (event.isCanceled() || !dev.timorousshadow.steelfront.gear.Gear.state(player, dev.timorousshadow.steelfront.gear.Gear.ARMOUR) && !dev.timorousshadow.steelfront.relic.RelicState.has(player, dev.timorousshadow.steelfront.relic.RelicState.SUIT) || BARED.containsKey(player.getUUID())) {
                return;
            }
            var armor = player.getInventory().armor;
            BARED.put(player.getUUID(), armor.toArray(net.minecraft.world.item.ItemStack[]::new));
            for (int i = 0; i < armor.size(); i++) {
                if (!(armor.get(i).getItem() instanceof net.minecraft.world.item.ElytraItem)) {
                    armor.set(i, net.minecraft.world.item.ItemStack.EMPTY);
                }
            }
        }

        @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void bare(RenderPlayerEvent.Post event) {
            net.minecraft.world.item.ItemStack[] kept = BARED.remove(event.getEntity().getUUID());
            for (int i = 0; kept != null && i < kept.length; i++) {
                event.getEntity().getInventory().armor.set(i, kept[i]);
            }
        }

        @SubscribeEvent
        public static void smoke(net.minecraftforge.client.event.RenderLevelStageEvent event) {
            if (event.getStage() == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
                dev.timorousshadow.steelfront.client.fx.Puff.depth();
            }
        }

        @SubscribeEvent
        public static void sleeve(net.minecraftforge.client.event.RenderArmEvent event) {
            GearLayer.arm(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPlayer(), event.getArm() == net.minecraft.world.entity.HumanoidArm.RIGHT);
        }

        @SubscribeEvent
        public static void panel(RenderGuiOverlayEvent.Pre event) {
            if (event.getOverlay().id().equals(VanillaGuiOverlay.CHAT_PANEL.id())) {
                event.setCanceled(true);
            }
        }

        private static boolean talking(net.minecraftforge.client.event.ScreenEvent event) {
            return event.getScreen() instanceof net.minecraft.client.gui.screens.ChatScreen;
        }

        @SubscribeEvent
        public static void chatBack(net.minecraftforge.client.event.ScreenEvent.Render.Pre event) {
            if (talking(event)) {
                Chat.back(event.getGuiGraphics(), event.getMouseX(), event.getMouseY());
            }
        }

        @SubscribeEvent
        public static void chatFront(net.minecraftforge.client.event.ScreenEvent.Render.Post event) {
            if (talking(event)) {
                Chat.front(event.getGuiGraphics(), event.getMouseX(), event.getMouseY());
            }
        }

        @SubscribeEvent
        public static void chatClick(net.minecraftforge.client.event.ScreenEvent.MouseButtonPressed.Pre event) {
            if (talking(event) && Chat.click(event.getMouseX(), event.getMouseY(), event.getButton())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void chatWheel(net.minecraftforge.client.event.ScreenEvent.MouseScrolled.Pre event) {
            if (talking(event) && Chat.wheel(event.getMouseX(), event.getMouseY(), event.getScrollDelta())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void chatKey(net.minecraftforge.client.event.ScreenEvent.KeyPressed.Pre event) {
            if (talking(event) && Chat.key(event.getKeyCode())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void overhead(net.minecraftforge.client.event.RenderNameTagEvent event) {
            if (event.getEntity() instanceof net.minecraft.world.entity.player.Player) {
                event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
            }
        }

        @SubscribeEvent
        public static void leave(ClientPlayerNetworkEvent.LoggingOut event) {
            VehicleControl.looking = null;
            DevPanel.clear();
            Holo.clear();
            dev.timorousshadow.steelfront.net.StaffPacket.now = new dev.timorousshadow.steelfront.net.StaffPacket(false, false, "");
            Chat.clear();
            KillFeed.clear();
            dev.timorousshadow.steelfront.net.FactionPacket.last = dev.timorousshadow.steelfront.net.FactionPacket.NONE;
            Fx.clear();
            dev.timorousshadow.steelfront.net.StrikePacket.LIVE.clear();
            Atlas.close();
            Trail.clear();
            TutorialScreen.forget();
            dev.timorousshadow.steelfront.net.EventPacket.live = java.util.List.of();
            dev.timorousshadow.steelfront.net.LightPacket.live = java.util.List.of();
            QuestScreen.now = new net.minecraft.nbt.CompoundTag();
            dev.timorousshadow.steelfront.net.MarkPackets.Seen.LIVE.clear();
            dev.timorousshadow.steelfront.net.CardPacket.KNOWN.clear();
            dev.timorousshadow.steelfront.gear.Gear.clear();
            dev.timorousshadow.steelfront.net.DosePacket.last = new dev.timorousshadow.steelfront.net.DosePacket(0, 0);
        }
    }
}
