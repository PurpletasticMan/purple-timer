package com.purpletasticman.purpletimer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Buttons for the /timer command. */
public class ServerScreen extends Screen {
    private static final int W = 240, H = 130;
    private final Screen parent;
    private EditBox who, minutes, seconds;
    private int left, top;

    public ServerScreen(Screen parent) {
        super(Component.literal("Server Timer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        Config config = Config.INSTANCE;

        who = box(left + 70, top + 24, 110, 16, who == null ? "all" : who.getValue());
        minutes = box(left + 70, top + 48, 40, 4, minutes == null ? "5" : minutes.getValue());
        seconds = box(left + 70, top + 72, 40, 2, seconds == null ? "0" : seconds.getValue());

        addRenderableWidget(new FlatButton(left + 186, top + 24, 44, 16, "Next", config.dark(), this::nextPlayer));
        addRenderableWidget(new FlatButton(left + 120, top + 72, 50, 16, "GO", config.dark(),
                () -> send(number(minutes, 5999), number(seconds, 59))));
        addRenderableWidget(new FlatButton(left + 180, top + 72, 50, 16, "STOP", config.dark(), () -> send(0, 0)));
        addRenderableWidget(new FlatButton(left, top + H - 20, W, 20, "BACK", config.dark(), this::onClose));
    }

    private EditBox box(int x, int y, int width, int length, String value) {
        EditBox box = new EditBox(font, x, y, width, 16, Component.literal("Input"));
        box.setMaxLength(length);
        box.setValue(value);
        return addRenderableWidget(box);
    }

    /** Cycles through "all" and everyone online. */
    private void nextPlayer() {
        List<String> names = new ArrayList<>();
        names.add("all");
        minecraft.player.connection.getOnlinePlayers().forEach(info -> names.add(info.getProfile().name()));
        who.setValue(names.get((names.indexOf(who.getValue()) + 1) % names.size()));
    }

    private static int number(EditBox box, int max) {
        String text = box.getValue().trim();
        return text.matches("\\d{1,4}") ? Math.min(Integer.parseInt(text), max) : 0;
    }

    private void send(int m, int s) {
        String target = who.getValue().trim();
        if (target.matches("[A-Za-z0-9_]{1,16}")) {
            minecraft.player.connection.sendCommand("timer " + target + " " + m + " " + s);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Config config = Config.INSTANCE;
        g.fill(left + 4, top + 4, left + W + 4, top + H + 4, config.dark());
        g.fill(left, top, left + W, top + H, config.main());
        g.text(font, "Server:", left + 6, top + 6, config.textColor(), false);
        g.text(font, "Who", left + 14, top + 28, config.textColor(), false);
        g.text(font, "Minutes", left + 14, top + 52, config.textColor(), false);
        g.text(font, "Seconds", left + 14, top + 76, config.textColor(), false);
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
