package com.saturnmenu;

/** The six knives. Each one is a built-in resource pack (resourcepacks/knife_<id>) with a 3D knife model for every sword. */
public enum Knife {
	STEEL("steel", "Steel", 0xFFD5DBE3, Trick.SPIN),
	GOLD("gold", "Gold", 0xFFF5C542, Trick.FLOURISH),
	RUBY("ruby", "Ruby", 0xFFE0243A, Trick.FRONT_FLIP),
	EMERALD("emerald", "Emerald", 0xFF28D17C, Trick.SHAKE),
	OBSIDIAN("obsidian", "Obsidian", 0xFF6B3FA0, Trick.SLASH_COMBO),
	FROST("frost", "Frost", 0xFF7FD8FF, Trick.FROST_NOVA);

	public final String id;
	public final String label;
	public final int color;
	public final Trick trick;

	Knife(String id, String label, int color, Trick trick) {
		this.id = id;
		this.label = label;
		this.color = color;
		this.trick = trick;
	}

	public String packName() {
		return "knife_" + id;
	}
}
