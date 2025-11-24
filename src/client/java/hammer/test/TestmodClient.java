package hammer.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class TestmodClient implements ClientModInitializer {

    // Used by MouseSensitivityMixin (and can be toggled from the GUI later)
    public static boolean ENABLE_SCALED_MOUSE = true;

    @Override
    public void onInitializeClient() {

        // 1) Mini block renderer for the BlockEntity (visuals A we'll flesh out later)
        BlockEntityRenderers.register(ModBlocks.MINI_BLOCK_ENTITY, MiniBlockRenderer::new);

        // 2) Sync scale from server -> client so rendering uses correct size
        ClientPlayNetworking.registerGlobalReceiver(
                SyncScalePayload.TYPE,
                (payload, context) -> {
                    Minecraft client = Minecraft.getInstance();
                    client.execute(() -> {
                        if (client.player != null) {
                            PlayerScaleHelper.setScale(client.player, payload.scale());
                        }
                    });
                }
        );

        // 3) Open the Shrinker GUI when the server tells us to
        ClientPlayNetworking.registerGlobalReceiver(
                OpenShrinkerPayload.TYPE,
                (payload, context) -> {
                    Minecraft client = Minecraft.getInstance();
                    client.execute(() -> {
                        if (client.player != null) {
                            client.setScreen(new ShrinkerScreen());
                        }
                    });
                }
        );
    }
}
