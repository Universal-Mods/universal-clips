package com.universalmods.universal_clips.registry;

import com.universalmods.universal_clips.UniversalClips;
import com.universalmods.universal_clips.block.AutoClipperBlock;
import com.universalmods.universal_clips.block.ClipMarketBlock;
import com.universalmods.universal_clips.block.ClipPressBlock;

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

    private ModBlocks() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
