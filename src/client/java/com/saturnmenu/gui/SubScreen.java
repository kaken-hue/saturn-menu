package com.saturnmenu.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Base for the pages opened from Saturn: dark red background, title, and a Back button. */
public abstract class SubScreen extends Screen {
	protected final Screen parent;

	protected SubScreen(String title, Screen parent) {
		super(Component.literal(title));
		this.parent = parent;
	}

	@Override
	protected void init() {
		build();
		addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
				.bounds(width / 2 - 50, height - 30, 100, 20).build());
	}

	/** Add this page's widgets here. */
	protected abstract void build();

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		// Intentionally empty (the scene is drawn in render()).
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fill(0, 0, width, height, 0xFF12040A);
		g.fill(0, 0, width, 34, 0xFF2A0710);
		g.fill(0, 34, width, 35, 0xFFFF3030);
		g.drawCenteredString(font, title, width / 2, 13, 0xFFFF5555);
		super.render(g, mouseX, mouseY, partialTick);
		drawExtras(g, mouseX, mouseY);
	}

	protected void drawExtras(GuiGraphics g, int mouseX, int mouseY) {}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}
}
