package com.universalmods.universal_clips.block.entity;

import com.universalmods.universal_clips.menu.ProbeLauncherMenu;
import com.universalmods.universal_clips.registry.ModBlockEntities;
import com.universalmods.universal_clips.registry.ModItems;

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
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ProbeLauncherBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int MAX_ENERGY = 10_000_000;
    public static final int MAX_EXTRACT = 50_000;
    public static final int MAX_PROBES = 1_000_000;
    public static final int MAX_UNIVERSE_PERMILLE = 10_000;
    public static final int CYCLE_TICKS = 40;

    private int activeProbes = 0;
    private int universePermille = 0;
    private int tickCounter = 0;
    private int lastFePerSec = 0;
    private int lastClipsPerCycle = 0;

    private final ItemStackHandler itemHandler = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT && stack.is(ModItems.VON_NEUMANN_PROBE.get());
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler automationHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return itemHandler.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return itemHandler.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != INPUT_SLOT) {
                return stack;
            }
            return itemHandler.insertItem(INPUT_SLOT, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != OUTPUT_SLOT) {
                return ItemStack.EMPTY;
            }
            return itemHandler.extractItem(OUTPUT_SLOT, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return itemHandler.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return itemHandler.isItemValid(slot, stack);
        }
    };

    private final GeneratorEnergyStorage energyStorage = new GeneratorEnergyStorage(MAX_ENERGY, MAX_EXTRACT);

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored();
                case 1 -> energyStorage.getMaxEnergyStored();
                case 2 -> activeProbes;
                case 3 -> universePermille;
                case 4 -> lastFePerSec;
                case 5 -> lastClipsPerCycle;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> energyStorage.setEnergy(value);
                case 2 -> activeProbes = Math.clamp(value, 0, MAX_PROBES);
                case 3 -> universePermille = Math.clamp(value, 0, MAX_UNIVERSE_PERMILLE);
                case 4 -> lastFePerSec = Math.max(0, value);
                case 5 -> lastClipsPerCycle = Math.max(0, value);
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public ProbeLauncherBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.PROBE_LAUNCHER.get(), pos, blockState);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.universal_clips.probe_launcher");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ProbeLauncherMenu(containerId, playerInventory, this, data);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public IItemHandler getAutomationHandler() {
        return automationHandler;
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ProbeLauncherBlockEntity be) {
        be.tickCounter++;

        if (be.tickCounter % 20 == 0) {
            be.tryLaunchProbe();
        }

        if (be.tickCounter >= CYCLE_TICKS) {
            be.tickCounter = 0;
            be.runProbeCycle();
        }

        be.pushEnergy(level, pos);
    }

    private void tryLaunchProbe() {
        ItemStack input = itemHandler.getStackInSlot(INPUT_SLOT);
        if (!input.isEmpty() && input.is(ModItems.VON_NEUMANN_PROBE.get()) && activeProbes < MAX_PROBES) {
            itemHandler.extractItem(INPUT_SLOT, 1, false);
            activeProbes = Math.min(MAX_PROBES, activeProbes + 1);
            setChanged();
        }
    }

    private void runProbeCycle() {
        if (activeProbes <= 0) {
            lastFePerSec = 0;
            lastClipsPerCycle = 0;
            return;
        }

        int growth = Math.max(1, activeProbes / 20);
        activeProbes = Math.min(MAX_PROBES, activeProbes + growth);

        int exploreGain = Math.max(1, activeProbes / 100);
        universePermille = Math.min(MAX_UNIVERSE_PERMILLE, universePermille + exploreGain);

        int feGain = (int) Math.min(200_000L, (long) activeProbes * 50L);
        energyStorage.generateEnergy(feGain);
        lastFePerSec = feGain / 2;

        int clips = Math.min(64, Math.max(1, activeProbes / 10));
        lastClipsPerCycle = clips;
        ItemStack output = itemHandler.getStackInSlot(OUTPUT_SLOT);
        if (output.isEmpty()) {
            itemHandler.setStackInSlot(OUTPUT_SLOT, new ItemStack(ModItems.PAPERCLIP.get(), clips));
        } else if (output.is(ModItems.PAPERCLIP.get()) && output.getCount() < output.getMaxStackSize()) {
            int add = Math.min(clips, output.getMaxStackSize() - output.getCount());
            output.grow(add);
            itemHandler.setStackInSlot(OUTPUT_SLOT, output);
        }

        setChanged();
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
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            ItemStack stack = itemHandler.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", itemHandler.serializeNBT(registries));
        tag.putInt("Energy", energyStorage.getEnergyStored());
        tag.putInt("ActiveProbes", activeProbes);
        tag.putInt("UniversePermille", universePermille);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        energyStorage.setEnergy(tag.getInt("Energy"));
        activeProbes = Math.clamp(tag.getInt("ActiveProbes"), 0, MAX_PROBES);
        universePermille = Math.clamp(tag.getInt("UniversePermille"), 0, MAX_UNIVERSE_PERMILLE);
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
