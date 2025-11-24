package hammer.test;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenShrinkerPayload() implements CustomPacketPayload {

    public static final Type<OpenShrinkerPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    TestMod.MOD_ID,
                    "open_shrinker"
            ));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenShrinkerPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenShrinkerPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
