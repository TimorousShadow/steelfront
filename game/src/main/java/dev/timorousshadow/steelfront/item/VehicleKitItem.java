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
        Specs.Vehicle spec = Specs.VEHICLES.get(id);
        if (spec.boat) {
            return InteractionResult.PASS;
        }
        VehicleEntity vehicle = Content.VEHICLE.get(id).get().create(level);
        Vec3 at = context.getClickLocation();
        vehicle.moveTo(at.x, at.y, at.z, context.getRotation(), 0);
        vehicle.place(context.getRotation());
        if (spec.rail) {
            vehicle.track = dev.timorousshadow.steelfront.vehicle.Track.near(level, at, context.getRotation());
            if (vehicle.track == null) {
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.literal("Place it on rails").withStyle(ChatFormatting.RED), true);
                }
                return InteractionResult.FAIL;
            }
            Vec3 on = vehicle.track.spot(level);
            vehicle.setPos(on.x, on.y, on.z);
            if (!level.getEntitiesOfClass(VehicleEntity.class, vehicle.getBoundingBox().inflate(8), o -> o.spec.rail && o.distanceTo(vehicle) < o.spec.half + spec.half).isEmpty()) {
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("steelfront.no_room").withStyle(ChatFormatting.RED), true);
                }
                return InteractionResult.FAIL;
            }
        }
        if (!spec.rail && !level.noCollision(vehicle, vehicle.getBoundingBox().inflate(0.2, 0, 0.2).move(0, 0.05, 0))) {
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("steelfront.no_room").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.FAIL;
        }
        level.addFreshEntity(vehicle);
        if (context.getPlayer() != null) {
            dev.timorousshadow.steelfront.vehicle.Care.claim(vehicle, context.getPlayer());
        }
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Specs.Vehicle spec = Specs.VEHICLES.get(id);
        if (!spec.boat) {
            return super.use(level, player, hand);
        }
        var hit = getPlayerPOVHitResult(level, player, net.minecraft.world.level.ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        }
        boolean water = level.getFluidState(hit.getBlockPos()).is(net.minecraft.tags.FluidTags.WATER);
        if (level.isClientSide) {
            return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, true);
        }
        VehicleEntity vehicle = Content.VEHICLE.get(id).get().create(level);
        Vec3 at = hit.getLocation();
        vehicle.moveTo(at.x, water ? at.y - spec.draft : at.y, at.z, player.getYRot(), 0);
        vehicle.place(player.getYRot());
        if (!water && !spec.hover || !level.noCollision(vehicle, vehicle.getBoundingBox().move(0, 0.05, 0))) {
            player.displayClientMessage(water || spec.hover ? Component.translatable("steelfront.no_room").withStyle(ChatFormatting.RED) : Component.literal("Place it on water").withStyle(ChatFormatting.RED), true);
            return net.minecraft.world.InteractionResultHolder.fail(stack);
        }
        level.addFreshEntity(vehicle);
        dev.timorousshadow.steelfront.vehicle.Care.claim(vehicle, player);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return net.minecraft.world.InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        Specs.Vehicle spec = Specs.VEHICLES.get(id);
        lines.add(Component.literal(spec.type + ", " + (spec.mass < 1 ? Math.round(spec.mass * 1000) + " kg" : Math.round(spec.mass) + " t") + (spec.seats.isEmpty() ? "" : spec.armed() ? ", crew of " + spec.seats.size() : ", " + spec.seats.size() + (spec.seats.size() == 1 ? " seat" : " seats"))).withStyle(ChatFormatting.GRAY));
        lines.add(Component.literal(!spec.armed() ? spec.info : spec.gun.name + ", " + Math.round(spec.maxSpeed) + " km/h").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("steelfront.place").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ClientItems.attach(consumer);
    }
}
