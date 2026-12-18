package com.purpletasticman.purpletimer.client.mixin;

import com.purpletasticman.purpletimer.client.PauseMenuButton;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the timer button to the pause menu. The high priority makes this run after other mods have added
 * their own buttons, so the timer button goes after theirs.
 *
 * @author PurpletasticMan
 */
@Mixin(value = PauseScreen.class, priority = 2000)
public abstract class PauseScreenMixin extends Screen {
	protected PauseScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void purpletimer$addTimerButton(CallbackInfo ci) {
		this.addRenderableWidget(PauseMenuButton.create(this));
	}
}
