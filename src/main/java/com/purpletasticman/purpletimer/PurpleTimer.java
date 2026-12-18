package com.purpletasticman.purpletimer;

import com.purpletasticman.purpletimer.net.InfoRequestPayload;
import com.purpletasticman.purpletimer.net.ServerInfoPayload;
import com.purpletasticman.purpletimer.net.TimerCommandPayload;
import com.purpletasticman.purpletimer.net.TimerSyncPayload;
import com.purpletasticman.purpletimer.server.ServerTimers;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Purple Timer - common entrypoint (runs on the client and on the server).
 * Registers the packets and the server side timer logic.
 *
 * @author PurpletasticMan
 */
public class PurpleTimer implements ModInitializer {
	public static final String MOD_ID = "purpletimer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(InfoRequestPayload.TYPE, InfoRequestPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(TimerCommandPayload.TYPE, TimerCommandPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ServerInfoPayload.TYPE, ServerInfoPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(TimerSyncPayload.TYPE, TimerSyncPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(InfoRequestPayload.TYPE,
				(payload, context) -> ServerTimers.sendInfo(context.server(), context.player()));
		ServerPlayNetworking.registerGlobalReceiver(TimerCommandPayload.TYPE,
				(payload, context) -> ServerTimers.handleCommand(context.server(), context.player(), payload));

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ServerTimers.syncOnJoin(handler.getPlayer()));
		ServerTickEvents.END_SERVER_TICK.register(ServerTimers::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerTimers.clear());

		LOGGER.info("Purple Timer loaded - made by PurpletasticMan");
	}
}
