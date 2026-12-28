package dev.timorousshadow.steelfront.robot;

import dev.timorousshadow.steelfront.build.SlideBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;

public final class Doors {
    private static final int HOLD = 30;

    private Doors() {
    }

    private static boolean door(BlockState s) {
        return false;
    }

    private static class Steps extends WalkNodeEvaluator {
        private final RobotEntity robot;

        Steps(RobotEntity robot) {
            this.robot = robot;
        }

        @Override
        public BlockPathTypes getBlockPathType(BlockGetter level, int x, int y, int z) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState s = level.getBlockState(pos);
            if (!door(s) || s.getValue(BlockStateProperties.OPEN)) {
                return super.getBlockPathType(level, x, y, z);
            }
            return Work.may(robot, pos) ? BlockPathTypes.DOOR_WOOD_CLOSED : BlockPathTypes.DOOR_IRON_CLOSED;
        }
    }

    static class Walk extends GroundPathNavigation {
        Walk(RobotEntity robot, Level level) {
            super(robot, level);
            setCanOpenDoors(true);
        }

        @Override
        protected PathFinder createPathFinder(int most) {
            nodeEvaluator = new Steps((RobotEntity) mob);
            nodeEvaluator.setCanPassDoors(true);
            nodeEvaluator.setCanOpenDoors(true);
            return new PathFinder(nodeEvaluator, most);
        }
    }

    static void step(RobotEntity r) {
    }

    private static void open(RobotEntity r, BlockPos at) {
    }

    private static boolean shut(RobotEntity r, BlockPos at) {
        return false;
    }

    private static boolean set(RobotEntity r, BlockPos at, BlockState s, boolean open) {
        return false;
    }
}
