package com.wpuresound.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("wpuresound.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final ConfigManager INSTANCE = new ConfigManager();

	private SoundConfig config;

	private ConfigManager() {
		load();
	}

	public static ConfigManager get() {
		return INSTANCE;
	}

	public SoundConfig getConfig() {
		return config;
	}

	private void load() {
		try {
			if (Files.exists(CONFIG_PATH)) {
				String json = new String(Files.readAllBytes(CONFIG_PATH), StandardCharsets.UTF_8);
				SoundConfig loaded = GSON.fromJson(json, SoundConfig.class);
				config = loaded != null ? loaded : new SoundConfig();
			} else {
				config = new SoundConfig();
				save();
			}
		} catch (Exception e) {
			config = new SoundConfig();
		}
	}

	public void save() {
		try {
			if (!Files.exists(CONFIG_PATH.getParent())) {
				Files.createDirectories(CONFIG_PATH.getParent());
			}
			String json = GSON.toJson(config, SoundConfig.class);
			Files.write(CONFIG_PATH, json.getBytes(StandardCharsets.UTF_8));
		} catch (Exception ignored) {
		}
	}
}
