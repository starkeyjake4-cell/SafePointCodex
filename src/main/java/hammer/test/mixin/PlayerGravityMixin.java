package hammer.test.mixin;

import hammer.test.PlayerScaleHelper;
import hammer.test.TestMod;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class PlayerGravityMixin {

    /**
     * Scale gravity so smaller players fall more slowly, with a global toggle.
     */
    @Inject(method = "travel", at = @At("TAIL"))
    private void testmod$scaleGravity(Vec3 movement, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        // Only affect players
        if (!(self instanceof Player player)) {
            return;
        }

        // Global toggle – if OFF, keep vanilla gravity
        if (!TestMod.ENABLE_SCALED_GRAVITY) {
            return;
        }

        double scale = PlayerScaleHelper.getScale(player);

        // Full size → normal gravity
        if (scale >= 0.999D) {
            return;
        }

        Vec3 vel = player.getDeltaMovement();

        // Only apply if falling (negative velocity)
        if (vel.y >= 0.0D) {
            return;
        }

        // Gravity scaling:
        // smaller scale → weaker gravity (slower fall)
        double factor = Math.max(0.05D, Math.min(scale, 1.0D));

        // Approximate vanilla gravity per tick
        double gravityPerTick = 0.08D;

        // Vanilla already applied full gravity.
        // Replace it so effective gravity becomes factor * g:
        // v_final = v_vanilla + (1 - factor) * g
        double newY = vel.y + (1.0D - factor) * gravityPerTick;

        player.setDeltaMovement(vel.x, newY, vel.z);
    }
}
