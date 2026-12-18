package com.purpletasticman.purpletimer.client;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin;

/**
 * Draws a player's head. All the skin related calls live here so they are easy to fix if Mojang changes them.
 *
 * @author PurpletasticMan
 */
public final class HeadRenderer {
	private HeadRenderer() {
	}

	public static void draw(GuiGraphicsExtractor graphics, UUID id, int x, int y, int size) {
		PlayerSkin skin = null;
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		if (connection != null) {
			PlayerInfo info = connection.getPlayerInfo(id);
			if (info != null) {
				skin = info.getSkin();
			}
		}
		if (skin == null) {
			skin = DefaultPlayerSkin.get(id);
		}
		PlayerFaceExtractor.extractRenderState(graphics, skin, x, y, size);
	}
}
