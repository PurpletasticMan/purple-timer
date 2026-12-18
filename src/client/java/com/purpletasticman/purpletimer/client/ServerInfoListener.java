package com.purpletasticman.purpletimer.client;

/**
 * Implemented by screens that need to redraw when the server sends new info.
 *
 * @author PurpletasticMan
 */
public interface ServerInfoListener {
	void onServerInfo();
}
