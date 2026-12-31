package com.purpletasticman.purpletimer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** Orange clock button in the Game Menu. */
public class IconButton extends AbstractButton {
    private final Runnable action;

    public IconButton(int x, int y, Runnable action) {
        super(x, y, 20, 20, Component.literal("Purple Timer"));
        this.action = action;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY();
        g.fill(x, y, x + 20, y + 20, isHoveredOrFocused() ? 0xFFFFFFFF : 0xFF000000);
        g.fill(x + 1, y + 1, x + 19, y + 19, 0xFFFF914D);
        g.fill(x + 6, y + 4, x + 14, y + 16, 0xFFFFFFFF);
        g.fill(x + 4, y + 6, x + 16, y + 14, 0xFFFFFFFF);
        g.fill(x + 9, y + 6, x + 11, y + 11, 0xFF000000);
        g.fill(x + 11, y + 9, x + 14, y + 11, 0xFF000000);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
