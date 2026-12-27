package dev.timorousshadow.steelfront.item;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.client.ClientItems;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class VehicleKitItem extends Item {
    public final String id;

    public VehicleKitItem(String id) {
        super(new Properties().stacksTo(1));
        this.id = id;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        VehicleEntity vehicle = Content.VEHICLE.get(id).get().create(level);
        Vec3 at = context.getClickLocation();
        vehicle.moveTo(at.x, at.y, at.z, context.getRotation(), 0);
        vehicle.place(context.getRotation());
        if (!level.noCollision(vehicle, vehicle.getBoundingBox().inflate(0.2, 0, 0.2).move(0, 0.05, 0))) {
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("steelfront.no_room").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.FAIL;
        }
        level.addFreshEntity(vehicle);
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        Specs.Vehicle spec = Specs.VEHICLES.get(id);
        lines.add(Component.literal(spec.type + ", " + Math.round(spec.mass) + " t, crew of " + spec.seats.size()).withStyle(ChatFormatting.GRAY));
        lines.add(Component.literal(spec.gun.name + ", " + Math.round(spec.maxSpeed) + " km/h").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("steelfront.place").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ClientItems.attach(consumer);
    }
}
