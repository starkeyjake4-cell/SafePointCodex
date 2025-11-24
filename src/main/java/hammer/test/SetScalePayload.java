package hammer.test;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SetScalePayload(double scale) implements CustomPacketPayload {

    public static final Type<SetScalePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    TestMod.MOD_ID,
                    "set_scale"
            ));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetScalePayload> STREAM_CODEC =
            new StreamCodec<RegistryFriendlyByteBuf, SetScalePayload>() {
                @Override
                public SetScalePayload decode(RegistryFriendlyByteBuf buf) {
                    double s = buf.readDouble();
                    return new SetScalePayload(s);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, SetScalePayload payload) {
                    buf.writeDouble(payload.scale());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
