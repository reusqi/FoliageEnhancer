package com.reusqi.foliageenhancer.client.mixin;

import com.reusqi.foliageenhancer.client.gui.FoliageSettingsScreen;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
	protected OptionsScreenMixin(final Component title) {
		super(title);
	}

	@Inject(at = @At("TAIL"), method = "init")
	private void foliageenhancer$addSettingsButton(final CallbackInfo ci) {
		this.addRenderableWidget(
			Button.builder(
					Component.translatable("foliageenhancer.options.button"),
					button -> this.minecraft.gui.setScreen(new FoliageSettingsScreen(this))
				)
				.bounds(5, this.height - 25, 50, 20)
				.tooltip(Tooltip.create(Component.translatable("foliageenhancer.options.title")))
				.build()
		);
	}
}
