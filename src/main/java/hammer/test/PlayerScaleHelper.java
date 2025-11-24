package hammer.test;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class PlayerScaleHelper {

    // 1.21+: attribute modifier id uses ResourceLocation, not UUID
    private static final ResourceLocation SPEED_MOD_ID =
            ResourceLocation.fromNamespaceAndPath(TestMod.MOD_ID, "speed_scale");

    /**
     * Single source of truth for scale:
     * We read it straight from the SCALE attribute.
     */
    public static double getScale(Player player) {
        AttributeInstance scaleAttr = player.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            return scaleAttr.getBaseValue(); // or getValue(), but base is fine here
        }
        return 1.0D;
    }

    /**
     * Set scale: clamp, write to SCALE attribute, and adjust speed accordingly.
     */
    public static void setScale(Player player, double rawScale) {
        double scale = Mth.clamp(rawScale, TestMod.MIN_SCALE, TestMod.MAX_SCALE);

        // Write actual scale to the SCALE attribute
        AttributeInstance scaleAttr = player.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(scale);
        }

        applySpeed(player, scale);
    }

    /**
     * Hard reset back to normal size and speed.
     */
    public static void reset(Player player) {
        // Reset SCALE attribute
        AttributeInstance scaleAttr = player.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(1.0D);
        }

        clearSpeed(player);
    }

    // ---- Speed helpers ----

    private static void clearSpeed(Player player) {
        AttributeInstance inst = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (inst == null) {
            return;
        }

        inst.removeModifier(SPEED_MOD_ID);
    }

    private static void applySpeed(Player player, double scale) {
        AttributeInstance inst = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (inst == null) {
            return;
        }

        // Remove any old modifier from us
        inst.removeModifier(SPEED_MOD_ID);

        double base = inst.getBaseValue();

        // 🔹 Smaller = slower (world feels bigger)
        // scale = 1.0   -> factor = 1.0   (normal speed)
        // scale = 0.5   -> factor = 0.5   (2x slower)
        // scale = 0.1   -> factor = 0.1   (10x slower)
        double factor = scale;

        double newValue = base * factor;
        double diff = newValue - base;

        // If effectively no change, don't add a modifier
        if (Math.abs(diff) < 1.0E-6) {
            return;
        }

        inst.addPermanentModifier(
                new AttributeModifier(SPEED_MOD_ID, diff, AttributeModifier.Operation.ADD_VALUE)
        );
    }
}
