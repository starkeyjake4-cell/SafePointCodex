package hammer.test.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import hammer.test.MiniBlockEntity;
import hammer.test.PlayerScaleHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LevelRenderer.class)
public class BlockOutlineMiniMixin {

    /**
     * 1.21.10 Mojang-mapped signature:
     *
     * private void renderBlockOutline(
     *      MultiBufferSource.BufferSource bufferSource,
     *      PoseStack poseStack,
     *      boolean translucent,
     *      LevelRenderState state
     * )
     */
    @Inject(
            method = "renderBlockOutline",
            at = @At("HEAD"),
            cancellable = true
    )
    private void testmod$miniBlockOutline(
            MultiBufferSource.BufferSource bufferSource,
            PoseStack poseStack,
            boolean translucent,
            LevelRenderState state,
            CallbackInfo ci
    ) {
        BlockOutlineRenderState outline = state.blockOutlineRenderState;
        if (outline == null) {
            return;
        }

        // vanilla draws twice: opaque + translucent; each block only in one
        if (outline.isTranslucent() != translucent) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            return;
        }

        BlockPos pos = outline.pos();

        // Always draw existing minis for this block
        drawExistingMinis(bufferSource, poseStack, state, pos);

        double scale = PlayerScaleHelper.getScale(player);

        // At full size: show vanilla white outline + minis → do NOT cancel
        if (scale >= 0.999D) {
            return;
        }

        // We're shrunk: draw a green cursor cube and cancel vanilla
        if (!(mc.hitResult instanceof BlockHitResult bhr)
                || bhr.getType() != HitResult.Type.BLOCK
                || !bhr.getBlockPos().equals(pos)) {
            // Not actually looking at this block: still cancel vanilla so we
            // only see minis we drew above.
            ci.cancel();
            return;
        }

        Vec3 hitPos = bhr.getLocation();

        // Local coords inside the block [0,1)
        double localX = hitPos.x - pos.getX();
        double localY = hitPos.y - pos.getY();
        double localZ = hitPos.z - pos.getZ();

        localX = Mth.clamp(localX, 0.0, 0.999999);
        localY = Mth.clamp(localY, 0.0, 0.999999);
        localZ = Mth.clamp(localZ, 0.0, 0.999999);

        int grid = MiniBlockEntity.GRID;
        double cellSize = 1.0 / (double) grid;

        int gx = Mth.clamp((int) (localX * grid), 0, grid - 1);
        int gy = Mth.clamp((int) (localY * grid), 0, grid - 1);
        int gz = Mth.clamp((int) (localZ * grid), 0, grid - 1);

        int pixels = Mth.clamp((int) Math.round(scale * grid), 1, grid);

        int sx = Mth.clamp(gx, 0, grid - pixels);
        int sy = Mth.clamp(gy, 0, grid - pixels);
        int sz = Mth.clamp(gz, 0, grid - pixels);

        double x1 = sx * cellSize;
        double y1 = sy * cellSize;
        double z1 = sz * cellSize;
        double x2 = x1 + pixels * cellSize;
        double y2 = y1 + pixels * cellSize;
        double z2 = z1 + pixels * cellSize;

        // Cursor mini-cube (scaled by player size)
        VoxelShape cursorShape = Shapes.create(x1, y1, z1, x2, y2, z2);
        int cursorColor = ARGB.colorFromFloat(1.0F, 0.0F, 1.0F, 0.0F); // bright green
        drawShapeColored(bufferSource, poseStack, state, cursorShape, pos, cursorColor);

        // We handled outline for this block completely
        ci.cancel();
    }

    private void drawExistingMinis(
            MultiBufferSource.BufferSource bufferSource,
            PoseStack poseStack,
            LevelRenderState state,
            BlockPos pos
    ) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        BlockEntity be = mc.level.getBlockEntity(pos);
        if (!(be instanceof MiniBlockEntity mini)) {
            return;
        }

        int grid = MiniBlockEntity.GRID;
        double cellSize = 1.0 / (double) grid;

        // Placed minis (green-ish)
        int placedColor = ARGB.colorFromFloat(1.0F, 0.0F, 1.0F, 0.0F);

        for (int x = 0; x < grid; x++) {
            for (int y = 0; y < grid; y++) {
                for (int z = 0; z < grid; z++) {
                    if (!mini.isFilled(x, y, z)) {
                        continue;
                    }

                    double x1 = x * cellSize;
                    double y1 = y * cellSize;
                    double z1 = z * cellSize;
                    double x2 = x1 + cellSize;
                    double y2 = y1 + cellSize;
                    double z2 = z1 + cellSize;

                    VoxelShape shape = Shapes.create(x1, y1, z1, x2, y2, z2);
                    drawShapeColored(bufferSource, poseStack, state, shape, pos, placedColor);
                }
            }
        }
    }

    private void drawShapeColored(
            MultiBufferSource.BufferSource bufferSource,
            PoseStack poseStack,
            LevelRenderState state,
            VoxelShape shape,
            BlockPos pos,
            int argb
    ) {
        // 1.21.10: LevelRenderState → CameraRenderState → Vec3 pos
        Vec3 cam = state.cameraRenderState.pos;

        double dx = pos.getX() - cam.x;
        double dy = pos.getY() - cam.y;
        double dz = pos.getZ() - cam.z;

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());

        ShapeRenderer.renderShape(
                poseStack,
                consumer,
                shape,
                dx, dy, dz,
                argb
        );

        bufferSource.endLastBatch();
    }
}
