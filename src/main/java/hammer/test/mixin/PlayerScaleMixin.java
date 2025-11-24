package hammer.test.mixin;

import hammer.test.PlayerScaleHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class PlayerScaleMixin {

    /**
     * After the normal jump is applied, scale the player's vertical velocity
     * so that smaller players jump lower, but not linearly.
     *
     * We use sqrt(scale) so:
     * - scale = 1.0 -> factor = 1.0  (vanilla jump)
     * - scale = 0.5 -> factor ~ 0.707 (can still jump onto slabs)
     * - scale = 0.07 -> factor ~ 0.264 (tiny hop, world feels huge)
     */
    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void testmod$scaleJumpHeight(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        // Only affect players
        if (!(self instanceof Player player)) {
            return;
        }

        double scale = PlayerScaleHelper.getScale(player);

        // Full size → no modification
        if (scale >= 0.999D) {
            return;
        }

        Vec3 vel = player.getDeltaMovement();

        // Non-linear jump scaling: sqrt so it's not too brutally nerfed
        double factor = Math.sqrt(scale);

        player.setDeltaMovement(vel.x, vel.y * factor, vel.z);
    }

    /**
     * Scale how high the player can "step up" blocks without jumping.
     *
     * In Mojang mappings 1.21.x this is LivingEntity.maxUpStep().
     * Smaller scale => smaller step height.
     */
    @Inject(method = "maxUpStep", at = @At("RETURN"), cancellable = true)
    private void testmod$scaleStepHeight(CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (!(self instanceof Player player)) {
            return; // only touch players, not every mob
        }

        double scale = PlayerScaleHelper.getScale(player);

        // Full size → keep vanilla step height (can walk up slabs etc.)
        if (scale >= 0.999D) {
            return;
        }

        float original = cir.getReturnValue();

        // Simple proportional scaling:
        // scale = 1.0 → original step height (~0.6, walk up slabs)
        // scale = 0.5 → ~0.3 (can't walk up slabs)
        // scale ~ 0.07 → ~0.04 (basically no auto-step)
        float scaled = (float) (original * scale);

        cir.setReturnValue(scaled);
    }
}
