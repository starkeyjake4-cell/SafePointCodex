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
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(MultiPlayerGameMode.class)
public class MiniBlockUseMixin {

    /**
     * Mojang 1.21.10:
     * public InteractionResult useItemOn(LocalPlayer, InteractionHand, BlockHitResult)
     */
    @Inject(
            method = "useItemOn",
            at = @At("HEAD"),
            cancellable = true
    )
    private void testmod$miniBlockUse(
            LocalPlayer player,
            InteractionHand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        double scale = PlayerScaleHelper.getScale(player);

        // Full size -> vanilla placement
        if (scale >= 0.999D) {
            return;
        }

        // Shrunk: compute the same mini cell as the outline
        BlockPos pos = hit.getBlockPos();
        Vec3 hitPos = hit.getLocation();

        double localX = hitPos.x - pos.getX();
        double localY = hitPos.y - pos.getY();
        double localZ = hitPos.z - pos.getZ();

        localX = Mth.clamp(localX, 0.0, 0.999999);
        localY = Mth.clamp(localY, 0.0, 0.999999);
        localZ = Mth.clamp(localZ, 0.0, 0.999999);

        int grid = 16;
        int gx = Mth.clamp((int) (localX * grid), 0, grid - 1);
        int gy = Mth.clamp((int) (localY * grid), 0, grid - 1);
        int gz = Mth.clamp((int) (localZ * grid), 0, grid - 1);

        int pixels = Mth.clamp((int) Math.round(scale * grid), 1, grid);

        int sx = Mth.clamp(gx, 0, grid - pixels);
        int sy = Mth.clamp(gy, 0, grid - pixels);
        int sz = Mth.clamp(gz, 0, grid - pixels);

        // Send edit to server: fill the mini-block cube
        ClientPlayNetworking.send(
                new EditMiniBlockPayload(pos, sx, sy, sz, pixels, true)
        );

        String msg = "Placed mini block (" + sx + "," + sy + "," + sz + "), size=" + pixels;
        mc.gui.setOverlayMessage(Component.literal(msg), false);

        // Stop vanilla block use when shrunk – we handled it
        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
