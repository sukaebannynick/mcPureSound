package com.wpuresound.gui;

import com.wpuresound.config.ConfigManager;
import com.wpuresound.config.SoundConfig;
import com.wpuresound.preset.Preset;
import com.wpuresound.preset.PresetManager;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import com.wpuresound.gui.PresetNameScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class WPSoundScreen {
	public static Screen create(Screen parent) {
		SoundConfig config = ConfigManager.get().getConfig();

		Option<?> resetOption = ButtonOption.createBuilder()
				.name(Component.translatable("wpuresound.gui.reset"))
				.description(OptionDescription.of(Component.translatable("wpuresound.gui.reset.desc")))
				.text(Component.translatable("wpuresound.gui.reset"))
				.action((screen, option) -> {
					resetEqualizer();
					refresh(screen);
				})
				.build();

		Option<Float> eq31 = eqOption(config, c -> c.eq31, (c, v) -> c.eq31 = v, "31 Hz");
		Option<Float> eq62 = eqOption(config, c -> c.eq62, (c, v) -> c.eq62 = v, "62 Hz");
		Option<Float> eq125 = eqOption(config, c -> c.eq125, (c, v) -> c.eq125 = v, "125 Hz");
		Option<Float> eq250 = eqOption(config, c -> c.eq250, (c, v) -> c.eq250 = v, "250 Hz");
		Option<Float> eq500 = eqOption(config, c -> c.eq500, (c, v) -> c.eq500 = v, "500 Hz");
		Option<Float> eq1000 = eqOption(config, c -> c.eq1000, (c, v) -> c.eq1000 = v, "1 kHz");
		Option<Float> eq2000 = eqOption(config, c -> c.eq2000, (c, v) -> c.eq2000 = v, "2 kHz");
		Option<Float> eq4000 = eqOption(config, c -> c.eq4000, (c, v) -> c.eq4000 = v, "4 kHz");
		Option<Float> eq8000 = eqOption(config, c -> c.eq8000, (c, v) -> c.eq8000 = v, "8 kHz");
		Option<Float> eq16000 = eqOption(config, c -> c.eq16000, (c, v) -> c.eq16000 = v, "16 kHz");

		YetAnotherConfigLib builder = YetAnotherConfigLib.createBuilder()
				.title(Component.translatable("wpuresound.gui.title"))
				.save(ConfigManager.get()::save)
				.category(ConfigCategory.createBuilder()
						.name(Component.translatable("wpuresound.gui.category.equalizer"))
						.tooltip(Component.translatable("wpuresound.gui.category.equalizer.tooltip"))
						.group(OptionGroup.createBuilder().name(Component.translatable("wpuresound.gui.group.bands")).options(List.of(
								eq31, eq62, eq125, eq250, eq500, eq1000, eq2000, eq4000, eq8000, eq16000
						)).build())
						.group(OptionGroup.createBuilder().name(Component.translatable("wpuresound.gui.group.actions")).options(List.of(resetOption)).build())
						.build())
				.category(masterCategory(config))
				.category(environmentCategory(config))
				.category(presetCategory(config))
				.build();

		return builder.generateScreen(parent);
	}

	private static Option<Float> eqOption(SoundConfig config, Function<SoundConfig, Float> getter,
	                                      BiConsumer<SoundConfig, Float> setter, String label) {
		return Option.createBuilder(Float.class)
				.name(Component.literal(label))
				.binding(0.0F, () -> getter.apply(config), v -> {
					setter.accept(config, v);
					ConfigManager.get().save();
				})
				.controller(opt -> FloatSliderControllerBuilder.create(opt)
						.range(-12.0F, 12.0F)
						.step(0.5F)
						.valueFormatter(val -> Component.translatable("wpuresound.gui.db", String.format("%+.1f", val))))
				.build();
	}

	private static ConfigCategory masterCategory(SoundConfig config) {
		Option<Float> masterVolume = Option.createBuilder(Float.class)
				.name(Component.translatable("wpuresound.gui.master.volume"))
				.binding(1.0F, () -> config.masterVolume, v -> {
					config.masterVolume = v;
					ConfigManager.get().save();
				})
				.controller(opt -> FloatSliderControllerBuilder.create(opt)
						.range(0.0F, 2.0F)
						.step(0.01F)
						.valueFormatter(val -> Component.translatable("wpuresound.gui.value", String.format("%.2f", val))))
				.build();

		Option<Float> pan = Option.createBuilder(Float.class)
				.name(Component.translatable("wpuresound.gui.master.pan"))
				.binding(0.0F, () -> config.pan, v -> {
					config.pan = v;
					ConfigManager.get().save();
				})
				.controller(opt -> FloatSliderControllerBuilder.create(opt)
						.range(-1.0F, 1.0F)
						.step(0.01F)
						.valueFormatter(val -> Component.translatable("wpuresound.gui.percent", (int) (val * 100.0F))))
				.build();

		Option<Float> width = Option.createBuilder(Float.class)
				.name(Component.translatable("wpuresound.gui.master.width"))
				.description(OptionDescription.of(Component.translatable("wpuresound.gui.master.width.desc")))
				.binding(0.0F, () -> config.width, v -> {
					config.width = v;
					ConfigManager.get().save();
				})
				.controller(opt -> FloatSliderControllerBuilder.create(opt)
						.range(0.0F, 1.0F)
						.step(0.01F)
						.valueFormatter(val -> Component.translatable("wpuresound.gui.value", String.format("%.2f", val))))
				.build();

		Option<Float> footstepVolume = Option.createBuilder(Float.class)
				.name(Component.translatable("wpuresound.gui.master.footstep"))
				.binding(1.0F, () -> config.footstepVolume, v -> {
					config.footstepVolume = v;
					ConfigManager.get().save();
				})
				.controller(opt -> FloatSliderControllerBuilder.create(opt)
						.range(0.0F, 2.0F)
						.step(0.01F)
						.valueFormatter(val -> Component.translatable("wpuresound.gui.value", String.format("%.2f", val))))
				.build();

		return ConfigCategory.createBuilder()
				.name(Component.translatable("wpuresound.gui.category.master"))
				.group(OptionGroup.createBuilder().name(Component.translatable("wpuresound.gui.group.general")).options(List.of(masterVolume, pan, width, footstepVolume)).build())
				.build();
	}

	private static ConfigCategory environmentCategory(SoundConfig config) {
		Option<Boolean> footsteps = toggle(config, c -> c.footsteps, (c, v) -> c.footsteps = v, "wpuresound.gui.env.footsteps");
		Option<Boolean> blocks = toggle(config, c -> c.blocks, (c, v) -> c.blocks = v, "wpuresound.gui.env.blocks");
		Option<Boolean> ambient = toggle(config, c -> c.ambient, (c, v) -> c.ambient = v, "wpuresound.gui.env.ambient");
		Option<Boolean> mobs = toggle(config, c -> c.mobs, (c, v) -> c.mobs = v, "wpuresound.gui.env.mobs");

		Option<Float> reverb = Option.createBuilder(Float.class)
				.name(Component.translatable("wpuresound.gui.env.reverb"))
				.binding(0.0F, () -> config.reverb, v -> {
					config.reverb = v;
					ConfigManager.get().save();
				})
				.controller(opt -> FloatSliderControllerBuilder.create(opt)
						.range(0.0F, 1.0F)
						.step(0.01F)
						.valueFormatter(val -> Component.translatable("wpuresound.gui.value", String.format("%.2f", val))))
				.build();

		Option<Boolean> underwater = toggle(config, c -> c.underwaterFilter, (c, v) -> c.underwaterFilter = v, "wpuresound.gui.env.underwater");

		return ConfigCategory.createBuilder()
				.name(Component.translatable("wpuresound.gui.category.environment"))
				.group(OptionGroup.createBuilder().name(Component.translatable("wpuresound.gui.group.categories")).options(List.of(footsteps, blocks, ambient, mobs)).build())
				.group(OptionGroup.createBuilder().name(Component.translatable("wpuresound.gui.group.effects")).options(List.of(reverb, underwater)).build())
				.build();
	}

	private static Option<Boolean> toggle(SoundConfig config,
	                                      Function<SoundConfig, Boolean> getter,
	                                      BiConsumer<SoundConfig, Boolean> setter, String key) {
		return Option.createBuilder(Boolean.class)
				.name(Component.translatable(key))
				.binding(true, () -> getter.apply(config), v -> {
					setter.accept(config, v);
					ConfigManager.get().save();
				})
				.controller(BooleanControllerBuilder::create)
				.build();
	}

	private static ConfigCategory presetCategory(SoundConfig config) {
		List<Preset> builtIn = Preset.builtInPresets();
		List<Preset> user = PresetManager.loadUserPresets();

		List<Option<?>> applyButtons = new ArrayList<>();
		for (Preset preset : builtIn) {
			Option<?> applyButton = ButtonOption.createBuilder()
					.name(Component.literal(preset.name))
					.description(OptionDescription.of(Component.translatable("wpuresound.gui.preset.apply.desc", preset.name)))
					.text(Component.translatable("wpuresound.gui.preset.apply"))
					.action((screen, option) -> {
						preset.applyTo(ConfigManager.get().getConfig());
						ConfigManager.get().save();
						refresh(screen);
					})
					.build();
			applyButtons.add(applyButton);
		}

		for (Preset preset : user) {
			Option<?> applyButton = ButtonOption.createBuilder()
					.name(Component.literal(preset.name))
					.description(OptionDescription.of(Component.translatable("wpuresound.gui.preset.apply.desc", preset.name)))
					.text(Component.translatable("wpuresound.gui.preset.apply"))
					.action((screen, option) -> {
						preset.applyTo(ConfigManager.get().getConfig());
						ConfigManager.get().save();
						refresh(screen);
					})
					.build();
			applyButtons.add(applyButton);
		}

		Option<?> saveCurrent = ButtonOption.createBuilder()
				.name(Component.translatable("wpuresound.gui.preset.save"))
				.description(OptionDescription.of(Component.translatable("wpuresound.gui.preset.save.desc")))
				.text(Component.translatable("wpuresound.gui.preset.save"))
				.action((screen, option) -> {
					if (screen instanceof Screen s) {
						net.minecraft.client.Minecraft.getInstance().setScreen(new PresetNameScreen(s));
					}
				})
				.build();

		Option<?> manageButton = ButtonOption.createBuilder()
				.name(Component.translatable("wpuresound.gui.preset.manage"))
				.description(OptionDescription.of(Component.translatable("wpuresound.gui.preset.manage.desc")))
				.text(Component.translatable("wpuresound.gui.preset.manage"))
				.action((screen, option) -> {
					if (screen instanceof Screen s) {
						net.minecraft.client.Minecraft.getInstance().setScreen(new PresetListScreen(s));
					}
				})
				.build();

		var builder = ConfigCategory.createBuilder()
				.name(Component.translatable("wpuresound.gui.category.presets"))
				.tooltip(Component.translatable("wpuresound.gui.category.presets.tooltip"))
				.group(OptionGroup.createBuilder().name(Component.translatable("wpuresound.gui.group.apply")).options(applyButtons).build())
				.group(OptionGroup.createBuilder().name(Component.translatable("wpuresound.gui.group.save")).options(List.of(saveCurrent, manageButton)).build());

		return builder.build();
	}

	private static void refresh(Screen screen) {
		if (screen instanceof Screen s) {
			net.minecraft.client.Minecraft.getInstance().setScreen(WPSoundScreen.create(s));
		}
	}

	private static void resetEqualizer() {
		SoundConfig config = ConfigManager.get().getConfig();
		config.eq31 = 0.0F;
		config.eq62 = 0.0F;
		config.eq125 = 0.0F;
		config.eq250 = 0.0F;
		config.eq500 = 0.0F;
		config.eq1000 = 0.0F;
		config.eq2000 = 0.0F;
		config.eq4000 = 0.0F;
		config.eq8000 = 0.0F;
		config.eq16000 = 0.0F;
		ConfigManager.get().save();
	}
}
