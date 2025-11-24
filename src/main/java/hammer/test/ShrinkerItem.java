package hammer.test;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class ShrinkerItem extends Item {

    private static final double STEP = 0.05D;

    public ShrinkerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {

        if (level.isClientSide()) {
            // client-handled animation only
            return InteractionResult.SUCCESS;
        }

        // Sneak + right click = step shrink
        if (player.isShiftKeyDown()) {
            double current = PlayerScaleHelper.getScale(player);
            double newScale = Mth.clamp(current - STEP, TestMod.MIN_SCALE, TestMod.MAX_SCALE);

            PlayerScaleHelper.setScale(player, newScale);

            player.displayClientMessage(
                    Component.literal("Scale: " + String.format("%.2f×", newScale)),
                    true
            );

            // sync to client for render & hitbox
            if (player instanceof ServerPlayer sp) {
                ServerPlayNetworking.send(sp, new SyncScalePayload(newScale));
            }

            return InteractionResult.SUCCESS;
        }

        // Normal right-click = open GUI
        if (player instanceof ServerPlayer sp) {
            ServerPlayNetworking.send(sp, new OpenShrinkerPayload());
        }

        return InteractionResult.SUCCESS;
    }
}
