package com.saturnmenu;

/** One trick per knife. Tricks only move your own camera / arm and play effects on your screen. */
public enum Trick {
	SPIN("Spin", 14),
	FLOURISH("Flourish", 14),
	FRONT_FLIP("Front Flip", 16),
	SHAKE("Shake", 12),
	SLASH_COMBO("Slash Combo", 18),
	FROST_NOVA("Frost Nova", 16);

	public final String label;
	public final int ticks;

	Trick(String label, int ticks) {
		this.label = label;
		this.ticks = ticks;
	}
}
