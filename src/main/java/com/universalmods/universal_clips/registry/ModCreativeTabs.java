package com.universalmods.universal_clips.registry;

import com.universalmods.universal_clips.UniversalClips;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UniversalClips.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> UNIVERSAL_CLIPS_TAB =
            CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.universal_clips"))
                    .withTabsBefore(CreativeModeTabs.REDSTONE_BLOCKS)
                    .icon(() -> ModItems.PAPERCLIP.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.PAPERCLIP.get());
                        output.accept(ModItems.WIRE_SPOOL.get());
                        output.accept(ModItems.CLIP_PRESS_ITEM.get());
                        output.accept(ModItems.AUTO_CLIPPER_ITEM.get());
                        output.accept(ModItems.CLIP_MARKET_ITEM.get());
                        output.accept(ModItems.PROCESSOR_CORE_ITEM.get());
                        output.accept(ModItems.MEMORY_BANK_ITEM.get());
                        output.accept(ModItems.CLIP_SIMULATOR_ITEM.get());
                        output.accept(ModItems.SOLAR_FARM_ITEM.get());
                        output.accept(ModItems.ENERGY_BATTERY_ITEM.get());
                        output.accept(ModItems.VON_NEUMANN_PROBE.get());
                        output.accept(ModItems.PROBE_LAUNCHER_ITEM.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus bus) {
        CREATIVE_MODE_TABS.register(bus);
    }
}
