package dev.timorousshadow.steelfront;

import dev.timorousshadow.steelfront.net.Net;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Steelfront.ID)
public class Steelfront {
    public static final String ID = "steelfront";
    public static final String RELEASE = "0.15.1";

    public Steelfront() {
        Content.register(FMLJavaModLoadingContext.get().getModEventBus());
        dev.timorousshadow.steelfront.world.RuinStructure.TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
        Net.register();
        if (net.minecraftforge.fml.ModList.get().isLoaded("tacz")) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(dev.timorousshadow.steelfront.compat.GunBridge.class);
        }
        FMLJavaModLoadingContext.get().getModEventBus().addListener((net.minecraftforge.event.entity.EntityAttributeCreationEvent event) -> {
            event.put(Content.DRAGON.get(), dev.timorousshadow.steelfront.relic.DragonEntity.attributes().build());
            event.put(Content.GOD.get(), dev.timorousshadow.steelfront.god.GodEntity.attributes().build());
            event.put(Content.PILLAR.get(), dev.timorousshadow.steelfront.god.PillarEntity.attributes().build());
            event.put(Content.GUARD.get(), dev.timorousshadow.steelfront.god.GuardEntity.attributes().build());
            event.put(Content.NPC.get(), net.minecraft.world.entity.Mob.createMobAttributes().build());
            event.put(Content.ROBOT.get(), dev.timorousshadow.steelfront.robot.RobotEntity.attributes().build());
        });
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(ID, path);
    }
}
