package com.ooowakaka.wakakatool.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.neoforged.neoforge.common.ModConfigSpec;

public abstract class Feature {
    protected final Minecraft mc = Minecraft.getInstance();
    private final String id;
    private ModConfigSpec.BooleanValue enabledValue;

    protected Feature(String id) {
        this.id = id;
        FeatureManager.register(this);
    }

    public String getDisplayName() {
        String key = "wakakatool.configuration." + id;
        String name = net.minecraft.network.chat.Component.translatable(key).getString();
        return name.equals(key) ? id : name;
    }
    public String getId() {
        return id;
    }

    public void defineConfig(ModConfigSpec.Builder builder) {
        enabledValue = builder
            .comment("开启或关闭此功能")
            .define(id + "Enabled", false);
    }

    public boolean isEnabled() {
        return enabledValue != null && enabledValue.get();
    }

    public void setEnabled(boolean enabled) {
        if (enabledValue != null && enabledValue.get() != enabled) {
            enabledValue.set(enabled);
        }
    }

    public void onEnable() {}

    public void onDisable() {}

    public void onPreMotion() {}

    public void onRender(float partialTick) {}
    public boolean onPacketSend(Packet<?> packet) {
        return false;
    }

    public void onBeforeUseItemOn() {}
}
