package hammer.test;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MiniBlockContainerBlock extends Block implements EntityBlock {

    public MiniBlockContainerBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // Normal JSON model rendering
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        // Use your existing MiniBlockEntity class
        return new MiniBlockEntity(pos, state);
    }

    @Override
    public boolean hasDynamicShape() {
        // Collision shape depends on the block entity contents
        return true;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof MiniBlockEntity mini) {
            return mini.getVoxelShape();
        }
        return super.getCollisionShape(state, level, pos, context);
    }
}
