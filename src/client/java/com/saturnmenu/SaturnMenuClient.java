package com.saturnmenu;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import com.saturnmenu.gui.SaturnScreen;

public class SaturnMenuClient implements ClientModInitializer {
	public static final String MOD_ID = "saturnmenu";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static KeyMapping openKey;
	private static KeyMapping trickKey;

	@Override
	public void onInitializeClient() {
		ModConfig.load();

		// Key 7 opens the Saturn menu (rebindable in Controls).
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.saturnmenu.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_7, category));

		// Z does the trick of the active knife.
		trickKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.saturnmenu.trick", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, category));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (trickKey.consumeClick()) {
				if (mc.screen == null) TrickRunner.start(mc);
			}
			TrickRunner.tick(mc);
			while (openKey.consumeClick()) {
				if (mc.screen == null && mc.player != null) {
					mc.setScreen(new SaturnScreen());
				}
			}
		});

		// One built-in resource pack per knife.
		FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container -> {
			for (Knife k : Knife.values()) {
				ResourceLoader.registerBuiltinPack(
						Identifier.fromNamespaceAndPath(MOD_ID, k.packName()),
						container,
						Component.literal(k.label + " Knife"),
						PackActivationType.NORMAL);
			}
		});

		// Info HUD (top-left).
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "info_hud"), (graphics, delta) -> {
			Minecraft mc = Minecraft.getInstance();
			if (!ModConfig.hudEnabled || mc.player == null || mc.options.hideGui) return;
			int y = 4;
			graphics.drawString(mc.font, "Saturn", 4, y, 0xFFFF4040, true);
			y += 11;
			if (ModConfig.showFps) {
				graphics.drawString(mc.font, mc.getFps() + " FPS", 4, y, 0xFFFFFFFF, true);
				y += 11;
			}
			if (ModConfig.showCoords) {
				String xyz = String.format("XYZ %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
				graphics.drawString(mc.font, xyz, 4, y, 0xFFFFFFFF, true);
			}
		});
	}
}
