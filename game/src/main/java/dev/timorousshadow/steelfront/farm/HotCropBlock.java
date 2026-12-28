package dev.timorousshadow.steelfront.farm;

import dev.timorousshadow.steelfront.Content;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public class HotCropBlock extends CropBlock {
    private final String seed;

    public HotCropBlock(String seed) {
        super(Properties.copy(Blocks.WHEAT));
        this.seed = seed;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return Content.item(seed);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    }
}
