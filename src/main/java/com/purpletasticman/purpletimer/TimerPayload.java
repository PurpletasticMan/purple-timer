package com.purpletasticman.purpletimer;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TimerPayload(int seconds) implements CustomPacketPayload {
    public static final Type<TimerPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("purpletimer", "start"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TimerPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, TimerPayload::seconds, TimerPayload::new);

    @Override
    public Type<TimerPayload> type() {
        return TYPE;
    }
}
