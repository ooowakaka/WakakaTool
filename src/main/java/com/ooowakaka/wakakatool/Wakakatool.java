package com.ooowakaka.wakakatool;
import com.ooowakaka.wakakatool.config.WakakatoolConfig;
import com.ooowakaka.wakakatool.feature.CancelCardboardVisualsFeature;
import com.ooowakaka.wakakatool.feature.CardboardFeature;
import com.ooowakaka.wakakatool.feature.ChainSlideBoostFeature;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(Wakakatool.MODID)
public class Wakakatool {
    public static final String MODID = "wakakatool";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public Wakakatool(IEventBus modEventBus, ModContainer modContainer) {
        new CancelCardboardVisualsFeature();
        new ChainSlideBoostFeature();
        new CardboardFeature();

        WakakatoolConfig.build();

        modEventBus.addListener(this::commonSetup);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(ModConfig.Type.COMMON, WakakatoolConfig.getSpec());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("{} common setup complete.", MODID);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("{} server starting.", MODID);
    }
}
