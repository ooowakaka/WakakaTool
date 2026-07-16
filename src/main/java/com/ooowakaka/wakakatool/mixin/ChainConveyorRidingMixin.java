package com.ooowakaka.wakakatool.mixin;

import java.util.function.Predicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;

import com.ooowakaka.wakakatool.feature.ChainSlideBoostFeature;
import com.ooowakaka.wakakatool.Wakakatool;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.chainConveyor"
    + ".ChainConveyorRidingHandler", remap = false)
public class ChainConveyorRidingMixin {

    @WrapOperation(
        method = "clientTick",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;"
                + "isHolding(Ljava/util/function/Predicate;)Z"),
        remap = false)
    private static boolean wrapIsHoldingClientTick(LocalPlayer player,
        Predicate<Item> predicate, Operation<Boolean> original) {
        boolean result = original.call(player, predicate);
        if (result)
            return true;

        try {
            if (!ChainSlideBoostFeature.isEmptyHandRideActive())
                return false;

            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.player.isShiftKeyDown())
                return false;

            return true;
        } catch (Exception e) {
            Wakakatool.LOGGER.warn("空手骑行客户端Tick检查异常", e);
        }
        return result;
    }
}
