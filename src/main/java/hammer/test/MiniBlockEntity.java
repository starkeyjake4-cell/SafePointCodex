package hammer.test;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MiniBlockEntity extends BlockEntity {

    public static final int GRID = 16;

    // filled[x][y][z] = true means that mini-voxel is solid
    private final boolean[][][] filled = new boolean[GRID][GRID][GRID];

    // Cached collision shape built from filled[][]
    private VoxelShape cachedShape = Shapes.empty();
    private boolean shapeDirty = true;

    public MiniBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.MINI_BLOCK_ENTITY, pos, state);
    }

    /**
     * Mark a mini-voxel as filled / unfilled.
     */
    public void setFilled(int x, int y, int z, boolean value) {
        if (x < 0 || x >= GRID || y < 0 || y >= GRID || z < 0 || z >= GRID) {
            return;
        }

        filled[x][y][z] = value;
        shapeDirty = true;

        // Sync to clients when changed on the server
        if (level != null && !level.isClientSide()) {
            setChanged();
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    /**
     * Safe read of a single voxel.
     */
    public boolean isFilled(int x, int y, int z) {
        if (x < 0 || x >= GRID || y < 0 || y >= GRID || z < 0 || z >= GRID) {
            return false;
        }
        return filled[x][y][z];
    }

    /**
     * Direct access for renderer. Renderer will just iterate.
     */
    public boolean[][][] getFilledGrid() {
        return filled;
    }

    /**
     * Build a VoxelShape representing all filled mini-voxels.
     * Called by the block to report collision/outline shape.
     */
    public VoxelShape getVoxelShape() {
        if (!shapeDirty) {
            return cachedShape;
        }

        VoxelShape shape = Shapes.empty();
        double cell = 1.0D / (double) GRID; // size of one mini in block-space

        for (int x = 0; x < GRID; x++) {
            for (int y = 0; y < GRID; y++) {
                for (int z = 0; z < GRID; z++) {
                    if (!filled[x][y][z]) continue;

                    double minX = x * cell;
                    double minY = y * cell;
                    double minZ = z * cell;

                    double maxX = minX + cell;
                    double maxY = minY + cell;
                    double maxZ = minZ + cell;

                    // Block.box uses 0–16 coordinates
                    shape = Shapes.or(
                            shape,
                            Block.box(
                                    minX * 16, minY * 16, minZ * 16,
                                    maxX * 16, maxY * 16, maxZ * 16
                            )
                    );
                }
            }
        }

        cachedShape = shape;
        shapeDirty = false;
        return cachedShape;
    }
}
