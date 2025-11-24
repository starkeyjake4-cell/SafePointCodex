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
     * mini voxel at (x, y, z) to the given block state.
     *
     * state == null or state.isAir()  => clear voxel
     * state != null                   => set that voxel to that block
     */
    public static void editMini(Level level, BlockPos pos, int x, int y, int z, BlockState state) {
        BlockState currentState = level.getBlockState(pos);

        // If this isn't already our mini block, replace it with one
        if (!(currentState.getBlock() instanceof MiniBlockContainerBlock)) {
            level.setBlock(
                    pos,
                    ModBlocks.MINI_BLOCK.defaultBlockState(),
                    Block.UPDATE_ALL
            );
        }

        var be = level.getBlockEntity(pos);
        if (be instanceof MiniBlockEntity mini) {
            if (state == null || state.isAir()) {
                mini.setVoxel(x, y, z, null);
            } else {
                mini.setVoxel(x, y, z, state);
            }
        }
    }
}
