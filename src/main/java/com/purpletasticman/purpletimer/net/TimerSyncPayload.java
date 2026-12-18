package com.purpletasticman.purpletimer.net;

import com.purpletasticman.purpletimer.PurpleTimer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server tells one client about its own server-set timer. Sent as "time left", so clock differences don't matter.
 *
 * @author PurpletasticMan
 */
public record TimerSyncPayload(boolean active, long remainingMillis, long durationMillis) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<TimerSyncPayload> TYPE =
			new CustomPacketPayload.Type<>(PurpleTimer.id("timer_sync"));
	public static final StreamCodec<FriendlyByteBuf, TimerSyncPayload> CODEC =
			StreamCodec.ofMember(TimerSyncPayload::write, TimerSyncPayload::new);

	public TimerSyncPayload(FriendlyByteBuf buf) {
		this(buf.readBoolean(), buf.readVarLong(), buf.readVarLong());
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeBoolean(active);
		buf.writeVarLong(remainingMillis);
		buf.writeVarLong(durationMillis);
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
