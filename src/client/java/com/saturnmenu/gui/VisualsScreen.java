package com.saturnmenu.gui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.saturnmenu.ModConfig;

/** Info HUD options (idea taken from Fake Client's scoreboard module, but it only shows real info). */
public class VisualsScreen extends SubScreen {
	public VisualsScreen(Screen parent) {
		super("Visuals", parent);
	}

	@Override
	protected void build() {
		int cx = width / 2;
		int y = 60;
		addRenderableWidget(toggle("Info HUD", () -> ModConfig.hudEnabled, v -> ModConfig.hudEnabled = v, cx, y));
		addRenderableWidget(toggle("Show coordinates", () -> ModConfig.showCoords, v -> ModConfig.showCoords = v, cx, y + 26));
		addRenderableWidget(toggle("Show FPS", () -> ModConfig.showFps, v -> ModConfig.showFps = v, cx, y + 52));
	}

	private Button toggle(String name, java.util.function.BooleanSupplier get, java.util.function.Consumer<Boolean> set, int cx, int y) {
		return Button.builder(label(name, get.getAsBoolean()), b -> {
			set.accept(!get.getAsBoolean());
			ModConfig.save();
			b.setMessage(label(name, get.getAsBoolean()));
		}).bounds(cx - 90, y, 180, 20).build();
	}

	private static Component label(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "ON" : "OFF"));
	}
}
