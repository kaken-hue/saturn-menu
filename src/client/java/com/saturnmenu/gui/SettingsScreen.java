package com.saturnmenu.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.saturnmenu.ModConfig;

/** Swing Speed (idea taken from Fake Client, written from scratch). */
public class SettingsScreen extends SubScreen {
	public SettingsScreen(Screen parent) {
		super("Settings", parent);
	}

	@Override
	protected void build() {
		int cx = width / 2;
		int y = 112;
		addRenderableWidget(Button.builder(Component.literal("-10%"), b -> change(-10)).bounds(cx - 110, y, 50, 20).build());
		addRenderableWidget(Button.builder(Component.literal("-1%"), b -> change(-1)).bounds(cx - 56, y, 36, 20).build());
		addRenderableWidget(Button.builder(Component.literal("+1%"), b -> change(1)).bounds(cx + 20, y, 36, 20).build());
		addRenderableWidget(Button.builder(Component.literal("+10%"), b -> change(10)).bounds(cx + 60, y, 50, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Reset to 100%"), b -> set(100))
				.bounds(cx - 60, y + 30, 120, 20).build());
	}

	private void change(int delta) {
		set(ModConfig.swingPercent + delta);
	}

	private void set(int value) {
		ModConfig.swingPercent = ModConfig.clamp(value);
		ModConfig.save();
	}

	@Override
	protected void drawExtras(GuiGraphics g, int mouseX, int mouseY) {
		g.drawCenteredString(font, "Swing Speed", width / 2, 58, 0xFFFFFFFF);
		g.drawCenteredString(font, "Speeds up or slows down your arm swing animation (looks only).", width / 2, 70, 0xFFB08080);
		g.drawCenteredString(font, ModConfig.swingPercent + "%  " + describe(ModConfig.swingPercent), width / 2, 92, 0xFFFF7070);
	}

	private static String describe(int p) {
		if (p < 60) return "(Sluggish)";
		if (p < 90) return "(Slow)";
		if (p <= 110) return "(Normal)";
		if (p < 150) return "(Quick)";
		if (p < 220) return "(Fast)";
		return "(Frantic)";
	}
}
