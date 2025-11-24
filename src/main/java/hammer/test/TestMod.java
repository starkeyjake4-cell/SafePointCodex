package hammer.test;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class TestMod implements ModInitializer {

    public static final String MOD_ID = "testmod";

    // Min and max player scale; 1.0 = normal size
    public static final double MIN_SCALE = 0.07D;
    public static final double MAX_SCALE = 1.0D;

    // Used by PlayerGravityMixin
    public static boolean ENABLE_SCALED_GRAVITY = true;

    @Override
    public void onInitialize() {
        // Register blocks / items
        ModBlocks.init();
        ModItems.init();
        ModItems.addToCreativeTabs();

        // ---------------------------
        // Register payload types
        // ---------------------------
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

        // ---------------------------
        // Handle SetScale from client
        // ---------------------------
        ServerPlayNetworking.registerGlobalReceiver(
                SetScalePayload.TYPE,
                (payload, context) -> {
                    ServerPlayer player = context.player();
                    if (player == null) return;

                    double requested = payload.scale();
                    double clamped = Mth.clamp(requested, MIN_SCALE, MAX_SCALE);

                    // Use Fabric's context.server() to execute on the main server thread
                    context.server().execute(() -> {
                        PlayerScaleHelper.setScale(player, clamped);
                        // Send updated scale back to client so rendering matches
                        ServerPlayNetworking.send(player, new SyncScalePayload(clamped));
                    });
                }
        );

        // ---------------------------
        // Handle mini-block edits (carve / place)
        // ---------------------------
        ServerPlayNetworking.registerGlobalReceiver(
                EditMiniBlockPayload.TYPE,
                (payload, context) -> {
                    ServerPlayer player = context.player();
                    if (player == null) return;

                    Level level = player.level();
                    BlockPos pos = payload.pos();

                    level.getServer().execute(() -> {
                        if (!level.isLoaded(pos)) {
                            return;
                        }

                        // Option B: voxel copies the block the player is holding
                        BlockState placeState = null;
                        if (payload.filled()) {
                            ItemStack stack = player.getMainHandItem();
                            if (stack.getItem() instanceof BlockItem blockItem) {
                                placeState = blockItem.getBlock().defaultBlockState();
                            }
                        }

                        int grid = MiniBlockEntity.GRID;
                        int pixels = payload.pixels();

                        for (int dx = 0; dx < pixels; dx++) {
                            for (int dy = 0; dy < pixels; dy++) {
                                for (int dz = 0; dz < pixels; dz++) {
                                    int gx = payload.sx() + dx;
                                    int gy = payload.sy() + dy;
                                    int gz = payload.sz() + dz;

                                    if (gx < 0 || gx >= grid ||
                                            gy < 0 || gy >= grid ||
                                            gz < 0 || gz >= grid) {
                                        continue;
                                    }

                                    BlockState voxelState = payload.filled() ? placeState : null;
                                    MiniBlockHelper.editMini(level, pos, gx, gy, gz, voxelState);
                                }
                            }
                        }
                    });
                }
        );

        // ---- Reset scale on respawn (/kill, void, etc.) ----
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            // Force them back to normal size and speed
            PlayerScaleHelper.reset(newPlayer);
        });
    }
}
