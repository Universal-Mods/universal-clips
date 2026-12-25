package com.universalmods.universal_clips.registry;

import com.universalmods.universal_clips.UniversalClips;
import com.universalmods.universal_clips.block.entity.AutoClipperBlockEntity;
import com.universalmods.universal_clips.block.entity.ClipMarketBlockEntity;
import com.universalmods.universal_clips.block.entity.ClipSimulatorBlockEntity;
import com.universalmods.universal_clips.block.entity.EnergyBatteryBlockEntity;
import com.universalmods.universal_clips.block.entity.ProbeLauncherBlockEntity;
import com.universalmods.universal_clips.block.entity.SolarFarmBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UniversalClips.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoClipperBlockEntity>> AUTO_CLIPPER =
            BLOCK_ENTITIES.register("auto_clipper", () ->
                    BlockEntityType.Builder.of(AutoClipperBlockEntity::new, ModBlocks.AUTO_CLIPPER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ClipMarketBlockEntity>> CLIP_MARKET =
            BLOCK_ENTITIES.register("clip_market", () ->
                    BlockEntityType.Builder.of(ClipMarketBlockEntity::new, ModBlocks.CLIP_MARKET.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ClipSimulatorBlockEntity>> CLIP_SIMULATOR =
            BLOCK_ENTITIES.register("clip_simulator", () ->
                    BlockEntityType.Builder.of(ClipSimulatorBlockEntity::new, ModBlocks.CLIP_SIMULATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarFarmBlockEntity>> SOLAR_FARM =
            BLOCK_ENTITIES.register("solar_farm", () ->
                    BlockEntityType.Builder.of(SolarFarmBlockEntity::new, ModBlocks.SOLAR_FARM.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyBatteryBlockEntity>> ENERGY_BATTERY =
            BLOCK_ENTITIES.register("energy_battery", () ->
                    BlockEntityType.Builder.of(EnergyBatteryBlockEntity::new, ModBlocks.ENERGY_BATTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProbeLauncherBlockEntity>> PROBE_LAUNCHER =
            BLOCK_ENTITIES.register("probe_launcher", () ->
                    BlockEntityType.Builder.of(ProbeLauncherBlockEntity::new, ModBlocks.PROBE_LAUNCHER.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
