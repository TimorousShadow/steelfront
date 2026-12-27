package dev.timorousshadow.steelfront.medical;

import dev.timorousshadow.steelfront.Steelfront;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class Medical {
    public record Care(int ticks, float heal, int regen, boolean bleeding, boolean leg, boolean numb, boolean rush, boolean self) {
    }

    public static final Map<String, Care> CARE = Map.of(
        "bandage", new Care(50, 2, 100, true, false, false, false, true),
        "tourniquet", new Care(20, 0, 0, true, false, false, false, true),
        "splint", new Care(70, 0, 0, false, true, false, false, true),
        "first_aid_kit", new Care(110, 6, 200, true, true, false, false, true),
        "morphine", new Care(30, 0, 200, false, false, true, false, true),
        "adrenaline", new Care(24, 0, 0, false, false, false, true, true),
        "blood_bag", new Care(120, 16, 0, false, false, false, false, false));

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Steelfront.ID);
    public static final RegistryObject<MobEffect> BLEEDING = EFFECTS.register("bleeding", () -> new Condition(MobEffectCategory.HARMFUL, 0xB01818));
    public static final RegistryObject<MobEffect> BROKEN_LEG = EFFECTS.register("broken_leg", () -> new Condition(MobEffectCategory.HARMFUL, 0xD8CDB4)
        .addAttributeModifier(Attributes.MOVEMENT_SPEED, "3f1c6c86-6e0f-4b8a-9a55-0c4c1a5b7d01", -0.35, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> PAINKILLER = EFFECTS.register("painkiller", () -> new Condition(MobEffectCategory.BENEFICIAL, 0x9FC8E8)
        .addAttributeModifier(Attributes.MOVEMENT_SPEED, "3f1c6c86-6e0f-4b8a-9a55-0c4c1a5b7d02", 1 / 0.65 - 1, AttributeModifier.Operation.MULTIPLY_TOTAL));

    private Medical() {
    }

    public static void register(net.minecraftforge.eventbus.api.IEventBus bus) {
        EFFECTS.register(bus);
    }

    private static class Condition extends MobEffect {
        Condition(MobEffectCategory category, int colour) {
            super(category, colour);
        }

        @Override
        public boolean isDurationEffectTick(int left, int level) {
            return left % 60 == 0;
        }

        @Override
        public void applyEffectTick(LivingEntity entity, int level) {
            if (this == BLEEDING.get() && entity.getHealth() > 2) {
                entity.hurt(entity.damageSources().generic(), 1);
            }
        }

        @Override
        public List<ItemStack> getCurativeItems() {
            return List.of();
        }

        @Override
        public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
            consumer.accept(new IClientMobEffectExtensions() {
                @Override
                public boolean isVisibleInInventory(net.minecraft.world.effect.MobEffectInstance instance) {
                    return false;
                }

                @Override
                public boolean isVisibleInGui(net.minecraft.world.effect.MobEffectInstance instance) {
                    return false;
                }
            });
        }
    }
}
