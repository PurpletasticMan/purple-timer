// PurpleTimer by PurpletasticMan
package com.purpletasticman.purpletimer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.resources.Identifier;

public class PurpleTimerClient implements ClientModInitializer {
    private static long endAt = 0;

    public static void start(int seconds) {
        endAt = seconds <= 0 ? 0 : System.currentTimeMillis() + seconds * 1000L;
    }

    public static String time() {
        long left = endAt == 0 ? 0 : Math.max(0, (endAt - System.currentTimeMillis() + 999) / 1000);
        long h = left / 3600, m = left / 60 % 60, s = left % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s);
    }

    public static String name() {
        String nickname = Config.INSTANCE.nickname;
        if (nickname != null && !nickname.isBlank()) return nickname;
        return Minecraft.getInstance().player.getGameProfile().name();
    }

    public static void head(GuiGraphicsExtractor graphics, int x, int y, int size) {
        PlayerFaceExtractor.extractRenderState(graphics, Minecraft.getInstance().player.getSkin(), x, y, size);
    }

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(TimerPayload.TYPE, (payload, context) -> start(payload.seconds()));
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> start(0));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("purpletimer", "hud"), (graphics, delta) -> {
            Minecraft client = Minecraft.getInstance();
            // Stays for 10 seconds after reaching zero, then hides.
            if (client.player == null || endAt == 0 || System.currentTimeMillis() > endAt + 10000) return;
            Config config = Config.INSTANCE;
            String name = name();
            int textWidth = Math.max(client.font.width(name), client.font.width(time()));
            int width = textWidth + 38, x = graphics.guiWidth() - width - 4, y = 4;
            graphics.fill(x + 2, y + 2, x + width + 2, y + 34, config.dark());
            graphics.fill(x, y, x + width, y + 32, config.main());
            head(graphics, x + 5, y + 5, 22);
            int centre = x + 32 + textWidth / 2;
            graphics.text(client.font, name, centre - client.font.width(name) / 2, y + 7, config.textColor(), false);
            graphics.text(client.font, time(), centre - client.font.width(time()) / 2, y + 18, config.textColor(), false);
        });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof PauseScreen)) return;
            var widgets = Screens.getWidgets(screen);
            if (widgets.isEmpty()) return;
            // Sit to the right of the last small icon button (this also dodges icons added by other mods).
            AbstractWidget last = null;
            for (AbstractWidget widget : widgets) {
                if (widget.getWidth() == 20 && widget.getHeight() == 20 && (last == null || widget.getX() > last.getX())) {
                    last = widget;
                }
            }
            int x = last == null ? width / 2 + 106 : last.getX() + 24;
            int y = last == null ? height / 4 + 56 : last.getY();
            widgets.add(new IconButton(x, y, () -> client.gui.setScreen(new TimerScreen(screen))));
        });
    }
}
