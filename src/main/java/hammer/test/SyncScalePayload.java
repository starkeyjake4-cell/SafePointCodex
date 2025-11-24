package hammer.test;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncScalePayload(double scale) implements CustomPacketPayload {

    public static final Type<SyncScalePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    TestMod.MOD_ID,
                    "sync_scale"
            ));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncScalePayload> STREAM_CODEC =
            new StreamCodec<RegistryFriendlyByteBuf, SyncScalePayload>() {
                @Override
                public SyncScalePayload decode(RegistryFriendlyByteBuf buf) {
                    double s = buf.readDouble();
                    return new SyncScalePayload(s);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, SyncScalePayload payload) {
                    buf.writeDouble(payload.scale());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
