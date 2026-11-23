package com.reusqi.foliageenhancer.client.gui;

import com.reusqi.foliageenhancer.client.FoliageConfig;

import java.util.Locale;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

/**
 * Settings screen built only from vanilla widgets, laid out like the vanilla
 * Video / Sound options sub-screens so it feels native. Changes apply live and
 * are written to the config file when the screen closes.
 */
public class FoliageSettingsScreen extends OptionsSubScreen {
	private static final String KEY = "foliageenhancer.options.";

	private @Nullable DensitySlider densitySlider;
	private @Nullable IntSlider budgetSlider;
	private @Nullable IntSlider rangeSlider;

	public FoliageSettingsScreen(final @Nullable Screen lastScreen) {
		super(lastScreen, net.minecraft.client.Minecraft.getInstance().options, Component.translatable(KEY + "title"));
	}

	@Override
	protected void addOptions() {
		if (this.list == null) {
			return;
		}

		this.list.addHeader(Component.translatable(KEY + "header.general"));
		this.list.addSmall(
			toggle("enabled", FoliageConfig.enabled, v -> FoliageConfig.enabled = v),
			toggle("wind", FoliageConfig.wind, v -> FoliageConfig.wind = v)
		);

		this.list.addHeader(Component.translatable(KEY + "header.effects"));
		this.list.addSmall(
			toggle("spruce_needles", FoliageConfig.spruceNeedles, v -> FoliageConfig.spruceNeedles = v),
			toggle("poplar_leaves", FoliageConfig.poplarLeaves, v -> FoliageConfig.poplarLeaves = v)
		);
		this.list.addSmall(
			toggle("oak_leaves", FoliageConfig.oakLeaves, v -> FoliageConfig.oakLeaves = v),
			toggle("birch_leaves", FoliageConfig.birchLeaves, v -> FoliageConfig.birchLeaves = v)
		);
		this.list.addSmall(
			toggle("dark_oak_leaves", FoliageConfig.darkOakLeaves, v -> FoliageConfig.darkOakLeaves = v),
			toggle("cherry_petals", FoliageConfig.cherryPetals, v -> FoliageConfig.cherryPetals = v)
		);
		this.list.addSmall(
			toggle("pale_oak_leaves", FoliageConfig.paleOakLeaves, v -> FoliageConfig.paleOakLeaves = v),
			toggle("pollen", FoliageConfig.pollen, v -> FoliageConfig.pollen = v)
		);

		this.list.addHeader(Component.translatable(KEY + "header.quality"));
		final CycleButton<FoliageConfig.Preset> presetButton = CycleButton
			.<FoliageConfig.Preset>builder(
				p -> Component.translatable(KEY + "preset." + p.name().toLowerCase(Locale.ROOT)),
				FoliageConfig.preset
			)
			.withValues(FoliageConfig.Preset.values())
			.withTooltip(p -> Tooltip.create(Component.translatable(KEY + "preset." + p.name().toLowerCase(Locale.ROOT) + ".tooltip")))
			.create(Component.translatable(KEY + "preset"), (button, value) -> {
				FoliageConfig.preset = value;
				FoliageConfig.apply();
				this.refreshSliders();
			});
		this.list.addBig(presetButton);

		this.densitySlider = new DensitySlider();
		this.budgetSlider = new IntSlider(
			"particle_budget", FoliageConfig.MIN_BUDGET, FoliageConfig.MAX_BUDGET, 10,
			() -> FoliageConfig.particleBudget, v -> FoliageConfig.particleBudget = v
		);
		this.rangeSlider = new IntSlider(
			"particle_range", FoliageConfig.MIN_RANGE, FoliageConfig.MAX_RANGE, 1,
			() -> FoliageConfig.particleRange, v -> FoliageConfig.particleRange = v
		);
		this.list.addSmall(this.densitySlider, this.budgetSlider);
		this.list.addSmall(this.rangeSlider, null);
		this.refreshSliders();
	}

	/** Sliders are only editable for the Custom preset; otherwise they show the preset's values. */
	private void refreshSliders() {
		final boolean custom = FoliageConfig.preset == FoliageConfig.Preset.CUSTOM;
		final FoliageConfig.Preset p = FoliageConfig.preset;
		if (this.densitySlider != null) {
			this.densitySlider.active = custom;
			this.densitySlider.show(custom ? FoliageConfig.density : p.density);
		}
		if (this.budgetSlider != null) {
			this.budgetSlider.active = custom;
			this.budgetSlider.show(custom ? FoliageConfig.particleBudget : p.budget);
		}
		if (this.rangeSlider != null) {
			this.rangeSlider.active = custom;
			this.rangeSlider.show(custom ? FoliageConfig.particleRange : p.range);
		}
	}

	@Override
	public void removed() {
		FoliageConfig.apply();
		FoliageConfig.save();
		super.removed();
	}

	private static AbstractWidget toggle(final String id, final boolean initial, final BoolSetter setter) {
		return CycleButton.onOffBuilder(initial)
			.withTooltip(v -> Tooltip.create(Component.translatable(KEY + id + ".tooltip")))
			.create(Component.translatable(KEY + id), (button, value) -> {
				setter.set(value);
				FoliageConfig.apply();
			});
	}

	@FunctionalInterface
	private interface BoolSetter {
		void set(boolean value);
	}

	@FunctionalInterface
	private interface IntGetter {
		int get();
	}

	@FunctionalInterface
	private interface IntSetter {
		void set(int value);
	}

	private static final class DensitySlider extends AbstractSliderButton {
		DensitySlider() {
			super(0, 0, 150, 20, Component.literal(""), toSlider(FoliageConfig.density));
			this.setTooltip(Tooltip.create(Component.translatable(KEY + "density.tooltip")));
			this.updateMessage();
		}

		private static double toSlider(final float d) {
			return (d - FoliageConfig.MIN_DENSITY) / (FoliageConfig.MAX_DENSITY - FoliageConfig.MIN_DENSITY);
		}

		private float density() {
			final float raw = (float) (FoliageConfig.MIN_DENSITY + this.value * (FoliageConfig.MAX_DENSITY - FoliageConfig.MIN_DENSITY));
			return Math.round(raw * 10.0F) / 10.0F;
		}

		void show(final float d) {
			this.value = toSlider(d);
			this.updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.translatable(KEY + "density.value", String.format(Locale.ROOT, "%.1f", this.density())));
		}

		@Override
		protected void applyValue() {
			FoliageConfig.density = this.density();
			FoliageConfig.apply();
		}
	}

	private static final class IntSlider extends AbstractSliderButton {
		private final String id;
		private final int min;
		private final int max;
		private final int step;
		private final IntSetter setter;

		IntSlider(final String id, final int min, final int max, final int step, final IntGetter getter, final IntSetter setter) {
			super(0, 0, 150, 20, Component.literal(""), (double) (getter.get() - min) / (max - min));
			this.id = id;
			this.min = min;
			this.max = max;
			this.step = step;
			this.setter = setter;
			this.setTooltip(Tooltip.create(Component.translatable(KEY + id + ".tooltip")));
			this.updateMessage();
		}

		private int current() {
			final int raw = (int) Math.round(this.min + this.value * (this.max - this.min));
			return Math.max(this.min, Math.min(this.max, Math.round((float) raw / this.step) * this.step));
		}

		void show(final int v) {
			this.value = (double) (v - this.min) / (this.max - this.min);
			this.updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.translatable(KEY + this.id + ".value", this.current()));
		}

		@Override
		protected void applyValue() {
			this.setter.set(this.current());
			FoliageConfig.apply();
		}
	}
}
