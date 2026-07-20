package com.wpuresound.preset;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class PresetManager {
	private static final Path PRESET_PATH = FabricLoader.getInstance().getConfigDir().resolve("wpuresound_presets.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type LIST_TYPE = new TypeToken<List<Preset>>() {}.getType();

	private PresetManager() {
	}

	public static List<Preset> loadUserPresets() {
		List<Preset> user = new ArrayList<>();
		try {
			if (Files.exists(PRESET_PATH)) {
				String json = new String(Files.readAllBytes(PRESET_PATH), StandardCharsets.UTF_8);
				List<Preset> loaded = GSON.fromJson(json, LIST_TYPE);
				if (loaded != null) {
					user.addAll(loaded);
				}
			}
		} catch (Exception ignored) {
		}
		return user;
	}

	public static void saveUserPresets(List<Preset> presets) {
		try {
			if (!Files.exists(PRESET_PATH.getParent())) {
				Files.createDirectories(PRESET_PATH.getParent());
			}
			String json = GSON.toJson(presets, LIST_TYPE);
			Files.write(PRESET_PATH, json.getBytes(StandardCharsets.UTF_8));
		} catch (Exception ignored) {
		}
	}

	public static List<Preset> allPresets() {
		List<Preset> all = new ArrayList<>(Preset.builtInPresets());
		all.addAll(loadUserPresets());
		return all;
	}
}
