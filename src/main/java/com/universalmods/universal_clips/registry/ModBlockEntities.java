package com.universalmods.universal_clips.registry;

import com.universalmods.universal_clips.UniversalClips;
import com.universalmods.universal_clips.block.entity.AutoClipperBlockEntity;
import com.universalmods.universal_clips.block.entity.ClipMarketBlockEntity;
import com.universalmods.universal_clips.block.entity.ClipSimulatorBlockEntity;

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

    private ModBlockEntities() {
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
