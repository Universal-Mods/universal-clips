package com.universalmods.universal_clips.registry;

import com.universalmods.universal_clips.UniversalClips;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(UniversalClips.MODID);

    public static final DeferredItem<Item> PAPERCLIP =
            ITEMS.registerSimpleItem("paperclip", new Item.Properties());

    public static final DeferredItem<Item> WIRE_SPOOL =
            ITEMS.registerSimpleItem("wire_spool", new Item.Properties());

    public static final DeferredItem<Item> VON_NEUMANN_PROBE =
            ITEMS.registerSimpleItem("von_neumann_probe", new Item.Properties());

    public static final DeferredItem<BlockItem> CLIP_PRESS_ITEM =
            ITEMS.registerSimpleBlockItem("clip_press", ModBlocks.CLIP_PRESS);

    public static final DeferredItem<BlockItem> AUTO_CLIPPER_ITEM =
            ITEMS.registerSimpleBlockItem("auto_clipper", ModBlocks.AUTO_CLIPPER);

    public static final DeferredItem<BlockItem> CLIP_MARKET_ITEM =
            ITEMS.registerSimpleBlockItem("clip_market", ModBlocks.CLIP_MARKET);

    public static final DeferredItem<BlockItem> PROCESSOR_CORE_ITEM =
            ITEMS.registerSimpleBlockItem("processor_core", ModBlocks.PROCESSOR_CORE);

    public static final DeferredItem<BlockItem> MEMORY_BANK_ITEM =
            ITEMS.registerSimpleBlockItem("memory_bank", ModBlocks.MEMORY_BANK);

    public static final DeferredItem<BlockItem> CLIP_SIMULATOR_ITEM =
            ITEMS.registerSimpleBlockItem("clip_simulator", ModBlocks.CLIP_SIMULATOR);

    public static final DeferredItem<BlockItem> SOLAR_FARM_ITEM =
            ITEMS.registerSimpleBlockItem("solar_farm", ModBlocks.SOLAR_FARM);

    public static final DeferredItem<BlockItem> ENERGY_BATTERY_ITEM =
            ITEMS.registerSimpleBlockItem("energy_battery", ModBlocks.ENERGY_BATTERY);

    public static final DeferredItem<BlockItem> PROBE_LAUNCHER_ITEM =
            ITEMS.registerSimpleBlockItem("probe_launcher", ModBlocks.PROBE_LAUNCHER);

    private ModItems() {
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
