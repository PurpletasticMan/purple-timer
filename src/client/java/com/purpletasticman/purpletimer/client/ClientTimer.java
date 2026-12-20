package com.purpletasticman.purpletimer.client;

import com.purpletasticman.purpletimer.net.InfoRequestPayload;
import com.purpletasticman.purpletimer.net.PlayerEntry;
import com.purpletasticman.purpletimer.net.ServerInfoPayload;
import com.purpletasticman.purpletimer.net.TimerCommandPayload;
import com.purpletasticman.purpletimer.net.TimerSyncPayload;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/**
 * Everything the client knows about timers: the local one (only this player sees it)
 * and the one an op started from the server.
 *
 * @author PurpletasticMan
 */
public final class ClientTimer {
	public enum Phase {
		IDLE,
		RUNNING,
		FINISHED
	}

	public record View(Phase phase, long remainingMs, long durationMs, boolean fromServer) {
	}

	private static final long FINISHED_SHOWN_MS = 8000;

	private static boolean localRunning;
	private static long localEnd;
	private static long localDuration;

	private static boolean serverRunning;
	private static long serverEnd;
	private static long serverDuration;

	private static long finishedAt;
	private static boolean finishedFromServer;

	private static boolean serverOp;
	private static List<PlayerEntry> players = List.of();

	private ClientTimer() {
	}

	// ---- local timer ----

	public static void startLocal(long seconds) {
		localDuration = seconds * 1000;
		localEnd = System.currentTimeMillis() + localDuration;
		localRunning = true;
		finishedAt = 0;
	}

	public static void stopLocal() {
		localRunning = false;
		finishedAt = 0;
	}

	public static boolean isLocalRunning() {
		return localRunning;
	}

	// ---- server timer ----

	public static void onServerSync(TimerSyncPayload payload) {
		if (payload.active()) {
			serverRunning = true;
			serverDuration = payload.durationMillis();
			serverEnd = System.currentTimeMillis() + payload.remainingMillis();
			finishedAt = 0;
		} else {
			serverRunning = false;
			if (finishedFromServer) {
				finishedAt = 0;
			}
		}
	}

	public static void onServerInfo(ServerInfoPayload payload) {
		serverOp = payload.op();
		players = payload.players();
		if (Minecraft.getInstance().gui.screen() instanceof ServerInfoListener listener) {
			listener.onServerInfo();
		}
	}

	public static void requestServerInfo() {
		if (ClientPlayNetworking.canSend(InfoRequestPayload.TYPE)) {
			ClientPlayNetworking.send(new InfoRequestPayload());
		}
	}

	public static boolean canUseServerTab() {
		return serverOp && ClientPlayNetworking.canSend(TimerCommandPayload.TYPE);
	}

	public static List<PlayerEntry> players() {
		return players;
	}

	public static void sendCommand(TimerCommandPayload.Action action, long seconds, Collection<UUID> targets) {
		if (!canUseServerTab() || targets.isEmpty()) {
			return;
		}
		ClientPlayNetworking.send(new TimerCommandPayload(action, seconds, List.copyOf(targets)));
	}

	// ---- connection state ----

	public static void onJoin() {
		requestServerInfo();
	}

	public static void onDisconnect() {
		serverRunning = false;
		serverOp = false;
		players = List.of();
		if (finishedFromServer) {
			finishedAt = 0;
		}
	}

	// ---- ticking and display ----

	public static void tick(Minecraft client) {
		long now = System.currentTimeMillis();
		if (serverRunning && now >= serverEnd) {
			serverRunning = false;
			finish(client, true);
		}
		if (localRunning && now >= localEnd) {
			localRunning = false;
			finish(client, false);
		}
	}

	private static void finish(Minecraft client, boolean fromServer) {
		finishedAt = System.currentTimeMillis();
		finishedFromServer = fromServer;
		if (TimerConfig.get().playSound && client.getSoundManager() != null) {
			client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 1.2F, 1.0F));
		}
	}

	/** What should be shown right now. A server timer wins over the local one. */
	public static View view() {
		long now = System.currentTimeMillis();
		if (serverRunning) {
			return new View(Phase.RUNNING, Math.max(0, serverEnd - now), serverDuration, true);
		}
		if (localRunning) {
			return new View(Phase.RUNNING, Math.max(0, localEnd - now), localDuration, false);
		}
		if (finishedAt > 0 && now - finishedAt < FINISHED_SHOWN_MS) {
			return new View(Phase.FINISHED, 0, 0, finishedFromServer);
		}
		return new View(Phase.IDLE, 0, 0, false);
	}
}
