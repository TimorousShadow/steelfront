package dev.timorousshadow.steelfront.compat;

import com.simibubi.create.content.equipment.goggles.GogglesItem;
import dev.timorousshadow.steelfront.gear.Gear;
import net.minecraftforge.fml.ModList;

public final class Eyes {
    private Eyes() {
    }

    public static void join() {
        if (ModList.get().isLoaded("create")) {
            Create.join();
        }
    }

    private static final class Create {
        static void join() {
            GogglesItem.addIsWearingPredicate(player -> Gear.wears(player, "goggles"));
        }
    }
}
