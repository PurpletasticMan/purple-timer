package com.purpletasticman.purpletimer.server;

import com.purpletasticman.purpletimer.PurpleTimer;
import com.purpletasticman.purpletimer.net.PlayerEntry;
import com.purpletasticman.purpletimer.net.ServerInfoPayload;
import com.purpletasticman.purpletimer.net.TimerCommandPayload;
import com.purpletasticman.purpletimer.net.TimerSyncPayload;
import com.purpletasticman.purpletimer.util.TimeFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Keeps the timers that ops have started for players, and handles the op commands.
 * Only touched from the server thread.
 *
 * @author PurpletasticMan
 */
public final class ServerTimers {
	private static final Map<UUID, Timer> TIMERS = new HashMap<>();

	private static final class Timer {
		long endsAt;
		long duration;

		Timer(long endsAt, long duration) {
			this.endsAt = endsAt;
			this.duration = duration;
		}
	}

	private ServerTimers() {
	}

	public static boolean isOp(MinecraftServer server, ServerPlayer player) {
		return server.getPlayerList().isOp(player.nameAndId());
	}

	/** Answers an info request: op status, and (for ops only) the list of online players. */
	public static void sendInfo(MinecraftServer server, ServerPlayer player) {
		boolean op = isOp(server, player);
		List<PlayerEntry> entries = new ArrayList<>();
		if (op) {
			long now = System.currentTimeMillis();
			for (ServerPlayer online : server.getPlayerList().getPlayers()) {
				Timer timer = TIMERS.get(online.getUUID());
				boolean running = timer != null && timer.endsAt > now;
				entries.add(new PlayerEntry(online.getUUID(), online.getName().getString(), running));
			}
		}
		ServerPlayNetworking.send(player, new ServerInfoPayload(op, entries));
	}

	public static void handleCommand(MinecraftServer server, ServerPlayer sender, TimerCommandPayload command) {
		if (!isOp(server, sender)) {
			PurpleTimer.LOGGER.warn("{} tried to use the Purple Timer server controls without being an op",
					sender.getName().getString());
			return;
		}

		long seconds = Math.max(0, Math.min(command.seconds(), TimeFormat.MAX_SECONDS));
		long now = System.currentTimeMillis();

		for (UUID id : command.targets()) {
			ServerPlayer target = server.getPlayerList().getPlayer(id);
			if (target == null) {
				continue;
			}
			switch (command.action()) {
				case START -> {
					if (seconds > 0) {
						TIMERS.put(id, new Timer(now + seconds * 1000, seconds * 1000));
					}
				}
				case STOP -> TIMERS.remove(id);
				case ADD -> {
					Timer timer = TIMERS.get(id);
					if (timer != null && timer.endsAt > now && seconds > 0) {
						timer.endsAt += seconds * 1000;
						timer.duration += seconds * 1000;
					}
				}
			}
			sendTimer(target);
		}

		// refresh the op's player list so the "running" markers are up to date
		sendInfo(server, sender);
	}

	/** Called when a player joins, so a timer that is still running carries over a reconnect. */
	public static void syncOnJoin(ServerPlayer player) {
		Timer timer = TIMERS.get(player.getUUID());
		if (timer != null && timer.endsAt > System.currentTimeMillis()) {
			sendTimer(player);
		}
	}

	private static void sendTimer(ServerPlayer player) {
		if (!ServerPlayNetworking.canSend(player, TimerSyncPayload.TYPE)) {
			return; // this player does not have the mod
		}
		Timer timer = TIMERS.get(player.getUUID());
		long now = System.currentTimeMillis();
		if (timer == null || timer.endsAt <= now) {
			ServerPlayNetworking.send(player, new TimerSyncPayload(false, 0, 0));
		} else {
			ServerPlayNetworking.send(player, new TimerSyncPayload(true, timer.endsAt - now, timer.duration));
		}
	}

	/** Every ten seconds, forget timers that finished a while ago. */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 200 != 0) {
			return;
		}
		long cutoff = System.currentTimeMillis() - 10_000;
		TIMERS.values().removeIf(timer -> timer.endsAt < cutoff);
	}

	public static void clear() {
		TIMERS.clear();
	}
}
