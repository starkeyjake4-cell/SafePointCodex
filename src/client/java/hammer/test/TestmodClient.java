package hammer.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class TestmodClient implements ClientModInitializer {

    // Global toggle for scaled mouse sensitivity (used by MouseSensitivityMixin)
    public static boolean ENABLE_SCALED_MOUSE = true;

    @Override
    public void onInitializeClient() {

        // ✅ Register MiniBlock renderer (1.21.10 new BE renderer pipeline)
        BlockEntityRenderers.register(ModBlocks.MINI_BLOCK_ENTITY, MiniBlockRenderer::new);

        // ✅ Open the Shrinker GUI when the server sends the packet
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

        // ✅ Sync scale from server -> client so rendering uses correct size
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
    }
}
