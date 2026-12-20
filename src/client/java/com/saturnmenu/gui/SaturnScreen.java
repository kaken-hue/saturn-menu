package com.saturnmenu.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The red Saturn menu. Four buttons ride on the ring like a conveyor belt.
 * Scroll (or use the < > buttons) to spin the ring. Buttons on the back half of the ring
 * are hidden behind the planet, so Hand appears as you scroll.
 */
public class SaturnScreen extends Screen {
	private static final String[] LABELS = {"Settings", "Visuals", "Hand", "About"};
	private static final int BTN_W = 104;
	private static final int BTN_H = 26;

	private final Button[] buttons = new Button[4];
	private double angle = Math.PI / 2; // current rotation (radians)
	private double targetAngle = Math.PI / 2;

	public SaturnScreen() {
		super(Component.literal("Saturn"));
	}

	@Override
	protected void init() {
		buttons[0] = addRenderableWidget(Button.builder(Component.literal(LABELS[0]),
				b -> minecraft.setScreen(new SettingsScreen(this))).bounds(0, 0, BTN_W, BTN_H).build());
		buttons[1] = addRenderableWidget(Button.builder(Component.literal(LABELS[1]),
				b -> minecraft.setScreen(new VisualsScreen(this))).bounds(0, 0, BTN_W, BTN_H).build());
		buttons[2] = addRenderableWidget(Button.builder(Component.literal(LABELS[2]),
				b -> minecraft.setScreen(new KnifeScreen(this))).bounds(0, 0, BTN_W, BTN_H).build());
		buttons[3] = addRenderableWidget(Button.builder(Component.literal(LABELS[3]),
				b -> minecraft.setScreen(new AboutScreen(this))).bounds(0, 0, BTN_W, BTN_H).build());

		addRenderableWidget(Button.builder(Component.literal("<"), b -> spin(-1))
				.bounds(width / 2 - 52, height - 34, 40, 20).build());
		addRenderableWidget(Button.builder(Component.literal(">"), b -> spin(1))
				.bounds(width / 2 + 12, height - 34, 40, 20).build());
	}

	private void spin(int dir) {
		targetAngle += dir * Math.PI / 2;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (scrollY != 0) {
			spin(scrollY > 0 ? 1 : -1);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	// ---- geometry -------------------------------------------------------

	private int cx() { return width / 2; }
	private int cy() { return height / 2 - 8; }
	private int planetR() { return Math.max(38, Math.min(84, Math.min(width, height) / 5)); }
	private double ringRx() { return planetR() * 2.15; }
	private double ringRy() { return planetR() * 0.42; }

	/** Move the buttons to their spot on the ring and hide the ones behind the planet. */
	private void placeButtons() {
		for (int i = 0; i < buttons.length; i++) {
			double a = angle + i * Math.PI / 2;
			double s = Math.sin(a);
			int x = (int) Math.round(cx() + ringRx() * Math.cos(a)) - BTN_W / 2;
			int y = (int) Math.round(cy() + ringRy() * s * 1.6) - BTN_H / 2;
			buttons[i].setX(x);
			buttons[i].setY(y);
			boolean front = s > -0.001;
			buttons[i].visible = front;
			buttons[i].active = front;
		}
	}

	// ---- drawing --------------------------------------------------------

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		// Intentionally empty: replaces the vanilla blurred background. The scene is drawn in drawScene().
	}

	private void drawScene(GuiGraphics g) {
		double time = (System.nanoTime() / 1_000_000_000.0);
		g.fill(0, 0, width, height, 0xFF0A0212);
		drawStars(g, time);

		int cx = cx(), cy = cy(), r = planetR();
		// glow
		for (int i = 6; i >= 1; i--) {
			int rr = r + i * 5;
			int alpha = 10 + (6 - i) * 3;
			drawDisc(g, cx, cy, rr, (alpha << 24) | 0xFF1010);
		}
		drawRing(g, cx, cy, false, time); // back half of the ring
		drawPlanet(g, cx, cy, r, time);
		drawRing(g, cx, cy, true, time);  // front half of the ring
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		// ease the ring toward the target angle
		angle += (targetAngle - angle) * 0.18;
		if (Math.abs(targetAngle - angle) < 0.0005) angle = targetAngle;
		placeButtons();
		drawScene(g);
		super.render(g, mouseX, mouseY, partialTick); // draws the (empty) background, then the buttons
		g.drawCenteredString(font, "S A T U R N", width / 2, 12, 0xFFFF5555);
		g.drawCenteredString(font, "Scroll or use < > to spin the ring", width / 2, height - 48, 0xFF9A7A7A);
	}

	private void drawStars(GuiGraphics g, double time) {
		long seed = 1234567L;
		for (int i = 0; i < 110; i++) {
			seed = seed * 6364136223846793005L + 1442695040888963407L;
			int x = (int) ((seed >>> 33) % Math.max(1, width));
			seed = seed * 6364136223846793005L + 1442695040888963407L;
			int y = (int) ((seed >>> 33) % Math.max(1, height));
			double tw = 0.5 + 0.5 * Math.sin(time * 2.0 + i);
			int v = 90 + (int) (150 * tw);
			g.fill(x, y, x + 1, y + 1, 0xFF000000 | (v << 16) | (v << 8) | v);
		}
	}

	private void drawDisc(GuiGraphics g, int cx, int cy, int r, int argb) {
		for (int dy = -r; dy <= r; dy++) {
			int half = (int) Math.sqrt((double) r * r - (double) dy * dy);
			g.fill(cx - half, cy + dy, cx + half, cy + dy + 1, argb);
		}
	}

	private void drawPlanet(GuiGraphics g, int cx, int cy, int r, double time) {
		final int step = 3;
		for (int dy = -r; dy < r; dy++) {
			int half = (int) Math.sqrt((double) r * r - (double) dy * dy);
			for (int dx = -half; dx < half; dx += step) {
				int x2 = Math.min(dx + step, half);
				double nx = (dx + step / 2.0) / r;
				double ny = (dy + 0.5) / r;
				double d2 = nx * nx + ny * ny;
				// swirling cloud bands that drift sideways like a rotating planet
				double band = Math.sin(ny * 11.0 + Math.sin(nx * 3.0 + time * 0.5) * 0.8)
						+ 0.5 * Math.sin(ny * 27.0 + nx * 2.0 + time * 0.35);
				double shade = 0.55 + 0.22 * band;
				// darker toward the edge, lit from the upper left
				double limb = Math.max(0.0, 1.0 - d2 * 0.55);
				double light = 0.65 + 0.35 * (-nx * 0.5 - ny * 0.5 + 0.5);
				double k = Math.max(0.12, Math.min(1.0, shade * limb * light * 1.25));
				int rr = (int) (255 * k);
				int gg = (int) (40 * k * (0.6 + 0.4 * Math.max(0, band)));
				int bb = (int) (34 * k);
				g.fill(cx + dx, cy + dy, cx + x2, cy + dy + 1, 0xFF000000 | (rr << 16) | (gg << 8) | bb);
			}
		}
		// storm spot
		int sx = cx + (int) (Math.sin(time * 0.25) * r * 0.45) - r / 8;
		int sy = cy + r / 3;
		if (Math.cos(time * 0.25) > 0) {
			g.fill(sx - 7, sy - 3, sx + 7, sy + 3, 0xFF7A0A12);
			g.fill(sx - 4, sy - 2, sx + 4, sy + 2, 0xFF9B1420);
		}
	}

	/** Draws one half of the ring: the back half (behind the planet) or the front half. */
	private void drawRing(GuiGraphics g, int cx, int cy, boolean front, double time) {
		double rx = ringRx(), ry = ringRy();
		for (int band = 0; band < 7; band++) {
			double scale = 0.80 + band * 0.045;
			// thin gaps in the ring
			if (band == 3) continue;
			int shade = 150 + band * 14;
			double a0 = front ? 0.0 : Math.PI;
			for (double a = a0; a < a0 + Math.PI; a += 0.010) {
				int x = (int) Math.round(cx + rx * scale * Math.cos(a));
				int y = (int) Math.round(cy + ry * scale * Math.sin(a));
				int rr = Math.min(255, shade + 40);
				int gg = (int) (shade * 0.18);
				int bb = (int) (shade * 0.15);
				int alpha = front ? 0xF0 : 0xB0;
				g.fill(x, y, x + 2, y + 2, (alpha << 24) | (rr << 16) | (gg << 8) | bb);
			}
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
