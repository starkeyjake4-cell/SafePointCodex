package hammer.test;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record EditMiniBlockPayload(
        BlockPos pos,
        int sx,
        int sy,
        int sz,
        int pixels,
        boolean filled
) implements CustomPacketPayload {

    public static final Type<EditMiniBlockPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    TestMod.MOD_ID,
                    "edit_mini_block"
            ));

    public static final StreamCodec<RegistryFriendlyByteBuf, EditMiniBlockPayload> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public EditMiniBlockPayload decode(RegistryFriendlyByteBuf buf) {
                    BlockPos pos = buf.readBlockPos();
                    int sx = buf.readVarInt();
                    int sy = buf.readVarInt();
                    int sz = buf.readVarInt();
                    int pixels = buf.readVarInt();
                    boolean filled = buf.readBoolean();
                    return new EditMiniBlockPayload(pos, sx, sy, sz, pixels, filled);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, EditMiniBlockPayload payload) {
                    buf.writeBlockPos(payload.pos());
                    buf.writeVarInt(payload.sx());
                    buf.writeVarInt(payload.sy());
                    buf.writeVarInt(payload.sz());
                    buf.writeVarInt(payload.pixels());
                    buf.writeBoolean(payload.filled());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
