package com.ooowakaka.wakakatool.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class FeatureManager {
    private static final List<Feature> FEATURES = new ArrayList<>();

    private FeatureManager() {}

    // Feature instances register themselves in their constructor.
    // WakakatoolConfig.build() must be called after all Feature
    // constructors to ensure defineConfig() sees every feature.
    static void register(Feature feature) {
        FEATURES.add(feature);
    }

    public static boolean isEnabled(String id) {
        for (Feature f : FEATURES) {
            if (f.getId().equals(id))
                return f.isEnabled();
        }
        return false;
    }

    public static void toggle(String id) {
        for (Feature f : FEATURES) {
            if (f.getId().equals(id)) {
                boolean wasOn = f.isEnabled();
                f.setEnabled(!wasOn);
                showToggleFeedback(f, !wasOn);
                return;
            }
        }
    }

    private static void showToggleFeedback(Feature f, boolean nowOn) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        String state = nowOn ? "§a开启" : "§c关闭";
        player.displayClientMessage(
            Component.literal("§7[Wakakatool] " + f.getDisplayName() + " " + state), true);
    }

    public static List<Feature> getAll() {
        return Collections.unmodifiableList(FEATURES);
    }

    public static void firePreMotion() {
        for (Feature f : FEATURES) {
            f.onPreMotion();
        }
    }

    public static boolean firePacketSend(Packet<?> packet) {
        for (Feature f : FEATURES) {
            if (f.onPacketSend(packet))
                return true;
        }
        return false;
    }

    public static void fireBeforeUseItemOn() {
        for (Feature f : FEATURES) {
            f.onBeforeUseItemOn();
        }
    }

    public static void fireRender(float partialTick) {
        for (Feature f : FEATURES) {
            f.onRender(partialTick);
        }
    }
}
