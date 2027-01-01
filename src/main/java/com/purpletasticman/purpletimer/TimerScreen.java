package com.purpletasticman.purpletimer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

public class TimerScreen extends Screen {
    private static final int W = 300, H = 160, SIDE = 90;
    private final Screen parent;
    private EditBox input;
    private int left, top;

    public TimerScreen(Screen parent) {
        super(Component.literal("Timer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        int split = left + W - SIDE;
        Config config = Config.INSTANCE;

        input = new EditBox(font, split + 6, top + 28, 50, 16, Component.literal("Time"));
        input.setMaxLength(8);
        input.setValue("05:00");
        addRenderableWidget(input);
        addRenderableWidget(new FlatButton(split + 60, top + 28, 26, 16, "GO", config.dark(), () -> {
            int seconds = parse(input.getValue());
            if (seconds >= 0) PurpleTimerClient.start(seconds);
            else input.setValue("");
        }));
        addRenderableWidget(new FlatButton(left, top + H - 20, W - SIDE - 1, 20, "SETTINGS", config.dark(),
                () -> minecraft.gui.setScreen(new SettingsScreen(this))));
        FlatButton server = new FlatButton(split + 1, top + H - 20, SIDE - 1, 20, "SERVER", config.dark(),
                () -> minecraft.gui.setScreen(new ServerScreen(this)));
        // Only operators can use the server screen.
        server.active = minecraft.player != null
                && minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        addRenderableWidget(server);
    }

    /** "90" = 90 seconds, "5:00" = 5 minutes, "1:00:00" = 1 hour. 0 stops. Returns -1 if invalid. */
    private static int parse(String text) {
        if (!text.matches("\\d{1,6}(:\\d{1,2}){0,2}")) return -1;
        int total = 0;
        for (String part : text.split(":")) total = total * 60 + Integer.parseInt(part);
        return Math.min(total, 359999);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Config config = Config.INSTANCE;
        g.fill(left + 4, top + 4, left + W + 4, top + H + 4, config.dark());
        g.fill(left, top, left + W, top + H, config.main());
        g.fill(left + W - SIDE, top, left + W - SIDE + 1, top + H, 0xFF000000);
        g.text(font, "Timer:", left + 6, top + 6, config.textColor(), false);
        if (minecraft.player != null) {
            PurpleTimerClient.head(g, left + 10, top + 26, 20);
            g.text(font, PurpleTimerClient.name(), left + 36, top + 32, config.textColor(), false);
            String time = PurpleTimerClient.time();
            g.text(font, time, left + W - SIDE - 8 - font.width(time), top + 32, config.textColor(), false);
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
