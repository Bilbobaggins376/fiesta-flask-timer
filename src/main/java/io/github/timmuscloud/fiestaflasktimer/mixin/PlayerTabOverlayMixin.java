package io.github.timmuscloud.fiestaflasktimer.mixin;

import io.github.timmuscloud.fiestaflasktimer.recorder.TabListFooter;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reads (never changes) the tab list footer, where Hypixel lists active effects. */
@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
	@Inject(method = "setFooter", at = @At("HEAD"))
	private void fiestaflasktimer$onSetFooter(Component footer, CallbackInfo ci) {
		TabListFooter.set(footer);
	}
}
