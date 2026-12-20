package com.saturnmenu.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

public class AboutScreen extends SubScreen {
	public AboutScreen(Screen parent) {
		super("About", parent);
	}

	@Override
	protected void build() {}

	@Override
	protected void drawExtras(GuiGraphics g, int mouseX, int mouseY) {
		int cx = width / 2;
		g.drawCenteredString(font, "Saturn Menu - school project", cx, 70, 0xFFFFFFFF);
		g.drawCenteredString(font, "Press 7 to open the menu.", cx, 90, 0xFFB08080);
		g.drawCenteredString(font, "Hand = knife menu (changes sword textures).", cx, 104, 0xFFB08080);
		g.drawCenteredString(font, "Settings = swing speed.  Visuals = info HUD.", cx, 118, 0xFFB08080);
	}
}
