package com.ooowakaka.wakakatool.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;

import com.ooowakaka.wakakatool.feature.FeatureManager;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(
        at = @At("HEAD"),
        method = "renderLevel(Lnet/minecraft/client/DeltaTracker;)V")
    private void onRenderLevel(DeltaTracker deltaTracker, CallbackInfo ci) {
        FeatureManager.fireRender(
            deltaTracker.getGameTimeDeltaPartialTick(false));
    }
}
