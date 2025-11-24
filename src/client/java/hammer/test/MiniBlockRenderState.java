package hammer.test;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class MiniBlockRenderState extends BlockEntityRenderState {

    public static final int GRID = MiniBlockEntity.GRID;

    // For vanilla-accurate rendering we store the blockstates
    public final BlockState[][][] voxels = new BlockState[GRID][GRID][GRID];
}
