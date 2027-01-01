package dev.timorousshadow.steelfront.build;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.item.InfoItem;
import dev.timorousshadow.steelfront.tool.Tools;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class KitItem extends InfoItem {
    public static final Set<String> IDS = Set.of("prefab_wall", "road_kit", "bridge_kit", "scaffold_kit");
    private final String id;

    public KitItem(String id, Content.ItemSpec spec) {
        super(spec);
        this.id = id;
    }

    public static Map<BlockPos, BlockState> plan(String id, BlockPos ground, Direction ahead) {
        Map<BlockPos, BlockState> out = new LinkedHashMap<>();
        Direction side = ahead.getClockWise();
        BlockState wall = Content.block("reinforced_concrete").defaultBlockState();
        BlockState grey = Content.block("panel_grey").defaultBlockState();
        BlockState yellow = Content.block("panel_yellow").defaultBlockState();
        switch (id) {
            case "prefab_wall" -> {
                for (int y = 1; y <= 4; y++) {
                    for (int s = -2; s <= 2; s++) {
                        out.put(ground.above(y).relative(side, s), wall);
                    }
                }
            }
            case "road_kit" -> {
                for (int f = 0; f < 8; f++) {
                    for (int s = -2; s <= 2; s++) {
                        out.put(ground.relative(ahead, f).relative(side, s), s == 0 && f % 2 == 0 ? yellow : grey);
                    }
                }
            }
            case "bridge_kit" -> {
                for (int f = 1; f <= 12; f++) {
                    for (int s = -2; s <= 2; s++) {
                        out.put(ground.relative(ahead, f).relative(side, s), Math.abs(s) == 2 ? yellow : wall);
                    }
                }
            }
            default -> {
                for (int y = 1; y <= 8; y++) {
                    out.put(ground.above(y), Blocks.SCAFFOLDING.defaultBlockState());
                }
            }
        }
        return out;
    }

    private boolean free(Level level, BlockPos pos) {
        BlockState now = level.getBlockState(pos);
        if (level.isOutsideBuildHeight(pos) || level.getBlockEntity(pos) != null) {
            return false;
        }
        return now.canBeReplaced() || id.equals("road_kit") && (now.is(BlockTags.DIRT) || now.is(BlockTags.SAND) || now.is(BlockTags.BASE_STONE_OVERWORLD) || now.is(Blocks.GRAVEL));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.SUCCESS;
        }
        Level level = context.getLevel();
        Map<BlockPos, BlockState> plan = plan(id, context.getClickedPos(), context.getHorizontalDirection());
        for (BlockPos pos : plan.keySet()) {
            String no = !Tools.allowed(player, pos) ? "You can't build on this land" : !free(level, pos) ? "Not enough space. Blocked at " + pos.toShortString()
                : !level.isUnobstructed(plan.get(pos), pos, net.minecraft.world.phys.shapes.CollisionContext.empty()) ? "Somebody is in the way" : null;
            if (no != null) {
                player.displayClientMessage(Component.literal(no), true);
                return InteractionResult.CONSUME;
            }
        }
        plan.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_ALL));
        level.playSound(null, context.getClickedPos(), SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1, 0.8f);
        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
