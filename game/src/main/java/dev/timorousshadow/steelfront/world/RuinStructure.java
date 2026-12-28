package dev.timorousshadow.steelfront.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.timorousshadow.steelfront.Steelfront;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class RuinStructure extends Structure {
    public static final Codec<RuinStructure> CODEC = RecordCodecBuilder.create(i -> i.group(
        settingsCodec(i),
        StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.pool),
        Codec.INT.fieldOf("down").forGetter(s -> s.down),
        Codec.INT.fieldOf("slope").forGetter(s -> s.slope)).apply(i, RuinStructure::new));
    public static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, Steelfront.ID);
    public static final RegistryObject<StructureType<RuinStructure>> TYPE = TYPES.register("ruin", () -> () -> CODEC);
    private final Holder<StructureTemplatePool> pool;
    private final int down, slope;

    public RuinStructure(StructureSettings settings, Holder<StructureTemplatePool> pool, int down, int slope) {
        super(settings);
        this.pool = pool;
        this.down = down;
        this.slope = slope;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        int x = c.chunkPos().getMinBlockX();
        int z = c.chunkPos().getMinBlockZ();
        int[] tops = new int[25];
        for (int i = 0; i < 25; i++) {
            int px = x + (i % 5 - 2) * 14;
            int pz = z + (i / 5 - 2) * 14;
            tops[i] = c.chunkGenerator().getFirstFreeHeight(px, pz, Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState());
            if (tops[i] != c.chunkGenerator().getFirstFreeHeight(px, pz, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState())) {
                return Optional.empty();
            }
        }
        Arrays.sort(tops);
        if (tops[24] - tops[0] > slope) {
            return Optional.empty();
        }
        return JigsawPlacement.addPieces(c, pool, Optional.empty(), 1, new BlockPos(x, tops[14] - down - 1, z), false, Optional.empty(), 80);
    }

    @Override
    public StructureType<?> type() {
        return TYPE.get();
    }
}
