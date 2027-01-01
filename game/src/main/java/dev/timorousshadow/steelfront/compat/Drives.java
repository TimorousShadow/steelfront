package dev.timorousshadow.steelfront.compat;

import dev.timorousshadow.steelfront.compat.kinetic.SteamDriveBlock;
import dev.timorousshadow.steelfront.compat.kinetic.SteamDriveEntity;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.tech.DecorBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class Drives {
    public static final int STEAM = 200, WATER = 20, SPEED = 128, STRENGTH = 160;
    public static RegistryObject<BlockEntityType<?>> type;

    private Drives() {
    }

    public static boolean here() {
        return ModList.get() != null && ModList.get().isLoaded("create");
    }

    public static Block make() {
        return here() ? Inner.make() : new DecorBlock(Block.box(0, 0, 0, 16, 16, 16), 0);
    }

    public static void join(DeferredRegister<BlockEntityType<?>> entities) {
        if (here()) {
            type = entities.register("steam_drive", Inner::type);
        }
    }

    private static final class Inner {
        private static Block make() {
            return new SteamDriveBlock();
        }

        private static BlockEntityType<?> type() {
            return BlockEntityType.Builder.of(SteamDriveEntity::new, Industry.BLOCK.get("steam_drive").get()).build(null);
        }
    }
}
