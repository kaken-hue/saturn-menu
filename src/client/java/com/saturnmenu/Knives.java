package com.saturnmenu;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

/** Turns knife packs on and off. Only one knife can be active at a time. */
public final class Knives {
	private static boolean isKnifePack(String packId) {
		return packId.contains(SaturnMenuClient.MOD_ID) && packId.contains("knife_");
	}

	public static boolean isActive(Knife knife) {
		PackRepository repo = Minecraft.getInstance().getResourcePackRepository();
		for (String id : repo.getSelectedIds()) {
			if (isKnifePack(id) && id.endsWith(knife.packName())) return true;
		}
		return false;
	}

	/** The knife that is currently on, or null. */
	public static Knife active() {
		for (Knife k : Knife.values()) {
			if (isActive(k)) return k;
		}
		return null;
	}

	/** Pass null to switch every knife off. Clicking the active knife again switches it off. */
	public static void toggle(Knife knife) {
		Minecraft mc = Minecraft.getInstance();
		PackRepository repo = mc.getResourcePackRepository();
		boolean wasOn = knife != null && isActive(knife);

		List<String> selected = new ArrayList<>(repo.getSelectedIds());
		selected.removeIf(Knives::isKnifePack);

		if (knife != null && !wasOn) {
			for (Pack p : repo.getAvailablePacks()) {
				if (isKnifePack(p.getId()) && p.getId().endsWith(knife.packName())) {
					selected.add(p.getId());
					break;
				}
			}
		}
		repo.setSelected(selected);
		mc.options.updateResourcePacks(repo); // saves options and reloads resources if the list changed
	}

	private Knives() {}
}
