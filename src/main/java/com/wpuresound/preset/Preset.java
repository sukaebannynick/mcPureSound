package com.wpuresound.preset;

import java.util.List;

public class Preset {
	public String name;
	public float masterVolume;
	public float pan;
	public float eq31;
	public float eq62;
	public float eq125;
	public float eq250;
	public float eq500;
	public float eq1000;
	public float eq2000;
	public float eq4000;
	public float eq8000;
	public float eq16000;
	public boolean footsteps;
	public boolean blocks;
	public boolean ambient;
	public boolean mobs;
	public float reverb;

	public Preset() {
	}

	public Preset(String name, float masterVolume, float pan,
			float eq31, float eq62, float eq125, float eq250, float eq500,
			float eq1000, float eq2000, float eq4000, float eq8000, float eq16000,
			boolean footsteps, boolean blocks, boolean ambient, boolean mobs, float reverb) {
		this.name = name;
		this.masterVolume = masterVolume;
		this.pan = pan;
		this.eq31 = eq31;
		this.eq62 = eq62;
		this.eq125 = eq125;
		this.eq250 = eq250;
		this.eq500 = eq500;
		this.eq1000 = eq1000;
		this.eq2000 = eq2000;
		this.eq4000 = eq4000;
		this.eq8000 = eq8000;
		this.eq16000 = eq16000;
		this.footsteps = footsteps;
		this.blocks = blocks;
		this.ambient = ambient;
		this.mobs = mobs;
		this.reverb = reverb;
	}

	public static Preset fromConfig(String name, com.wpuresound.config.SoundConfig config) {
		return new Preset(name,
				config.masterVolume, config.pan,
				config.eq31, config.eq62, config.eq125, config.eq250, config.eq500,
				config.eq1000, config.eq2000, config.eq4000, config.eq8000, config.eq16000,
				config.footsteps, config.blocks, config.ambient, config.mobs, config.reverb);
	}

	public void applyTo(com.wpuresound.config.SoundConfig config) {
		config.masterVolume = masterVolume;
		config.pan = pan;
		config.eq31 = eq31;
		config.eq62 = eq62;
		config.eq125 = eq125;
		config.eq250 = eq250;
		config.eq500 = eq500;
		config.eq1000 = eq1000;
		config.eq2000 = eq2000;
		config.eq4000 = eq4000;
		config.eq8000 = eq8000;
		config.eq16000 = eq16000;
		config.footsteps = footsteps;
		config.blocks = blocks;
		config.ambient = ambient;
		config.mobs = mobs;
		config.reverb = reverb;
	}

	public static List<Preset> builtInPresets() {
		Preset def = new Preset("default",
				1.0F, 0.0F,
				0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
				0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
				true, true, true, true, 0.0F);

		Preset pvp = new Preset("pvp",
				1.0F, 0.0F,
				12.0F, 12.0F, 12.0F, 10.0F, 6.0F,
				-2.0F, -5.0F, -9.0F, -11.0F, -12.0F,
				true, true, true, true, 0.2F);

		return List.of(def, pvp);
	}
}
