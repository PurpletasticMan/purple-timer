package com.purpletasticman.purpletimer.client;

import com.purpletasticman.purpletimer.net.ServerInfoPayload;
import com.purpletasticman.purpletimer.net.TimerSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Purple Timer - client entrypoint.
 *
 * @author PurpletasticMan
 */
public class PurpleTimerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		TimerConfig.load();
		TimerHud.register();

		ClientPlayNetworking.registerGlobalReceiver(ServerInfoPayload.TYPE,
				(payload, context) -> ClientTimer.onServerInfo(payload));
		ClientPlayNetworking.registerGlobalReceiver(TimerSyncPayload.TYPE,
				(payload, context) -> ClientTimer.onServerSync(payload));

		ClientTickEvents.END_CLIENT_TICK.register(ClientTimer::tick);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ClientTimer.onJoin());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientTimer.onDisconnect());
	}
}
