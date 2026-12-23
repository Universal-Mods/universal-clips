package com.universalmods.universal_clips.block.entity;

import com.universalmods.universal_clips.menu.ClipSimulatorMenu;
import com.universalmods.universal_clips.registry.ModBlockEntities;
import com.universalmods.universal_clips.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ClipSimulatorBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int MAX_ENERGY = 1_000_000;
    public static final int MAX_EXTRACT = 10_000;
    public static final int OPS_PER_PROCESSOR_PER_SEC = 10;
    public static final int OPS_PER_MEMORY_BANK = 1_000;
    public static final int OPS_COST_PER_MATTER = 100;
    public static final int BASE_FE_PER_MATTER = 2_000;

    private int ops = 0;
    private int processors = 1;
    private int memoryBanks = 1;
    private long totalMatterConsumed = 0L;
    private int tickCounter = 0;

    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT && !stack.isEmpty();
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final GeneratorEnergyStorage energyStorage = new GeneratorEnergyStorage(MAX_ENERGY, MAX_EXTRACT);

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored();
                case 1 -> energyStorage.getMaxEnergyStored();
                case 2 -> ops;
                case 3 -> getMaxOps();
                case 4 -> processors;
                case 5 -> memoryBanks;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> energyStorage.setEnergy(value);
                case 2 -> ops = Math.max(0, value);
                case 4 -> processors = Math.max(1, value);
                case 5 -> memoryBanks = Math.max(1, value);
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public ClipSimulatorBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.CLIP_SIMULATOR.get(), pos, blockState);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.universal_clips.clip_simulator");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ClipSimulatorMenu(containerId, playerInventory, this, data);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public int getMaxOps() {
        return memoryBanks * OPS_PER_MEMORY_BANK;
    }

    public int getFePerMatter() {
        return BASE_FE_PER_MATTER * memoryBanks;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ClipSimulatorBlockEntity be) {
        be.tickCounter++;
        if (be.tickCounter >= 20) {
            be.tickCounter = 0;
            be.scanCluster(level, pos);
            be.generateOpsAndSimulate();
            be.setChanged();
        }

        be.pushEnergy(level, pos);
    }

    private void scanCluster(Level level, BlockPos pos) {
        int foundProcessors = 0;
        int foundMemoryBanks = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    BlockState neighbor = level.getBlockState(cursor);
                    if (neighbor.is(ModBlocks.PROCESSOR_CORE.get())) {
                        foundProcessors++;
                    } else if (neighbor.is(ModBlocks.MEMORY_BANK.get())) {
                        foundMemoryBanks++;
                    }
                }
            }
        }

        processors = 1 + foundProcessors;
        memoryBanks = 1 + foundMemoryBanks;
    }

    private void generateOpsAndSimulate() {
        int maxOps = getMaxOps();
        ops = Math.min(maxOps, ops + processors * OPS_PER_PROCESSOR_PER_SEC);

        ItemStack input = itemHandler.getStackInSlot(INPUT_SLOT);
        int fePerMatter = getFePerMatter();
        int headroom = energyStorage.getMaxEnergyStored() - energyStorage.getEnergyStored();

        if (ops < OPS_COST_PER_MATTER || input.isEmpty() || headroom <= 0) {
            return;
        }

        int maxByOps = ops / OPS_COST_PER_MATTER;
        int maxByEnergy = Math.max(0, (headroom + fePerMatter - 1) / fePerMatter);
        int cycles = Math.min(processors, Math.min(maxByOps, Math.min(input.getCount(), maxByEnergy)));

        if (cycles > 0) {
            itemHandler.extractItem(INPUT_SLOT, cycles, false);
            ops -= cycles * OPS_COST_PER_MATTER;
            energyStorage.generateEnergy(cycles * fePerMatter);
            totalMatterConsumed += cycles;
        }
    }

    private void pushEnergy(Level level, BlockPos pos) {
        if (energyStorage.getEnergyStored() <= 0) {
            return;
        }

        for (Direction direction : Direction.values()) {
            int available = Math.min(energyStorage.getEnergyStored(), MAX_EXTRACT);
            if (available <= 0) {
                break;
            }

            IEnergyStorage target = level.getCapability(
                    Capabilities.EnergyStorage.BLOCK, pos.relative(direction), direction.getOpposite());
            if (target != null && target.canReceive()) {
                int accepted = target.receiveEnergy(available, false);
                if (accepted > 0) {
                    energyStorage.extractEnergy(accepted, false);
                }
            }
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        ItemStack stack = itemHandler.getStackInSlot(INPUT_SLOT);
        if (!stack.isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", itemHandler.serializeNBT(registries));
        tag.putInt("Energy", energyStorage.getEnergyStored());
        tag.putInt("Ops", ops);
        tag.putLong("TotalMatterConsumed", totalMatterConsumed);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        energyStorage.setEnergy(tag.getInt("Energy"));
        ops = Math.max(0, tag.getInt("Ops"));
        totalMatterConsumed = Math.max(0L, tag.getLong("TotalMatterConsumed"));
    }

    private class GeneratorEnergyStorage extends EnergyStorage {
        GeneratorEnergyStorage(int capacity, int maxExtract) {
            super(capacity, 0, maxExtract);
        }

        int generateEnergy(int amount) {
            int added = Math.min(capacity - energy, Math.max(0, amount));
            if (added > 0) {
                energy += added;
                setChanged();
            }
            return added;
        }

        void setEnergy(int value) {
            energy = Math.clamp(value, 0, capacity);
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            int extracted = super.extractEnergy(toExtract, simulate);
            if (!simulate && extracted > 0) {
                setChanged();
            }
            return extracted;
        }
    }
}
