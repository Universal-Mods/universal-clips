package com.universalmods.universal_clips.registry;

import com.universalmods.universal_clips.UniversalClips;
import com.universalmods.universal_clips.block.AutoClipperBlock;
import com.universalmods.universal_clips.block.ClipMarketBlock;
import com.universalmods.universal_clips.block.ClipPressBlock;
import com.universalmods.universal_clips.block.ClipSimulatorBlock;
import com.universalmods.universal_clips.block.ComputeModuleBlock;
import com.universalmods.universal_clips.block.EnergyBatteryBlock;
import com.universalmods.universal_clips.block.ProbeLauncherBlock;
import com.universalmods.universal_clips.block.SolarFarmBlock;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(UniversalClips.MODID);

    private static final BlockBehaviour.Properties MACHINE_PROPERTIES = BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL);

    public static final DeferredBlock<ClipPressBlock> CLIP_PRESS =
            BLOCKS.registerBlock("clip_press", ClipPressBlock::new, MACHINE_PROPERTIES);

    public static final DeferredBlock<AutoClipperBlock> AUTO_CLIPPER =
            BLOCKS.registerBlock("auto_clipper", AutoClipperBlock::new, MACHINE_PROPERTIES);

    public static final DeferredBlock<ClipMarketBlock> CLIP_MARKET =
            BLOCKS.registerBlock("clip_market", ClipMarketBlock::new, MACHINE_PROPERTIES);

    public static final DeferredBlock<ComputeModuleBlock> PROCESSOR_CORE =
            BLOCKS.registerBlock("processor_core",
                    props -> new ComputeModuleBlock(props, "message.universal_clips.processor_core.hint"),
                    MACHINE_PROPERTIES);

    public static final DeferredBlock<ComputeModuleBlock> MEMORY_BANK =
            BLOCKS.registerBlock("memory_bank",
                    props -> new ComputeModuleBlock(props, "message.universal_clips.memory_bank.hint"),
                    MACHINE_PROPERTIES);

    public static final DeferredBlock<ClipSimulatorBlock> CLIP_SIMULATOR =
            BLOCKS.registerBlock("clip_simulator", ClipSimulatorBlock::new, MACHINE_PROPERTIES);

    public static final DeferredBlock<SolarFarmBlock> SOLAR_FARM =
            BLOCKS.registerBlock("solar_farm", SolarFarmBlock::new, MACHINE_PROPERTIES);

    public static final DeferredBlock<EnergyBatteryBlock> ENERGY_BATTERY =
            BLOCKS.registerBlock("energy_battery", EnergyBatteryBlock::new, MACHINE_PROPERTIES);

    public static final DeferredBlock<ProbeLauncherBlock> PROBE_LAUNCHER =
            BLOCKS.registerBlock("probe_launcher", ProbeLauncherBlock::new, MACHINE_PROPERTIES);

    private ModBlocks() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
