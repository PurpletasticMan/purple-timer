package com.purpletasticman.purpletimer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private static final int W = 240, H = 176;
    private final Screen parent;
    private EditBox color, nickname;
    private int left, top;
    private String error = "";

    public SettingsScreen(Screen parent) {
        super(Component.literal("Timer Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        Config config = Config.INSTANCE;
        // Keep typed text if the window is resized.
        String oldColor = color == null ? String.format("#%06X", config.color) : color.getValue();
        String oldName = nickname == null ? config.nickname : nickname.getValue();

        color = new EditBox(font, left + 80, top + 24, 150, 16, Component.literal("Colour"));
        color.setMaxLength(20);
        color.setValue(oldColor);
        addRenderableWidget(color);

        for (int i = 0; i < Config.COLORS.length; i++) {
            String name = Config.NAMES.get(i);
            addRenderableWidget(new FlatButton(left + 14 + i % 8 * 27, top + 48 + i / 8 * 20, 22, 16, "",
                    0xFF000000 | Config.COLORS[i], () -> color.setValue(name)));
        }
        addRenderableWidget(new FlatButton(left + 14, top + 90, 212, 16, "Default purple", 0xFF8E1CFF,
                () -> color.setValue("#A652FF")));

        nickname = new EditBox(font, left + 80, top + 116, 150, 16, Component.literal("Nickname"));
        nickname.setMaxLength(24);
        nickname.setValue(oldName == null ? "" : oldName);
        addRenderableWidget(nickname);

        addRenderableWidget(new FlatButton(left, top + H - 20, W, 20, "SAVE", config.dark(), this::save));
    }

    private void save() {
        int parsed = Config.parse(color.getValue());
        if (parsed < 0) {
            error = "Use #RRGGBB or a colour name";
            return;
        }
        Config.INSTANCE.color = parsed;
        Config.INSTANCE.nickname = nickname.getValue().trim();
        Config.INSTANCE.save();
        onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Config config = Config.INSTANCE;
        g.fill(left + 4, top + 4, left + W + 4, top + H + 4, config.dark());
        g.fill(left, top, left + W, top + H, config.main());
        g.text(font, "Settings:", left + 6, top + 6, config.textColor(), false);
        g.text(font, "Colour", left + 14, top + 28, config.textColor(), false);
        g.text(font, "Nickname", left + 14, top + 120, config.textColor(), false);
        g.text(font, error, left + 14, top + 140, 0xFFFF2222, true);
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
