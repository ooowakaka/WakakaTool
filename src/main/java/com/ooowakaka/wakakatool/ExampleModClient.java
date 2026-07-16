package com.ooowakaka.wakakatool;

import com.ooowakaka.wakakatool.keybind.KeybindManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Wakakatool.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Wakakatool.MODID, value = Dist.CLIENT)
public class ExampleModClient {
    public ExampleModClient(ModContainer container, IEventBus modEventBus) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(this::onRegisterKeyMappings);
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        KeybindManager.init();
        KeybindManager.getAll().values().forEach(event::register);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        Wakakatool.LOGGER.info("{} client setup complete.", Wakakatool.MODID);
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        KeybindManager.handleTicks();
    }
}
