package com.ooowakaka.wakakatool.mixin;

import com.ooowakaka.wakakatool.feature.CardboardFeature;
import com.ooowakaka.wakakatool.feature.FeatureManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.world.entity.Entity.class)
public abstract class EntityPoseMixin {

    @Inject(method = "getPose()Lnet/minecraft/world/entity/Pose;",
        at = @At("RETURN"), cancellable = true)
    private void onGetPose(CallbackInfoReturnable<Pose> cir) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || (Object) this != player)
            return;

        CardboardFeature cf = cardboard();
        if (cf == null || !cf.isEnabled())
            return;

        if (player.input.shiftKeyDown)
            return;

        if (cf.isNormalView()) {
            if (cir.getReturnValue() == Pose.CROUCHING)
                cir.setReturnValue(Pose.STANDING);
            return;
        }

        Pose pose = cir.getReturnValue();
        if (pose != Pose.SWIMMING && pose != Pose.SLEEPING && pose != Pose.DYING) {
            cir.setReturnValue(Pose.CROUCHING);
        }
    }

    @Inject(method = "isCrouching()Z", at = @At("HEAD"), cancellable = true)
    private void onIsCrouching(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || (Object) this != player)
            return;

        CardboardFeature cf = cardboard();
        if (cf == null || !cf.isEnabled())
            return;

        if (player.input.shiftKeyDown)
            return;

        cir.setReturnValue(false);
    }

    @Inject(method = "isShiftKeyDown()Z", at = @At("HEAD"), cancellable = true)
    private void onIsShiftKeyDown(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || (Object) this != player)
            return;

        CardboardFeature cf = cardboard();
        if (cf == null || !cf.isEnabled())
            return;

        if (player.input.shiftKeyDown)
            return;

        cir.setReturnValue(false);
    }

    private static volatile CardboardFeature cachedCf;
    private static volatile boolean cacheResolved;

    private static CardboardFeature cardboard() {
        if (!cacheResolved) {
            for (var f : FeatureManager.getAll()) {
                if (f instanceof CardboardFeature cf) {
                    cachedCf = cf;
                    break;
                }
            }
            cacheResolved = true;
        }
        return cachedCf;
    }
}
