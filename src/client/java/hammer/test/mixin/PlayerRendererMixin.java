package hammer.test.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import hammer.test.PlayerScaleHelper;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.entity.player.PlayerRenderer")
public abstract class PlayerRendererMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void shrinkmod$scalePlayer(
            AbstractClientPlayer player,
            float yaw,
            float tickDelta,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            CallbackInfo ci
    ) {
        float scale = (float) PlayerScaleHelper.getScale(player);
        poseStack.scale(scale, scale, scale);
    }
}
