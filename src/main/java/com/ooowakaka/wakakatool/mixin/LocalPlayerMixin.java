package com.ooowakaka.wakakatool.mixin;

import com.ooowakaka.wakakatool.feature.CardboardFeature;
import com.ooowakaka.wakakatool.feature.FeatureManager;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @Inject(at = @At("HEAD"), method = "sendPosition()V")
    private void onSendPositionHEAD(CallbackInfo ci) {
        FeatureManager.firePreMotion();
    }

    @Inject(
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z",
            ordinal = 0),
        method = "aiStep()V")
    private void onCardboardFixSpeed(CallbackInfo ci) {
        if (!FeatureManager.isEnabled("cardboard"))
            return;
        CardboardFeature.fixSneakingSpeed((LocalPlayer) (Object) this);
    }
}
