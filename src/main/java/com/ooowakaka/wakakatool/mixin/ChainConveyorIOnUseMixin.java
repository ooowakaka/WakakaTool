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
import net.minecraft.world.item.ItemStack;

import com.ooowakaka.wakakatool.feature.ChainSlideBoostFeature;
import com.ooowakaka.wakakatool.Wakakatool;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.chainConveyor"
    + ".ChainConveyorInteractionHandler", remap = false)
public class ChainConveyorIOnUseMixin {

    @WrapOperation(
        method = "onUse",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;"
                + "isHolding(Ljava/util/function/Predicate;)Z"),
        remap = false)
    private static boolean wrapIsHoldingOnUse(LocalPlayer player,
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

            ItemStack mainHand = mc.player.getMainHandItem();
            if (mainHand.isEmpty())
                return true;
        } catch (Exception e) {
            Wakakatool.LOGGER.warn("空手骑行右键检查异常", e);
        }
        return result;
    }
}
