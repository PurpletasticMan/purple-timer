package com.purpletasticman.purpletimer.client.screen;

import com.purpletasticman.purpletimer.client.ClientTimer;
import com.purpletasticman.purpletimer.client.HeadRenderer;
import com.purpletasticman.purpletimer.client.ServerInfoListener;
import com.purpletasticman.purpletimer.client.Theme;
import com.purpletasticman.purpletimer.net.PlayerEntry;
import com.purpletasticman.purpletimer.net.TimerCommandPayload;
import com.purpletasticman.purpletimer.util.TimeFormat;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Op only. Pick players, set a time, press Start Selected. The plus buttons add more time to running timers.
 * The server checks op status again, so this screen is only a convenience.
 *
 * @author PurpletasticMan
 */
public class ServerScreen extends Screen implements ServerInfoListener {
	private static final int WIDTH = 320;
	private static final int HEIGHT = 200;
	private static final int ROWS = 5;

	private static String lastHours = "";
	private static String lastMinutes = "";
	private static String lastSeconds = "";

	private record PlusRow(Button button, EditBox box, long unitSeconds) {
	}

	private final Screen parent;
	private final Set<UUID> selected = new LinkedHashSet<>();
	private final List<PlusRow> plusRows = new ArrayList<>();
	private List<PlayerEntry> players = List.of();
	private int page;
	private int left;
	private int top;
	private EditBox hoursBox;
	private EditBox minutesBox;
	private EditBox secondsBox;
	private Button startSelected;
	private Button stopSelected;

	public ServerScreen(Screen parent) {
		super(Component.translatable("purpletimer.screen.server"));
		this.parent = parent;
		ClientTimer.requestServerInfo();
	}

	@Override
	protected void init() {
		plusRows.clear();
		players = ClientTimer.players();
		selected.removeIf(id -> players.stream().noneMatch(entry -> entry.id().equals(id)));
		int pages = Math.max(1, (players.size() + ROWS - 1) / ROWS);
		page = Math.min(page, pages - 1);

		left = (this.width - WIDTH) / 2;
		top = (this.height - HEIGHT) / 2;
		this.addRenderableWidget(new PanelWidget(left, top, WIDTH, HEIGHT));

		// "All" checkbox
		boolean allSelected = !players.isEmpty() && selected.size() == players.size();
		this.addRenderableWidget(toggle(left + 10, top + 26, allSelected, () -> {
			if (!players.isEmpty() && selected.size() == players.size()) {
				selected.clear();
			} else {
				players.forEach(entry -> selected.add(entry.id()));
			}
			this.rebuildWidgets();
		}));

		// player rows
		int first = page * ROWS;
		int last = Math.min(players.size(), first + ROWS);
		for (int i = first; i < last; i++) {
			PlayerEntry entry = players.get(i);
			int y = top + 46 + (i - first) * 20;
			this.addRenderableWidget(toggle(left + 10, y, selected.contains(entry.id()), () -> {
				if (!selected.add(entry.id())) {
					selected.remove(entry.id());
				}
				this.rebuildWidgets();
			}));
		}

		// page buttons, only needed with lots of players
		if (pages > 1) {
			this.addRenderableWidget(Button.builder(Component.literal("<"), button -> {
				page = Math.max(0, page - 1);
				this.rebuildWidgets();
			}).bounds(left + 10, top + 148, 20, 16).build());
			this.addRenderableWidget(Button.builder(Component.literal(">"), button -> {
				page = Math.min(pages - 1, page + 1);
				this.rebuildWidgets();
			}).bounds(left + 34, top + 148, 20, 16).build());
		}

		// time boxes with their plus buttons
		int boxX = left + 222;
		int plusX = left + 270;
		hoursBox = createTimeBox(boxX, top + 34, lastHours, value -> lastHours = value);
		minutesBox = createTimeBox(boxX, top + 64, lastMinutes, value -> lastMinutes = value);
		secondsBox = createTimeBox(boxX, top + 94, lastSeconds, value -> lastSeconds = value);
		addPlus(plusX, top + 34, hoursBox, 3600);
		addPlus(plusX, top + 64, minutesBox, 60);
		addPlus(plusX, top + 94, secondsBox, 1);

		// bottom buttons
		int bottomY = top + HEIGHT - 30;
		startSelected = Button.builder(
				Component.translatable("purpletimer.server.start_selected").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD),
				button -> ClientTimer.sendCommand(TimerCommandPayload.Action.START, enteredSeconds(), selected))
				.bounds(left + 10, bottomY, WIDTH - 20 - 86, 22).build();
		this.addRenderableWidget(startSelected);
		stopSelected = Button.builder(
				Component.translatable("purpletimer.server.stop_selected").withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
				button -> ClientTimer.sendCommand(TimerCommandPayload.Action.STOP, 0, selected))
				.bounds(left + WIDTH - 10 - 80, bottomY, 80, 22).build();
		this.addRenderableWidget(stopSelected);

		refreshButtons();
	}

	private Button toggle(int x, int y, boolean on, Runnable action) {
		return Button.builder(Component.literal(on ? "x" : ""), button -> action.run())
				.bounds(x, y, 16, 16)
				.build();
	}

	private EditBox createTimeBox(int x, int y, String value, java.util.function.Consumer<String> remember) {
		EditBox box = new EditBox(this.font, x, y, 44, 20, Component.empty());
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

	private void addPlus(int x, int y, EditBox box, long unitSeconds) {
		Button button = Button.builder(Component.literal("+").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
				b -> {
					long amount = parse(box) * unitSeconds;
					if (amount > 0) {
						ClientTimer.sendCommand(TimerCommandPayload.Action.ADD, amount, selected);
					}
				}).bounds(x, y, 20, 20).build();
		this.addRenderableWidget(button);
		plusRows.add(new PlusRow(button, box, unitSeconds));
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

	private void refreshButtons() {
		if (startSelected == null) {
			return;
		}
		boolean hasSelection = !selected.isEmpty();
		startSelected.active = hasSelection && enteredSeconds() > 0;
		stopSelected.active = hasSelection;
		for (PlusRow row : plusRows) {
			row.button().active = hasSelection && parse(row.box()) > 0;
		}
	}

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

		graphics.text(this.font, Component.translatable("purpletimer.server.title").withStyle(ChatFormatting.BOLD),
				left + 12, top + 11, accent, false);
		graphics.text(this.font, Component.translatable("purpletimer.server.all"), left + 32, top + 30, Theme.TEXT, false);

		if (players.isEmpty()) {
			graphics.text(this.font, Component.translatable("purpletimer.server.no_players"), left + 12, top + 50, Theme.MUTED, false);
		}

		int first = page * ROWS;
		int last = Math.min(players.size(), first + ROWS);
		for (int i = first; i < last; i++) {
			PlayerEntry entry = players.get(i);
			int y = top + 46 + (i - first) * 20;
			HeadRenderer.draw(graphics, entry.id(), left + 32, y, 16);
			// green name = already has a timer running
			graphics.text(this.font, entry.name(), left + 54, y + 4, entry.running() ? Theme.GREEN : Theme.TEXT, false);
		}
		if (players.size() > ROWS) {
			int pages = (players.size() + ROWS - 1) / ROWS;
			graphics.text(this.font, (page + 1) + "/" + pages, left + 60, top + 152, Theme.MUTED, false);
		}

		graphics.text(this.font, Component.translatable("purpletimer.server.hours"), left + 168, top + 40, Theme.TEXT, false);
		graphics.text(this.font, Component.translatable("purpletimer.server.minutes"), left + 168, top + 70, Theme.TEXT, false);
		graphics.text(this.font, Component.translatable("purpletimer.server.seconds"), left + 168, top + 100, Theme.TEXT, false);
		graphics.text(this.font, Component.translatable("purpletimer.server.hint_length"), left + 168, top + 128, Theme.MUTED, false);
		graphics.text(this.font, Component.translatable("purpletimer.server.hint_plus"), left + 168, top + 140, Theme.MUTED, false);
	}
}
