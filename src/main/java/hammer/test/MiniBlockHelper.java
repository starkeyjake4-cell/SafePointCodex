package hammer.test;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Server-side helpers for creating/updating mini blocks in the world.
 */
public class MiniBlockHelper {

    /**
     * Ensure the block at {@code pos} is a mini container, and set the
     * mini voxel at (x, y, z) to filled/empty.
     *
     * This should ONLY be called on the server thread.
     */
    public static void editMini(
            Level level,
            BlockPos pos,
            int x,
            int y,
            int z,
            boolean filled
    ) {
        if (level.isClientSide()) {
            return;
        }

        BlockState state = level.getBlockState(pos);

        // If not already our mini container, replace it.
        if (!(state.getBlock() instanceof MiniBlockContainerBlock)) {
            level.setBlock(
                    pos,
                    ModBlocks.MINI_BLOCK.defaultBlockState(),
                    Block.UPDATE_ALL
            );
        }

        var be = level.getBlockEntity(pos);
        if (be instanceof MiniBlockEntity mini) {
            mini.setFilled(x, y, z, filled);
        }
    }
}
