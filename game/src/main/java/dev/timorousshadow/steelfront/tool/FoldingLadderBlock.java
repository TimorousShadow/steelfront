package dev.timorousshadow.steelfront.tool;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SoundType;

public class FoldingLadderBlock extends LadderBlock {
    public FoldingLadderBlock() {
        super(Properties.copy(Blocks.LADDER).sound(SoundType.METAL).noLootTable());
    }
}
