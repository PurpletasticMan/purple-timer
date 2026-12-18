package com.purpletasticman.purpletimer.net;

import com.purpletasticman.purpletimer.PurpleTimer;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * An op asks the server to start, stop or add time to the timers of the given players.
 * The server checks that the sender really is an op before doing anything.
 *
 * @author PurpletasticMan
 */
public record TimerCommandPayload(Action action, long seconds, List<UUID> targets) implements CustomPacketPayload {
	public enum Action {
		START,
		STOP,
		ADD
	}

	private static final int MAX_TARGETS = 1024;

	public static final CustomPacketPayload.Type<TimerCommandPayload> TYPE =
			new CustomPacketPayload.Type<>(PurpleTimer.id("timer_command"));
	public static final StreamCodec<FriendlyByteBuf, TimerCommandPayload> CODEC =
			StreamCodec.ofMember(TimerCommandPayload::write, TimerCommandPayload::new);

	public TimerCommandPayload(FriendlyByteBuf buf) {
		this(readAction(buf), buf.readVarLong(), readTargets(buf));
	}

	private static Action readAction(FriendlyByteBuf buf) {
		int index = buf.readVarInt();
		Action[] values = Action.values();
		if (index < 0 || index >= values.length) {
			throw new DecoderException("Bad Purple Timer action: " + index);
		}
		return values[index];
	}

	private static List<UUID> readTargets(FriendlyByteBuf buf) {
		int count = buf.readVarInt();
		if (count < 0 || count > MAX_TARGETS) {
			throw new DecoderException("Too many Purple Timer targets: " + count);
		}
		List<UUID> list = new ArrayList<>(count);
		for (int i = 0; i < count; i++) {
			list.add(buf.readUUID());
		}
		return list;
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeVarInt(action.ordinal());
		buf.writeVarLong(seconds);
		buf.writeVarInt(targets.size());
		for (UUID id : targets) {
			buf.writeUUID(id);
		}
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
