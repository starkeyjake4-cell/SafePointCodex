package hammer.test;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class MiniBlockRenderer implements BlockEntityRenderer<MiniBlockEntity, MiniBlockRenderState> {

    public MiniBlockRenderer(BlockEntityRendererProvider.Context ctx) {
        // We’ll keep this empty for now; context has helpers we can use later.
    }

    @Override
    public MiniBlockRenderState createRenderState() {
        return new MiniBlockRenderState();
    }

    @Override
    public void extractRenderState(
            MiniBlockEntity blockEntity,
            MiniBlockRenderState state,
            float tickProgress,
            Vec3 cameraPos,
            ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) {
        // Let vanilla copy the basic stuff (position, etc.)
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickProgress, cameraPos, crumblingOverlay);

        // Copy the voxel grid into the render state so we can use it later
        BlockState[][][] src = blockEntity.getVoxelGrid();
        int g = MiniBlockRenderState.GRID;

        for (int x = 0; x < g; x++) {
            for (int y = 0; y < g; y++) {
                System.arraycopy(src[x][y], 0, state.voxels[x][y], 0, g);
            }
        }
    }

    @Override
    public void submit(
            MiniBlockRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState cameraState
    ) {
        // Placeholder: no custom voxel rendering yet.
        // The block will either:
        //  - show the normal block model (if your JSON model is not "air"), or
        //  - be invisible (if you set the model parent to air).
        //
        // Once we lock down the exact BakedModel/getQuads signatures for your
        // 1.21.10 Mojang jar, we’ll fill this in with real per-voxel rendering.
    }
}
