package com.purpletasticman.purpletimer.client.screen;

import com.purpletasticman.purpletimer.client.ClientTimer;
import com.purpletasticman.purpletimer.client.HeadRenderer;
import com.purpletasticman.purpletimer.client.ServerInfoListener;
import com.purpletasticman.purpletimer.client.Theme;
import com.purpletasticman.purpletimer.client.TimerConfig;
import com.purpletasticman.purpletimer.util.TimeFormat;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The main timer screen, opened from the pause menu button.
 *
 * @author PurpletasticMan
 */
public class TimerScreen extends Screen implements ServerInfoListener {
	private static final int WIDTH = 250;
	private static final int HEIGHT = 170;
	private static final int BOX_WIDTH = 30;
	private static final int BOX_GAP = 12;

	// remembered between openings so you don't have to retype your favourite time
	private static String lastHours = "";
	private static String lastMinutes = "";
	private static String lastSeconds = "";

	private final Screen parent;
	private EditBox hoursBox;
	private EditBox minutesBox;
	private EditBox secondsBox;
	private Button startButton;
	private int left;
	private int top;
	private int boxX;
	private boolean lastRunningState;

	public TimerScreen(Screen parent) {
		super(Component.translatable("purpletimer.screen.timer"));
		this.parent = parent;
		ClientTimer.requestServerInfo();
	}

	@Override
	protected void init() {
		left = (this.width - WIDTH) / 2;
		top = (this.height - HEIGHT) / 2;
		this.addRenderableWidget(new PanelWidget(left, top, WIDTH, HEIGHT));

		boxX = left + WIDTH - 14 - (BOX_WIDTH * 3 + BOX_GAP * 2);
		int boxY = top + 30;
		hoursBox = createTimeBox(boxX, boxY, lastHours, value -> lastHours = value);
		minutesBox = createTimeBox(boxX + BOX_WIDTH + BOX_GAP, boxY, lastMinutes, value -> lastMinutes = value);
		secondsBox = createTimeBox(boxX + 2 * (BOX_WIDTH + BOX_GAP), boxY, lastSeconds, value -> lastSeconds = value);

		startButton = Button.builder(Component.empty(), button -> toggleTimer())
				.bounds(left + 10, top + HEIGHT - 76, WIDTH - 20, 24)
				.build();
		this.addRenderableWidget(startButton);

		int bottomY = top + HEIGHT - 38;
		Component settingsLabel = Component.translatable("purpletimer.timer.settings")
				.withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
		if (ClientTimer.canUseServerTab()) {
			int half = (WIDTH - 30) / 2;
			this.addRenderableWidget(Button.builder(settingsLabel, button -> this.minecraft.setScreen(new SettingsScreen(this)))
					.bounds(left + 10, bottomY, half, 24)
					.build());
			Component serverLabel = Component.translatable("purpletimer.timer.server")
					.withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
			this.addRenderableWidget(Button.builder(serverLabel, button -> this.minecraft.setScreen(new ServerScreen(this)))
					.bounds(left + 20 + half, bottomY, half, 24)
					.build());
		} else {
			this.addRenderableWidget(Button.builder(settingsLabel, button -> this.minecraft.setScreen(new SettingsScreen(this)))
					.bounds(left + 10, bottomY, WIDTH - 20, 24)
					.build());
		}

		refreshButtons();
	}

	private EditBox createTimeBox(int x, int y, String value, Consumer<String> remember) {
		EditBox box = new EditBox(this.font, x, y, BOX_WIDTH, 20, Component.empty());
		box.setMaxLength(2);
		box.setFilter(text -> text.matches("\\d*"));
		box.setHint(Component.literal("00").withStyle(ChatFormatting.DARK_GRAY));
		box.setValue(value);
		box.setResponder(text -> {
			remember.accept(text);
			refreshButtons();
		});
		this.addRenderableWidget(box);
		return box;
	}

	private static long parse(EditBox box) {
		String text = box.getValue();
		if (text.isEmpty()) {
			return 0;
		}
		try {
			return Long.parseLong(text);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private long enteredSeconds() {
		long total = parse(hoursBox) * 3600 + parse(minutesBox) * 60 + parse(secondsBox);
		return Math.min(total, TimeFormat.MAX_SECONDS);
	}

	private void toggleTimer() {
		if (ClientTimer.isLocalRunning()) {
			ClientTimer.stopLocal();
		} else {
			long seconds = enteredSeconds();
			if (seconds > 0) {
				ClientTimer.startLocal(seconds);
			}
		}
		refreshButtons();
	}

	private void refreshButtons() {
		if (startButton == null) {
			return;
		}
		boolean running = ClientTimer.isLocalRunning();
		lastRunningState = running;
		if (running) {
			startButton.setMessage(Component.translatable("purpletimer.timer.stop")
					.withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
			startButton.active = true;
		} else {
			startButton.setMessage(Component.translatable("purpletimer.timer.start")
					.withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
			startButton.active = enteredSeconds() > 0;
		}
	}

	@Override
	public void tick() {
		super.tick();
		// the timer can finish while this screen is open
		if (ClientTimer.isLocalRunning() != lastRunningState) {
			refreshButtons();
		}
	}

	/** The server told us something new (for example that we are an op), so show or hide the SERVER button. */
	@Override
	public void onServerInfo() {
		this.rebuildWidgets();
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(parent);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int accent = Theme.accent();

		graphics.text(this.font, Component.translatable("purpletimer.timer.title").withStyle(ChatFormatting.BOLD),
				left + 12, top + 11, accent, false);

		if (this.minecraft.player != null) {
			HeadRenderer.draw(graphics, this.minecraft.player.getUUID(), left + 12, top + 30, 24);
			String name = TimerConfig.get().displayName(this.minecraft.player.getName().getString());
			graphics.text(this.font, name, left + 44, top + 38, Theme.TEXT, false);
		}

		// the two colons between hours, minutes and seconds, and tiny labels under the boxes
		for (int i = 0; i < 2; i++) {
			int colonX = boxX + BOX_WIDTH * (i + 1) + BOX_GAP * i + BOX_GAP / 2 - 1;
			graphics.text(this.font, ":", colonX, top + 36, accent, false);
		}
		String[] units = {"h", "m", "s"};
		for (int i = 0; i < 3; i++) {
			int unitX = boxX + i * (BOX_WIDTH + BOX_GAP) + BOX_WIDTH / 2 - 2;
			graphics.text(this.font, units[i], unitX, top + 53, Theme.MUTED, false);
		}

		ClientTimer.View view = ClientTimer.view();
		Component status = switch (view.phase()) {
			case IDLE -> Component.translatable("purpletimer.timer.idle");
			case RUNNING -> Component.translatable(
					view.fromServer() ? "purpletimer.timer.running_server" : "purpletimer.timer.running",
					TimeFormat.format(view.remainingMs()));
			case FINISHED -> Component.translatable("purpletimer.timer.finished");
		};
		int statusColor = view.phase() == ClientTimer.Phase.IDLE ? Theme.MUTED : accent;
		graphics.text(this.font, status, left + 12, top + 74, statusColor, false);
	}
}
