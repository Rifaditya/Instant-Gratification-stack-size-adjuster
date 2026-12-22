package net.instantgratification.stacksizeadjuster.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record StackSizeLimitSyncPayload(int limit64, int limit16, int limit1, int stewLimit) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<StackSizeLimitSyncPayload> TYPE = new CustomPacketPayload.Type<>(
        ResourceLocation.fromNamespaceAndPath("stack-size-adjuster", "sync_limit")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, StackSizeLimitSyncPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        StackSizeLimitSyncPayload::limit64,
        ByteBufCodecs.VAR_INT,
        StackSizeLimitSyncPayload::limit16,
        ByteBufCodecs.VAR_INT,
        StackSizeLimitSyncPayload::limit1,
        ByteBufCodecs.VAR_INT,
        StackSizeLimitSyncPayload::stewLimit,
        StackSizeLimitSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
