package com.purpletasticman.purpletimer.net;

import com.purpletasticman.purpletimer.PurpleTimer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client asks the server "am I an op, and who is online?". Has no data.
 *
 * @author PurpletasticMan
 */
public record InfoRequestPayload() implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<InfoRequestPayload> TYPE =
			new CustomPacketPayload.Type<>(PurpleTimer.id("info_request"));
	public static final StreamCodec<FriendlyByteBuf, InfoRequestPayload> CODEC = StreamCodec.unit(new InfoRequestPayload());

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
