package com.ooowakaka.wakakatool.keybind;

import com.ooowakaka.wakakatool.feature.Feature;
import com.ooowakaka.wakakatool.feature.FeatureManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.Map;

public final class KeybindManager {
    private static final Map<String, KeyMapping> BINDS = new LinkedHashMap<>();

    private KeybindManager() {}

    public static void init() {
        BINDS.clear();
        for (Feature f : FeatureManager.getAll()) {
            String key = "wakakatool.key." + f.getId();
            KeyMapping km = new KeyMapping(key, InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN, "wakakatool.key.category");
            BINDS.put(f.getId(), km);
        }
    }

    public static Map<String, KeyMapping> getAll() {
        return Collections.unmodifiableMap(BINDS);
    }

    public static void handleTicks() {
        for (var e : BINDS.entrySet()) {
            while (e.getValue().consumeClick()) {
                FeatureManager.toggle(e.getKey());
            }
        }
    }
}
