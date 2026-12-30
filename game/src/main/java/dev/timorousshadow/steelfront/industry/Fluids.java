package dev.timorousshadow.steelfront.industry;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.Steelfront;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class Fluids {
    public static class Spec {
        public String name, colour;
        public boolean gas;
        public int temperature = 300;

        public int argb() {
            return (int) Long.parseLong(colour, 16);
        }
    }

    public static final Map<String, Spec> SPECS = Specs.read("fluids.json", new TypeToken<LinkedHashMap<String, Spec>>() {}.getType());
    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Steelfront.ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Steelfront.ID);
    private static final Map<String, RegistryObject<FlowingFluid>> SOURCE = new LinkedHashMap<>();
    private static final Map<String, RegistryObject<FlowingFluid>> FLOWING = new LinkedHashMap<>();

    static {
        SPECS.forEach((id, spec) -> {
            RegistryObject<FluidType> type = TYPES.register(id, () -> type(id, spec));
            ForgeFlowingFluid.Properties properties = new ForgeFlowingFluid.Properties(type, () -> SOURCE.get(id).get(), () -> FLOWING.get(id).get());
            SOURCE.put(id, FLUIDS.register(id, () -> new ForgeFlowingFluid.Source(properties)));
            FLOWING.put(id, FLUIDS.register("flowing_" + id, () -> new ForgeFlowingFluid.Flowing(properties)));
        });
    }

    private Fluids() {
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        FLUIDS.register(bus);
    }

    private static FluidType type(String id, Spec spec) {
        return new FluidType(FluidType.Properties.create().descriptionId("fluid.steelfront." + id).density(spec.gas ? -100 : 1000).temperature(spec.temperature)) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return new ResourceLocation("block/water_still");
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return new ResourceLocation("block/water_flow");
                    }

                    @Override
                    public int getTintColor() {
                        return spec.argb();
                    }
                });
            }
        };
    }

    public static Fluid get(String id) {
        if (id.indexOf(':') > 0) {
            return ForgeRegistries.FLUIDS.getValue(new net.minecraft.resources.ResourceLocation(id));
        }
        return id.equals("water") ? net.minecraft.world.level.material.Fluids.WATER : id.equals("lava") ? net.minecraft.world.level.material.Fluids.LAVA : SOURCE.get(id).get();
    }

    public static String id(Fluid fluid) {
        return ForgeRegistries.FLUIDS.getKey(fluid).getPath();
    }

    public static int colour(Fluid fluid) {
        String id = id(fluid);
        return id.equals("water") ? 0xFF3F76E4 : id.equals("lava") ? 0xFFFF7A1E : SPECS.containsKey(id) ? SPECS.get(id).argb() : switch (id) {
            case "tea" -> 0xFFC06A3A;
            case "chocolate" -> 0xFF7A4028;
            case "honey" -> 0xFFF0A21E;
            case "seed_oil" -> 0xFFD8C24A;
            case "bioethanol" -> 0xFFB6D65A;
            case "potion" -> 0xFFB04FD0;
            default -> 0xFFFFFFFF;
        };
    }
}
