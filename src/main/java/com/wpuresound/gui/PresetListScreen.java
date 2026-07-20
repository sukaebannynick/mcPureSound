package com.wpuresound.gui;

import com.wpuresound.config.ConfigManager;
import com.wpuresound.preset.Preset;
import com.wpuresound.preset.PresetManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class PresetListScreen extends Screen {
	private final Screen parent;
	private final List<Button> presetButtons = new ArrayList<>();
	private final List<String> presetNames = new ArrayList<>();

	public PresetListScreen(Screen parent) {
		super(Component.translatable("wpuresound.gui.preset.manage"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		List<Preset> user = PresetManager.loadUserPresets();
		int x = this.width / 2 - 100;
		int y = 40;
		presetButtons.clear();
		presetNames.clear();
		for (Preset preset : user) {
			final String name = preset.name;
			Button button = Button.builder(Component.literal(name), btn -> {
				preset.applyTo(ConfigManager.get().getConfig());
				ConfigManager.get().save();
				net.minecraft.client.Minecraft.getInstance().setScreen(parent);
			}).pos(x, y).size(200, 20).build();
			button.setTooltip(Tooltip.create(Component.translatable("wpuresound.gui.preset.manage.hint")));
			this.addRenderableWidget(button);
			presetButtons.add(button);
			presetNames.add(name);
			y += 25;
		}

		this.addRenderableWidget(Button.builder(Component.translatable("wpuresound.gui.back"), btn ->
				net.minecraft.client.Minecraft.getInstance().setScreen(parent)
		).pos(x, this.height - 30).size(200, 20).build());
	}

	@Override
	public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean hold) {
		if (event.button() == 1) {
			double mx = event.x();
			double my = event.y();
			for (int i = 0; i < presetButtons.size(); i++) {
				Button b = presetButtons.get(i);
				if (b.isMouseOver(mx, my)) {
					String name = presetNames.get(i);
					List<Preset> current = PresetManager.loadUserPresets();
					current.removeIf(p -> p.name.equals(name));
					PresetManager.saveUserPresets(current);
					net.minecraft.client.Minecraft.getInstance().setScreen(new PresetListScreen(parent));
					return true;
				}
			}
		}
		return super.mouseClicked(event, hold);
	}
}
