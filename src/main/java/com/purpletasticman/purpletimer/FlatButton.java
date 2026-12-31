package com.purpletasticman.purpletimer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** Flat coloured button like the mockups. */
public class FlatButton extends AbstractButton {
    private final int color;
    private final Runnable action;

    public FlatButton(int x, int y, int width, int height, String label, int color, Runnable action) {
        super(x, y, width, height, Component.literal(label));
        this.color = color;
        this.action = action;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        if (active && isHoveredOrFocused()) {
            g.fill(getX() - 1, getY() - 1, getX() + width + 1, getY() + height + 1, 0xFFFFFFFF);
        }
        g.fill(getX(), getY(), getX() + width, getY() + height, active ? color : 0xFF777777);
        g.centeredText(Minecraft.getInstance().font, getMessage(), getX() + width / 2, getY() + (height - 8) / 2,
                active ? 0xFFFFFFFF : 0xFFBBBBBB);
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
