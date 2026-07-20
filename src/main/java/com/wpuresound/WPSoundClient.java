package com.wpuresound;

import com.wpuresound.config.ConfigManager;
import com.wpuresound.gui.WPSoundScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class WPSoundClient implements ClientModInitializer {
	public static final String MOD_ID = "wpuresound";
	public static KeyMapping openKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(net.minecraft.resources.Identifier.withDefaultNamespace("wpuresound.category"));
		openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.wpuresound.open",
				GLFW.GLFW_KEY_P,
				category
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (openKey.consumeClick()) {
				Minecraft.getInstance().setScreen(WPSoundScreen.create(null));
			}
		});

		ConfigManager.get();
	}
}
