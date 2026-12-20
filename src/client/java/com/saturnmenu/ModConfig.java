package com.saturnmenu;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/** Tiny settings file: .minecraft/config/saturnmenu.properties */
public final class ModConfig {
	public static int swingPercent = 100;      // 25..300, 100 = vanilla
	public static boolean hudEnabled = true;
	public static boolean showCoords = true;
	public static boolean showFps = true;

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("saturnmenu.properties");
	}

	public static void load() {
		Path f = file();
		if (!Files.exists(f)) return;
		try (Reader r = Files.newBufferedReader(f)) {
			Properties p = new Properties();
			p.load(r);
			swingPercent = clamp(Integer.parseInt(p.getProperty("swingPercent", "100")));
			hudEnabled = Boolean.parseBoolean(p.getProperty("hudEnabled", "true"));
			showCoords = Boolean.parseBoolean(p.getProperty("showCoords", "true"));
			showFps = Boolean.parseBoolean(p.getProperty("showFps", "true"));
		} catch (IOException | NumberFormatException e) {
			SaturnMenuClient.LOGGER.warn("Could not read config, using defaults", e);
		}
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("swingPercent", Integer.toString(swingPercent));
		p.setProperty("hudEnabled", Boolean.toString(hudEnabled));
		p.setProperty("showCoords", Boolean.toString(showCoords));
		p.setProperty("showFps", Boolean.toString(showFps));
		try (Writer w = Files.newBufferedWriter(file())) {
			p.store(w, "Saturn Menu settings");
		} catch (IOException e) {
			SaturnMenuClient.LOGGER.warn("Could not save config", e);
		}
	}

	public static int clamp(int v) {
		return Math.max(25, Math.min(300, v));
	}

	private ModConfig() {}
}
