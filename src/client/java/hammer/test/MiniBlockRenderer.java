package hammer.test;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class MiniBlockRenderer implements BlockEntityRenderer<MiniBlockEntity, BlockEntityRenderState> {

    private final BlockRenderDispatcher blockRenderer;

    public MiniBlockRenderer(BlockEntityRendererProvider.Context ctx) {
        this.blockRenderer = Minecraft.getInstance().getBlockRenderer();
    }

    // -------------------------------------------------------------------------
    // Required methods for BlockEntityRenderer<T, S> in 1.21.10
    // -------------------------------------------------------------------------

    @Override
    public BlockEntityRenderState createRenderState() {
        return new BlockEntityRenderState();
    }

    @Override
    public void extractRenderState(
            MiniBlockEntity blockEntity,
            BlockEntityRenderState state,
            float tickDelta,
            Vec3 cameraPos,
            @Nullable ModelFeatureRenderer.CrumblingOverlay overlay
    ) {
        // Fill in the basic data (position, light, etc.)
        BlockEntityRenderState.extractBase(blockEntity, state, overlay);

        // For now we don't store extra mini-block data in the state.
        // We'll still read directly from the BE in submit() once we start rendering.
    }

    @Override
    public void submit(
            BlockEntityRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState cameraRenderState
    ) {
        // Minimal no-op implementation so everything compiles and runs.
        // Once we confirm this works, we’ll hook this up to actually draw your tiny cubes.

        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) {
            return;
        }

        // Right now we just do nothing; visuals will come next.
        // No calls to state.getBlockPos() (that method doesn't exist).
    }
}
