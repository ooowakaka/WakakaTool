package com.ooowakaka.wakakatool.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import com.ooowakaka.wakakatool.feature.ChainSlideBoostFeature;
import com.ooowakaka.wakakatool.Wakakatool;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.chainConveyor"
    + ".ChainConveyorInteractionHandler", remap = false)
public class ChainConveyorIActiveMixin {

    @WrapOperation(
        method = "clientTick",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/kinetics/chainConveyor"
                + "/ChainConveyorInteractionHandler;isActive()Z"),
        remap = false)
    private static boolean wrapIsActive(Operation<Boolean> original) {
        try {
            if (ChainSlideBoostFeature.isEmptyHandRideActive())
                return true;
        } catch (Exception e) {
            Wakakatool.LOGGER.warn("空手骑行激活检查异常", e);
        }
        return original.call();
    }
}
