package com.ooowakaka.wakakatool.mixin;

import com.ooowakaka.wakakatool.feature.FeatureManager;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientPacketListenerMixin {

    @WrapOperation(
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/Connection;send(Lnet/minecraft/network/protocol/Packet;)V"),
        method = "send(Lnet/minecraft/network/protocol/Packet;)V")
    private void wrapSendPacket(Connection connection, Packet<?> packet,
                                Operation<Void> original) {
        if (FeatureManager.firePacketSend(packet))
            return;

        if (packet instanceof ServerboundUseItemOnPacket)
            FeatureManager.fireBeforeUseItemOn();

        original.call(connection, packet);
    }
}
