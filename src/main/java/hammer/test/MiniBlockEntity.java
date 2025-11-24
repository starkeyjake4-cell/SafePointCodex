package hammer.test;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MiniBlockEntity extends BlockEntity {

    public static final int GRID = 16; // 16 mini “pixels” per axis

    // voxels[x][y][z] = null => empty; non-null => that block's state
    private final BlockState[][][] voxels = new BlockState[GRID][GRID][GRID];

    // Cached collision shape built from voxels
    private VoxelShape cachedShape = Shapes.empty();
    private boolean shapeDirty = true;

    public MiniBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.MINI_BLOCK_ENTITY, pos, state);
    }

    // -------------------------------------------------------------------------
    // Voxel grid API (used by MiniBlockHelper / renderer / packets)
    // -------------------------------------------------------------------------

    public BlockState[][][] getVoxelGrid() {
        return voxels;
    }

    public BlockState getVoxel(int x, int y, int z) {
        if (!inBounds(x, y, z)) return null;
        return voxels[x][y][z];
    }

    // Used by BlockOutlineMiniMixin to check if a voxel is occupied
    public boolean isFilled(int x, int y, int z) {
        return inBounds(x, y, z) && voxels[x][y][z] != null;
    }

    /**
     * Set a voxel at (x,y,z) to the given block state (or clear it if state == null).
     * Marks the collision shape dirty and syncs the change to clients.
     */
    public void setVoxel(int x, int y, int z, BlockState state) {
        if (!inBounds(x, y, z)) {
            return;
        }

        BlockState current = voxels[x][y][z];
        if (current == state) {
            // Same reference or both null
            return;
        }

        voxels[x][y][z] = state;
        shapeDirty = true;
        setChanged();

        if (this.level != null) {
            // Tell clients to re-query shape & re-render
            this.level.sendBlockUpdated(
                    this.worldPosition,
                    this.getBlockState(),
                    this.getBlockState(),
                    Block.UPDATE_CLIENTS
            );
        }
    }

    private boolean inBounds(int x, int y, int z) {
        return x >= 0 && x < GRID
                && y >= 0 && y < GRID
                && z >= 0 && z < GRID;
    }

    // -------------------------------------------------------------------------
    // Collision shape built from the voxel grid
    // -------------------------------------------------------------------------

    /**
     * Called by MiniBlockContainerBlock.getCollisionShape().
     * Builds a union of tiny 1×1×1 “pixel” boxes in block-space (0..16).
     */
    public VoxelShape getVoxelShape() {
        if (!shapeDirty) {
            return cachedShape;
        }

        VoxelShape shape = Shapes.empty();

        // Each mini voxel is 1 “pixel” in 0..16 coords.
        // x = 0..15 => cube [x, x+1] in Block.box coordinates.
        for (int x = 0; x < GRID; x++) {
            for (int y = 0; y < GRID; y++) {
                for (int z = 0; z < GRID; z++) {
                    BlockState state = voxels[x][y][z];
                    if (state == null) continue;

                    double minX = x;
                    double minY = y;
                    double minZ = z;
                    double maxX = x + 1;
                    double maxY = y + 1;
                    double maxZ = z + 1;

                    VoxelShape voxelShape = Block.box(
                            minX, minY, minZ,
                            maxX, maxY, maxZ
                    );

                    shape = Shapes.or(shape, voxelShape);
                }
            }
        }

        cachedShape = shape;
        shapeDirty = false;
        return cachedShape;
    }
}
