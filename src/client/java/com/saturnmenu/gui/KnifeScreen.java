package com.saturnmenu.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.saturnmenu.Knife;
import com.saturnmenu.Knives;

/** Grid of knives. Click one to turn it on (all swords become that knife). Click again to turn it off. */
public class KnifeScreen extends SubScreen {
	private static final int CELL_W = 120;
	private static final int CELL_H = 54;
	private static final int GAP = 8;

	public KnifeScreen(Screen parent) {
		super("Knives", parent);
	}

	private int originX() { return width / 2 - (3 * CELL_W + 2 * GAP) / 2; }
	private int originY() { return 56; }

	@Override
	protected void build() {
		Knife[] all = Knife.values();
		for (int i = 0; i < all.length; i++) {
			Knife k = all[i];
			int x = originX() + (i % 3) * (CELL_W + GAP);
			int y = originY() + (i / 3) * (CELL_H + GAP);
			addRenderableWidget(Button.builder(label(k), b -> {
				Knives.toggle(k);
				rebuildWidgets(); // refresh ON/OFF labels (resources reload in the background)
			}).bounds(x, y + CELL_H - 22, CELL_W, 20).build());
		}
		addRenderableWidget(Button.builder(Component.literal("All knives off"), b -> {
			Knives.toggle(null);
			rebuildWidgets();
		}).bounds(width / 2 - 70, originY() + 2 * (CELL_H + GAP) + 4, 140, 20).build());
	}

	private static Component label(Knife k) {
		return Component.literal(k.label + (Knives.isActive(k) ? "  [ON]" : "  [OFF]"));
	}

	@Override
	protected void drawExtras(GuiGraphics g, int mouseX, int mouseY) {
		g.drawCenteredString(font, "Pick a knife (all swords become 3D knives). Hold a sword and press Z for its trick.", width / 2, 42, 0xFFB08080);
		Knife[] all = Knife.values();
		for (int i = 0; i < all.length; i++) {
			int x = originX() + (i % 3) * (CELL_W + GAP);
			int y = originY() + (i / 3) * (CELL_H + GAP);
			boolean on = Knives.isActive(all[i]);
			g.fill(x, y, x + CELL_W, y + CELL_H - 24, on ? 0xFF3A0C14 : 0xFF200810);
			g.fill(x, y, x + CELL_W, y + 1, on ? 0xFFFF4040 : 0xFF501820);
			drawKnife(g, x + CELL_W / 2 - 14, y + 2, all[i].color);
			g.drawCenteredString(font, "Trick: " + all[i].trick.label, x + CELL_W / 2, y + CELL_H - 34, 0xFFFFB0B0);
		}
	}

	/** Small diagonal knife icon drawn with rectangles. */
	private static void drawKnife(GuiGraphics g, int x, int y, int blade) {
		int edge = 0xFFFFFFFF;
		for (int i = 0; i < 22; i++) {
			int px = x + 6 + i;
			int py = y + 24 - i;
			g.fill(px, py, px + 3, py + 3, blade);
			g.fill(px, py, px + 1, py + 1, edge);
		}
		for (int i = 0; i < 7; i++) { // handle
			int px = x + i;
			int py = y + 30 - i - 4;
			g.fill(px, py, px + 3, py + 3, 0xFF6B3A1E);
		}
		g.fill(x + 6, y + 22, x + 12, y + 25, 0xFFB08A2E); // guard
	}
}
