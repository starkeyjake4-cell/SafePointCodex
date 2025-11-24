package hammer.test.mixin;

import hammer.test.EditMiniBlockPayload;
import hammer.test.PlayerScaleHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(MultiPlayerGameMode.class)
public class MiniBlockBreakMixin {

    /**
     * Mojang 1.21.10:
     * public boolean startDestroyBlock(BlockPos, Direction)
     */
    @Inject(
            method = "startDestroyBlock",
            at = @At("HEAD"),
            cancellable = true
    )
    private void testmod$breakMiniPixel(
            BlockPos pos,
            Direction direction,
            CallbackInfoReturnable<Boolean> cir
    ) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        double scale = PlayerScaleHelper.getScale(player);
        // Full size → normal block break
        if (scale >= 0.999D) {
            return;
        }

        // Make sure we're actually looking at this block
        if (!(mc.hitResult instanceof BlockHitResult bhr)
                || bhr.getType() != HitResult.Type.BLOCK
                || !bhr.getBlockPos().equals(pos)) {
            return;
        }

        Vec3 hit = bhr.getLocation();

        // Local coords inside [0,1)
        double localX = hit.x - pos.getX();
        double localY = hit.y - pos.getY();
        double localZ = hit.z - pos.getZ();

        localX = Mth.clamp(localX, 0.0, 0.999999);
        localY = Mth.clamp(localY, 0.0, 0.999999);
        localZ = Mth.clamp(localZ, 0.0, 0.999999);

        int grid = 16;
        int gx = Mth.clamp((int) (localX * grid), 0, grid - 1);
        int gy = Mth.clamp((int) (localY * grid), 0, grid - 1);
        int gz = Mth.clamp((int) (localZ * grid), 0, grid - 1);

        // SAME size logic as cursor / placement
        int pixels = Mth.clamp((int) Math.round(scale * grid), 1, grid);

        // SAME anchoring as cursor / placement
        int sx = Mth.clamp(gx, 0, grid - pixels);
        int sy = Mth.clamp(gy, 0, grid - pixels);
        int sz = Mth.clamp(gz, 0, grid - pixels);

        // Send edit to server: clear the mini-block cube
        ClientPlayNetworking.send(
                new EditMiniBlockPayload(pos, sx, sy, sz, pixels, false)
        );

        String msg = "Removed mini block (" + sx + "," + sy + "," + sz + "), size=" + pixels;
        mc.gui.setOverlayMessage(Component.literal(msg), false);

        // Cancel normal block destruction while small
        cir.setReturnValue(false);
    }
}
