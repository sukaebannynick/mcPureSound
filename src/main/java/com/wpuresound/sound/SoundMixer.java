package com.wpuresound.sound;

import com.wpuresound.config.ConfigManager;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

public final class SoundMixer {
	private SoundMixer() {
	}

	public static float dbToMultiplier(float db) {
		return (float) Math.pow(10.0, db / 20.0);
	}

	public static float getCategoryGain(SoundSource source) {
		var config = ConfigManager.get().getConfig();
		float eq = switch (source) {
			case MASTER -> config.eq31;
			case MUSIC -> config.eq62;
			case RECORDS -> config.eq125;
			case WEATHER -> config.eq250;
			case BLOCKS -> config.eq500;
			case HOSTILE -> config.eq1000;
			case NEUTRAL -> config.eq2000;
			case PLAYERS -> config.eq4000;
			case AMBIENT -> config.eq8000;
			case VOICE -> config.eq16000;
			default -> 0.0F;
		};
		return dbToMultiplier(eq);
	}

	public static float getMasterVolume() {
		return ConfigManager.get().getConfig().masterVolume;
	}

	public static float getPan() {
		return ConfigManager.get().getConfig().pan;
	}

	public static float getFootstepVolume() {
		return ConfigManager.get().getConfig().footstepVolume;
	}

	public static float getWidth() {
		return ConfigManager.get().getConfig().width;
	}

	public static boolean isFootstepsEnabled() {
		return ConfigManager.get().getConfig().footsteps;
	}

	public static boolean isUnderwaterFilterEnabled() {
		return ConfigManager.get().getConfig().underwaterFilter;
	}

	public static boolean isPlayerInWaterLike(net.minecraft.client.player.LocalPlayer player) {
		if (player == null) {
			return false;
		}
		return player.isInWater() || player.isInPowderSnow;
	}

	public static boolean isCategoryEnabled(SoundSource source) {
		var config = ConfigManager.get().getConfig();
		return switch (source) {
			case BLOCKS -> config.blocks;
			case AMBIENT -> config.ambient;
			case HOSTILE, NEUTRAL, PLAYERS, VOICE -> config.mobs;
			default -> true;
		};
	}

	public static boolean isFootstepSound(Identifier id) {
		if (id == null) {
			return false;
		}
		String path = id.getPath();
		return path.contains("step") || path.contains("walk") || path.contains("swim");
	}

	public static double applyPan(double x, double z, float pan) {
		if (pan == 0.0F) {
			return x;
		}
		double offset = pan * 0.5;
		return x + offset;
	}

	public static double[] rotateAroundPlayer(double x, double z, float width) {
		net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
		double px = 0.0;
		double pz = 0.0;
		if (player != null) {
			px = player.getX();
			pz = player.getZ();
		}
		double dx = x - px;
		double dz = z - pz;
		double dist = Math.sqrt(dx * dx + dz * dz);
		if (dist < 1e-4) {
			return new double[]{x, z};
		}
		double azimuth = Math.atan2(dz, dx);
		double spread = width * 0.9 * Math.sin(azimuth);
		double newAzimuth = azimuth + spread;
		double rx = Math.cos(newAzimuth) * dist + px;
		double rz = Math.sin(newAzimuth) * dist + pz;
		return new double[]{rx, rz};
	}

	public static float getUnderwaterMultiplier(SoundSource source) {
		if (!isUnderwaterFilterEnabled()) {
			return 1.0F;
		}
		net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
		if (!isPlayerInWaterLike(player)) {
			return 1.0F;
		}
		return 0.4F;
	}
}
