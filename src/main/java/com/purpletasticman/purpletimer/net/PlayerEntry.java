package com.purpletasticman.purpletimer.net;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

/**
 * One online player in the server screen list.
 *
 * @author PurpletasticMan
 */
public record PlayerEntry(UUID id, String name, boolean running) {
	void write(FriendlyByteBuf buf) {
		buf.writeUUID(id);
		buf.writeUtf(name, 64);
		buf.writeBoolean(running);
	}

	static PlayerEntry read(FriendlyByteBuf buf) {
		return new PlayerEntry(buf.readUUID(), buf.readUtf(64), buf.readBoolean());
	}
}
