package com.purpletasticman.purpletimer.net;

import com.purpletasticman.purpletimer.PurpleTimer;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server tells the client if the player is an op, plus the player list (the list is empty for non-ops).
 *
 * @author PurpletasticMan
 */
public record ServerInfoPayload(boolean op, List<PlayerEntry> players) implements CustomPacketPayload {
	private static final int MAX_PLAYERS = 1024;

	public static final CustomPacketPayload.Type<ServerInfoPayload> TYPE =
			new CustomPacketPayload.Type<>(PurpleTimer.id("server_info"));
	public static final StreamCodec<FriendlyByteBuf, ServerInfoPayload> CODEC =
			StreamCodec.ofMember(ServerInfoPayload::write, ServerInfoPayload::new);

	public ServerInfoPayload(FriendlyByteBuf buf) {
		this(buf.readBoolean(), readPlayers(buf));
	}

	private static List<PlayerEntry> readPlayers(FriendlyByteBuf buf) {
		int count = buf.readVarInt();
		if (count > MAX_PLAYERS) {
			throw new DecoderException("Too many players in Purple Timer info packet: " + count);
		}
		List<PlayerEntry> list = new ArrayList<>(count);
		for (int i = 0; i < count; i++) {
			list.add(PlayerEntry.read(buf));
		}
		return list;
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeBoolean(op);
		buf.writeVarInt(players.size());
		for (PlayerEntry entry : players) {
			entry.write(buf);
		}
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
