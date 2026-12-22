package com.universalmods.universal_clips;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(value = UniversalClips.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = UniversalClips.MODID, value = Dist.CLIENT)
public class UniversalClipsClient {
    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        UniversalClips.LOGGER.info("Universal Clips client setup complete");
    }
}
