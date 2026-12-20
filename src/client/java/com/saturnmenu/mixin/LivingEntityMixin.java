package com.saturnmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

import com.saturnmenu.ModConfig;

/** Swing Speed: changes how long YOUR arm swing animation lasts (looks only, no gameplay change). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true, require = 0)
	private void saturnmenu$swingSpeed(CallbackInfoReturnable<Integer> cir) {
		if (ModConfig.swingPercent == 100) return;
		if ((Object) this != Minecraft.getInstance().player) return;
		int base = cir.getReturnValue();
		cir.setReturnValue(Math.max(1, Math.round(base * 100f / ModConfig.swingPercent)));
	}
}
