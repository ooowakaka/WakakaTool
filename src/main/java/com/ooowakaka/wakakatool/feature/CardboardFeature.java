package com.ooowakaka.wakakatool.feature;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class CardboardFeature extends Feature {

    private ModConfigSpec.BooleanValue normalView;
    private boolean wasEnabled;
    private boolean wasNormalView;
    private boolean sendingReleaseForInteraction;

    public CardboardFeature() {
        super("cardboard");
    }

    @Override
    public void defineConfig(ModConfigSpec.Builder builder) {
        super.defineConfig(builder);

        normalView = builder
            .comment("开启后客户端摄像机使用正常玩家高度，服务器端仍是盒子形态。")
            .define("cardboardNormalView", false);
    }

    public boolean isNormalView() {
        return normalView != null && normalView.get();
    }

    public void setNormalView(boolean value) {
        if (normalView != null) normalView.set(value);
    }

    @Override
    public void onEnable() {
        wasNormalView = false;
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(
                mc.player,
                ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
        }
    }

    @Override
    public void onPreMotion() {
        boolean now = isEnabled();
        if (now && !wasEnabled) onEnable();
        if (!now && wasEnabled) onDisable();
        wasEnabled = now;

        if (!now) return;
        if (mc.player == null) return;
        boolean nv = isNormalView();
        if (nv != wasNormalView) {
            mc.player.refreshDimensions();
            wasNormalView = nv;
        }

        if (mc.player.isPassenger()) return;
        if (ChainSlideBoostFeature.isPlayerRidingChain()) return;

        mc.player.input.shiftKeyDown = false;
        mc.player.connection.send(new ServerboundPlayerCommandPacket(
            mc.player,
            ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY));
    }

    @Override
    public boolean onPacketSend(Packet<?> packet) {
        if (!isEnabled()) return false;
        if (mc.player == null) return false;

        if (packet instanceof ServerboundPlayerCommandPacket cmd
            && cmd.getAction() == ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY) {
            return !sendingReleaseForInteraction;
        }
        return false;
    }

    @Override
    public void onBeforeUseItemOn() {
        if (!isEnabled()) return;
        if (mc.player == null) return;
        sendingReleaseForInteraction = true;
        try {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(
                mc.player,
                ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
        } finally {
            sendingReleaseForInteraction = false;
        }
    }

    public static void fixSneakingSpeed(LocalPlayer player) {
        var attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr != null)
            attr.removeModifier(ResourceLocation.withDefaultNamespace("sneaking"));
    }
}
