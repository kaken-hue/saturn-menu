package com.saturnmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;

/** Plays the trick of the active knife when you press the trick key (Z by default). */
public final class TrickRunner {
	private static Trick current;
	private static int tick;
	private static float startYaw, startPitch;

	public static boolean running() {
		return current != null;
	}

	public static void start(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (p == null || running()) return;
		Knife knife = Knives.active();
		if (knife == null) {
			p.displayClientMessage(Component.literal("Turn on a knife first (Saturn menu > Hand)."), true);
			return;
		}
		if (!p.getMainHandItem().is(ItemTags.SWORDS)) {
			p.displayClientMessage(Component.literal("Hold a sword to do the " + knife.trick.label + " trick."), true);
			return;
		}
		current = knife.trick;
		tick = 0;
		startYaw = p.getYRot();
		startPitch = p.getXRot();
		p.displayClientMessage(Component.literal(knife.label + ": " + knife.trick.label), true);
	}

	public static void tick(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (current == null) return;
		if (p == null) { current = null; return; }

		double t = (double) tick / current.ticks; // 0..1
		switch (current) {
			case SPIN -> {
				p.setYRot((float) (startYaw + 360.0 * ease(t)));
				if (tick == 0) { p.swing(InteractionHand.MAIN_HAND); sound(mc, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f); }
			}
			case FLOURISH -> {
				if (tick % 3 == 0) {
					p.swing(InteractionHand.MAIN_HAND);
					sound(mc, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f + tick * 0.04f);
				}
				p.setYRot((float) (startYaw + 25.0 * Math.sin(t * Math.PI * 4)));
			}
			case FRONT_FLIP -> {
				// look down and back up in one smooth motion (pitch is limited to +-90 degrees)
				float pitch = (float) (startPitch + (90.0 - startPitch) * Math.sin(t * Math.PI));
				p.setXRot(Math.max(-90f, Math.min(90f, pitch)));
				if (tick == 0) { p.swing(InteractionHand.MAIN_HAND); sound(mc, SoundEvents.PLAYER_ATTACK_CRIT, 1.0f); }
			}
			case SHAKE -> {
				p.setYRot((float) (startYaw + 14.0 * Math.sin(t * Math.PI * 10)));
				if (tick % 2 == 0) p.swing(InteractionHand.MAIN_HAND);
				if (tick == 0) sound(mc, SoundEvents.EXPERIENCE_ORB_PICKUP, 1.4f);
			}
			case SLASH_COMBO -> {
				int hit = tick / 6; // 3 slashes
				double local = (tick % 6) / 6.0;
				float dir = (hit % 2 == 0) ? 1f : -1f;
				p.setYRot((float) (startYaw + dir * (-40.0 + 80.0 * local)));
				if (tick % 6 == 0) { p.swing(InteractionHand.MAIN_HAND); sound(mc, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f + hit * 0.2f); }
			}
			case FROST_NOVA -> {
				if (tick == 0) { p.swing(InteractionHand.MAIN_HAND); sound(mc, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f); }
				if (mc.level != null) {
					double radius = 0.5 + t * 2.0;
					for (int i = 0; i < 12; i++) {
						double a = i * (Math.PI * 2 / 12) + tick * 0.3;
						mc.level.addParticle(ParticleTypes.SNOWFLAKE,
								p.getX() + Math.cos(a) * radius, p.getY() + 1.0 + Math.sin(tick * 0.5) * 0.3, p.getZ() + Math.sin(a) * radius,
								0.0, 0.03, 0.0);
					}
				}
			}
		}

		tick++;
		if (tick >= current.ticks) {
			p.setYRot(startYaw);
			if (current != Trick.FRONT_FLIP && current != Trick.FROST_NOVA) { /* yaw already restored */ }
			p.setXRot(startPitch);
			current = null;
		}
	}

	private static double ease(double t) {
		return t * t * (3 - 2 * t); // smoothstep
	}

	private static void sound(Minecraft mc, SoundEvent event, float pitch) {
		mc.getSoundManager().play(SimpleSoundInstance.forUI(event, pitch));
	}

	private TrickRunner() {}
}
