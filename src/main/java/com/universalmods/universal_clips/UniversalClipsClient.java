package com.universalmods.universal_clips;

import com.universalmods.universal_clips.client.screen.AutoClipperScreen;
import com.universalmods.universal_clips.client.screen.ClipMarketScreen;
import com.universalmods.universal_clips.client.screen.ClipSimulatorScreen;
import com.universalmods.universal_clips.client.screen.ProbeLauncherScreen;
import com.universalmods.universal_clips.registry.ModMenuTypes;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = UniversalClips.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = UniversalClips.MODID, value = Dist.CLIENT)
public class UniversalClipsClient {
    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        UniversalClips.LOGGER.info("Universal Clips client setup complete");
    }

    @SubscribeEvent
    static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.AUTO_CLIPPER.get(), AutoClipperScreen::new);
        event.register(ModMenuTypes.CLIP_MARKET.get(), ClipMarketScreen::new);
        event.register(ModMenuTypes.CLIP_SIMULATOR.get(), ClipSimulatorScreen::new);
        event.register(ModMenuTypes.PROBE_LAUNCHER.get(), ProbeLauncherScreen::new);
    }
}
