package dev.timorousshadow.steelfront.farm;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.body.Body;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Farm {
    public static final int KEEP = 3, TIRED = 3;
    public static final String DAY = "BestBefore";
    private static final Set<Item> FRESH = Set.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON, Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_MUTTON, Items.COOKED_CHICKEN, Items.COOKED_RABBIT, Items.COOKED_COD, Items.COOKED_SALMON);

    private Farm() {
    }

    public static boolean fresh(ItemStack stack) {
        return false;
    }

    private static int today(Level level) {
        return 0;
    }

    public static ItemStack age(Level level, ItemStack stack) {
        return null;
    }

    public static void chill(Level level, ItemStack stack) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    private static CompoundTag notes(ServerPlayer p) {
        return null;
    }

    private static void later(ItemStack stack, int days) {
    }

    @SubscribeEvent
    public static void back(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    }

    public static void back(ServerPlayer p, int away) {
    }

    @SubscribeEvent
    public static void open(net.minecraftforge.event.entity.player.PlayerContainerEvent.Open event) {
    }

    public static void larder(ServerPlayer p) {
    }

    @SubscribeEvent
    public static void ate(LivingEntityUseItemEvent.Finish event) {
    }

    private static boolean ours(ServerLevel level, BlockPos machine, BlockPos target) {
        return false;
    }

    private static boolean pay(MachineEntity m) {
        return false;
    }

    public static MachineEntity.Status work(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static MachineEntity.Status greenhouse(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static MachineEntity.Status drip(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static MachineEntity.Status livestock(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    public static MachineEntity.Status cool(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    public static class Soil extends SavedData {
        private final Map<Long, CompoundTag> spots = new HashMap<>();

        public static Soil of(ServerLevel level) {
        return null;
    }

        private static Soil load(CompoundTag tag) {
            Soil soil = new Soil();
            for (String key : tag.getAllKeys()) {
                soil.spots.put(Long.parseLong(key), tag.getCompound(key));
            }
            return soil;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            spots.forEach((pos, spot) -> tag.put(Long.toString(pos), spot));
            return tag;
        }

        public void harvest(BlockPos pos, Block crop) {
            String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(crop).toString();
            CompoundTag spot = spots.computeIfAbsent(pos.asLong(), k -> new CompoundTag());
            spot.putInt("n", spot.getString("c").equals(name) ? Math.min(9, spot.getInt("n") + 1) : 1);
            spot.putString("c", name);
            setDirty();
        }

        public boolean tired(BlockPos pos, Block crop) {
            CompoundTag spot = spots.get(pos.asLong());
            return spot != null && spot.getInt("n") > TIRED && spot.getString("c").equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(crop).toString());
        }

        public void forget(BlockPos pos) {
            if (spots.remove(pos.asLong()) != null) {
                setDirty();
            }
        }
    }

    @SubscribeEvent
    public static void grow(BlockEvent.CropGrowEvent.Pre event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void broke(BlockEvent.BreakEvent event) {
    }
}
