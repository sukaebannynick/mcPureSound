package com.wpuresound.mixin;

import com.wpuresound.sound.SoundMixer;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;

@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {
	private static final Field VOLUME_FIELD;
	private static final Field ATTENUATION_FIELD;
	private static final Field X_FIELD;
	private static final Field Z_FIELD;
	private static final Field RELATIVE_FIELD;

	static {
		try {
			VOLUME_FIELD = AbstractSoundInstance.class.getDeclaredField("volume");
			VOLUME_FIELD.setAccessible(true);
			ATTENUATION_FIELD = AbstractSoundInstance.class.getDeclaredField("attenuation");
			ATTENUATION_FIELD.setAccessible(true);
			X_FIELD = AbstractSoundInstance.class.getDeclaredField("x");
			X_FIELD.setAccessible(true);
			Z_FIELD = AbstractSoundInstance.class.getDeclaredField("z");
			Z_FIELD.setAccessible(true);
			RELATIVE_FIELD = AbstractSoundInstance.class.getDeclaredField("relative");
			RELATIVE_FIELD.setAccessible(true);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}

	@Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;", at = @At("HEAD"), cancellable = true)
	private void wpuresound$onPlay(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (!(instance instanceof AbstractSoundInstance sound)) {
			return;
		}
		SoundSource source = sound.getSource();
		if (source == null) {
			return;
		}

		Identifier id = null;
		try {
			id = sound.getIdentifier();
		} catch (Exception ignored) {
		}
		if (id != null && SoundMixer.isFootstepSound(id)) {
			if (!SoundMixer.isFootstepsEnabled()) {
				cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
				cir.cancel();
				return;
			}
			try {
				float currentVolume = VOLUME_FIELD.getFloat(sound);
				VOLUME_FIELD.set(sound, currentVolume * SoundMixer.getFootstepVolume());
			} catch (ReflectiveOperationException ignored) {
			}
			return;
		}

		if (!SoundMixer.isCategoryEnabled(source)) {
			cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
			cir.cancel();
			return;
		}
		try {
			float multiplier = SoundMixer.getMasterVolume() * SoundMixer.getCategoryGain(source);
			multiplier *= SoundMixer.getUnderwaterMultiplier(source);
			float pan = SoundMixer.getPan();
			float width = SoundMixer.getWidth();
			float currentVolume = VOLUME_FIELD.getFloat(sound);
			float newVolume = currentVolume * multiplier;
			VOLUME_FIELD.set(sound, newVolume);
			boolean relative = RELATIVE_FIELD.getBoolean(sound);
			if (pan != 0.0F || relative) {
				ATTENUATION_FIELD.set(sound, SoundInstance.Attenuation.NONE);
				double currentX = X_FIELD.getDouble(sound);
				double nx = SoundMixer.applyPan(currentX, 0.0, pan);
				X_FIELD.set(sound, nx);
				RELATIVE_FIELD.set(sound, true);
			}
			if (width != 0.0F && !relative) {
				double currentX = X_FIELD.getDouble(sound);
				double currentZ = Z_FIELD.getDouble(sound);
				double[] rotated = SoundMixer.rotateAroundPlayer(currentX, currentZ, width);
				X_FIELD.set(sound, rotated[0]);
				Z_FIELD.set(sound, rotated[1]);
			}
		} catch (ReflectiveOperationException ignored) {
		}
	}
}
