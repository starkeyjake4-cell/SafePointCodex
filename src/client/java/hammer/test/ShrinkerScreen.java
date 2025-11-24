package hammer.test;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ShrinkerScreen extends Screen {

    private ScaleSlider slider;
    private Button mouseToggleButton;
    private Button gravityToggleButton;

    public ShrinkerScreen() {
        super(Component.literal("Shrinker"));
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        double initialScale = 1.0D; // start at normal size

        // Slider that maps 0..1 -> MIN_SCALE..MAX_SCALE
        this.slider = this.addRenderableWidget(
                new ScaleSlider(
                        centerX - 100,
                        centerY - 10,
                        200,
                        20,
                        initialScale
                )
        );

        // APPLY button – sends chosen scale to the server
        this.addRenderableWidget(
                Button.builder(Component.literal("Apply"), button -> {
                    double scale = slider.getScale();
                    ClientPlayNetworking.send(new SetScalePayload(scale));
                }).bounds(centerX - 100, centerY + 20, 90, 20).build()
        );

        // RESET button – back to 1.0x and tell server
        this.addRenderableWidget(
                Button.builder(Component.literal("Reset"), button -> {
                    slider.setScale(1.0D);
                    ClientPlayNetworking.send(new SetScalePayload(1.0D));
                }).bounds(centerX + 10, centerY + 20, 90, 20).build()
        );

        // Mouse sensitivity toggle button
        this.mouseToggleButton = this.addRenderableWidget(
                Button.builder(mouseToggleLabel(), button -> {
                    TestmodClient.ENABLE_SCALED_MOUSE = !TestmodClient.ENABLE_SCALED_MOUSE;
                    button.setMessage(mouseToggleLabel());
                }).bounds(centerX - 100, centerY + 44, 200, 20).build()
        );

        // Gravity scaling toggle button (same style)
        this.gravityToggleButton = this.addRenderableWidget(
                Button.builder(gravityToggleLabel(), button -> {
                    TestMod.ENABLE_SCALED_GRAVITY = !TestMod.ENABLE_SCALED_GRAVITY;
                    button.setMessage(gravityToggleLabel());
                }).bounds(centerX - 100, centerY + 68, 200, 20).build()
        );
    }

    private static Component mouseToggleLabel() {
        return Component.literal(
                "Mouse scaling: " + (TestmodClient.ENABLE_SCALED_MOUSE ? "ON" : "OFF")
        );
    }

    private static Component gravityToggleLabel() {
        return Component.literal(
                "Gravity scaling: " + (TestMod.ENABLE_SCALED_GRAVITY ? "ON" : "OFF")
        );
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Let Screen handle background; don’t call blur/transparent manually
        super.render(graphics, mouseX, mouseY, delta);

        // Title text above the slider
        graphics.drawCenteredString(
                this.font,
                this.title,
                this.width / 2,
                this.height / 2 - 40,
                0xFFFFFF
        );
    }

    // ------------------------
    // Slider inner class
    // ------------------------
    private static class ScaleSlider extends AbstractSliderButton {

        public ScaleSlider(int x, int y, int width, int height, double initialScale) {
            // value is 0..1 – we'll map to MIN_SCALE..MAX_SCALE ourselves
            super(x, y, width, height, Component.empty(), 0.0D);
            this.setScale(initialScale);
        }

        private static double normalize(double scale) {
            double min = TestMod.MIN_SCALE;
            double max = TestMod.MAX_SCALE;
            return Mth.clamp((scale - min) / (max - min), 0.0D, 1.0D);
        }

        private static double denormalize(double value) {
            double min = TestMod.MIN_SCALE;
            double max = TestMod.MAX_SCALE;
            return Mth.lerp(Mth.clamp(value, 0.0D, 1.0D), min, max);
        }

        @Override
        protected void updateMessage() {
            double s = getScale();
            this.setMessage(Component.literal(String.format("Scale: %.2fx", s)));
        }

        @Override
        protected void applyValue() {
            // We only actually apply when the user presses the Apply button
        }

        public void setScale(double scale) {
            this.value = normalize(scale);
            this.updateMessage();
        }

        public double getScale() {
            return denormalize(this.value);
        }
    }
}
