package com.ooowakaka.wakakatool.config;

import com.ooowakaka.wakakatool.feature.Feature;
import com.ooowakaka.wakakatool.feature.FeatureManager;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class WakakatoolConfig {
    private static ModConfigSpec spec;

    private WakakatoolConfig() {}

    public static void build() {
        if (spec != null) return;
        var builder = new ModConfigSpec.Builder();

        for (Feature f : FeatureManager.getAll()) {
            f.defineConfig(builder);
        }

        spec = builder.build();
    }

    public static ModConfigSpec getSpec() {
        if (spec == null) throw new IllegalStateException("Call build() first");
        return spec;
    }
}
