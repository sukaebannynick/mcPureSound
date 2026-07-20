package com.wpuresound.gui;

import com.wpuresound.config.ConfigManager;
import com.wpuresound.preset.Preset;
import com.wpuresound.preset.PresetManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class PresetNameScreen extends Screen {
	private final Screen parent;
	private EditBox nameField;

	public PresetNameScreen(Screen parent) {
		super(Component.translatable("wpuresound.gui.preset.save"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		nameField = new EditBox(this.font, centerX - 100, centerY - 10, 200, 20, Component.literal(""));
		nameField.setMaxLength(32);
		nameField.setValue("my_preset");
		nameField.setFocused(true);
		this.addRenderableWidget(nameField);

		this.addRenderableWidget(Button.builder(Component.translatable("wpuresound.gui.preset.save"), btn -> {
			String name = nameField.getValue().trim();
			if (!name.isEmpty()) {
				List<Preset> user = PresetManager.loadUserPresets();
				user.add(Preset.fromConfig(name, ConfigManager.get().getConfig()));
				PresetManager.saveUserPresets(user);
			}
			net.minecraft.client.Minecraft.getInstance().setScreen(parent);
		}).pos(centerX - 100, centerY + 20).size(95, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("wpuresound.gui.cancel"), btn -> {
			net.minecraft.client.Minecraft.getInstance().setScreen(parent);
		}).pos(centerX + 5, centerY + 20).size(95, 20).build());
	}
}
