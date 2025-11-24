package hammer.test;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class TestMod implements ModInitializer {

    public static final String MOD_ID = "testmod";

    // Min and max scale; 1.0 = normal
    public static final double MIN_SCALE = 0.07D;
    public static final double MAX_SCALE = 1.0D;

    // Used by PlayerGravityMixin
    public static boolean ENABLE_SCALED_GRAVITY = true;

    @Override
    public void onInitialize() {
        // Register items and blocks
        ModBlocks.init();
        ModItems.init();


        // ---- Register packet types ----
        PayloadTypeRegistry.playS2C().register(
                OpenShrinkerPayload.TYPE,
                OpenShrinkerPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playS2C().register(
                SyncScalePayload.TYPE,
                SyncScalePayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                SetScalePayload.TYPE,
                SetScalePayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                EditMiniBlockPayload.TYPE,
                EditMiniBlockPayload.STREAM_CODEC
        );

        // ---- Handle scale updates from client (slider / item) ----
        ServerPlayNetworking.registerGlobalReceiver(
                SetScalePayload.TYPE,
                (payload, context) -> {
                    Player player = context.player();
                    if (player instanceof ServerPlayer sp) {
                        double scale = payload.scale();

                        // Server: store scale + adjust speed
                        PlayerScaleHelper.setScale(sp, scale);

                        // Sync to client so renderer sees the same scale
                        ServerPlayNetworking.send(sp, new SyncScalePayload(scale));
                    }
                }
        );

        // ---- Handle mini-block edits from client ----
        ServerPlayNetworking.registerGlobalReceiver(
                EditMiniBlockPayload.TYPE,
                (payload, context) -> {
                    Player player = context.player();
                    if (!(player instanceof ServerPlayer sp)) {
                        return;
                    }

                    Level level = sp.level();
                    BlockPos pos = payload.pos();
                    int sx = payload.sx();
                    int sy = payload.sy();
                    int sz = payload.sz();
                    int pixels = payload.pixels();
                    boolean filled = payload.filled();

                    // Simple cube "brush" on server
                    for (int dx = 0; dx < pixels; dx++) {
                        for (int dy = 0; dy < pixels; dy++) {
                            for (int dz = 0; dz < pixels; dz++) {
                                int gx = sx + dx;
                                int gy = sy + dy;
                                int gz = sz + dz;
                                MiniBlockHelper.editMini(level, pos, gx, gy, gz, filled);
                            }
                        }
                    }
                }
        );

        // ---- Reset scale on respawn (/kill, void, etc.) ----
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            // Force them back to normal size and speed
            PlayerScaleHelper.reset(newPlayer);
        });
    }
}
