package hammer.test.mixin;

import hammer.test.PlayerScaleHelper;
import hammer.test.TestmodClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Scales mouse sensitivity based on player size, with a toggle.
 *
 * Mojang mappings 1.21.10:
 *  - Class: MouseHandler
 *  - Method: turnPlayer (called when applying mouse deltas)
 */
@Mixin(MouseHandler.class)
public abstract class MouseSensitivityMixin {

    @Shadow @Final private Minecraft minecraft;

    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void testmod$scaleMouseSensitivity(CallbackInfo ci) {
        Player player = this.minecraft.player;
        if (player == null) {
            return;
        }

        // 🔴 If toggle is OFF, do nothing
        if (!TestmodClient.ENABLE_SCALED_MOUSE) {
            return;
        }

        double scale = PlayerScaleHelper.getScale(player);

        // Full size → unchanged
        if (scale >= 0.999D) {
            return;
        }

        // Scale raw mouse deltas
        accumulatedDX *= scale;
        accumulatedDY *= scale;
    }
}
