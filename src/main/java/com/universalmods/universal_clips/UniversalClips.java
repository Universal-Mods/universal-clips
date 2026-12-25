package com.universalmods.universal_clips;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.universalmods.universal_clips.registry.ModBlockEntities;
import com.universalmods.universal_clips.registry.ModBlocks;
import com.universalmods.universal_clips.registry.ModCreativeTabs;
import com.universalmods.universal_clips.registry.ModItems;
import com.universalmods.universal_clips.registry.ModMenuTypes;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(UniversalClips.MODID)
public class UniversalClips {
    public static final String MODID = "universal_clips";
    public static final Logger LOGGER = LogUtils.getLogger();

    public UniversalClips(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.AUTO_CLIPPER.get(),
                (be, side) -> be.getAutomationHandler());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.CLIP_MARKET.get(),
                (be, side) -> be.getItemHandler());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.CLIP_MARKET.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.CLIP_SIMULATOR.get(),
                (be, side) -> be.getItemHandler());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.CLIP_SIMULATOR.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.SOLAR_FARM.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.ENERGY_BATTERY.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.PROBE_LAUNCHER.get(),
                (be, side) -> be.getAutomationHandler());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.PROBE_LAUNCHER.get(),
                (be, side) -> be.getEnergyStorage());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Universal Clips initialized (mod_id={})", MODID);
    }
}
