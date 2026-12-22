package com.universalmods.universal_clips.block.entity;

import com.universalmods.universal_clips.menu.ClipMarketMenu;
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
import net.neoforged.neoforge.items.ItemStackHandler;

public class ClipMarketBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int MAX_ENERGY = 100_000;
    public static final int MAX_EXTRACT = 2_000;
    private static final int[] PRICE_STEPS = {10, 25, 50, 75, 100};

    private int priceCents = 25;
    private long totalClipsSold = 0L;
    private int tickCounter = 0;
    private float saleProgress = 0.0F;

    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT && stack.is(ModItems.PAPERCLIP.get());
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
                case 2 -> priceCents;
                case 3 -> getDemandPercent();
                case 4 -> (int) Math.min(totalClipsSold, Integer.MAX_VALUE);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> energyStorage.setEnergy(value);
                case 2 -> priceCents = Math.max(10, value);
                case 4 -> totalClipsSold = Math.max(0, value);
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public ClipMarketBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.CLIP_MARKET.get(), pos, blockState);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.universal_clips.clip_market");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ClipMarketMenu(containerId, playerInventory, this, data);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public int getClipCount() {
        return itemHandler.getStackInSlot(INPUT_SLOT).getCount();
    }

    public int getPriceCents() {
        return priceCents;
    }

    public String getFormattedPrice() {
        return String.format("$%d.%02d", priceCents / 100, priceCents % 100);
    }

    public int getDemandPercent() {
        return Math.clamp(Math.round(800.0F / priceCents), 8, 160);
    }

    public int getFePerClip() {
        return priceCents * 10;
    }

    public long getTotalClipsSold() {
        return totalClipsSold;
    }

    public int cyclePrice() {
        int nextIndex = 0;
        for (int i = 0; i < PRICE_STEPS.length; i++) {
            if (PRICE_STEPS[i] == priceCents) {
                nextIndex = (i + 1) % PRICE_STEPS.length;
                break;
            }
        }
        priceCents = PRICE_STEPS[nextIndex];
        setChanged();
        return priceCents;
    }

    public int decreasePrice() {
        int idx = getPriceStepIndex();
        if (idx > 0) {
            priceCents = PRICE_STEPS[idx - 1];
            setChanged();
        }
        return priceCents;
    }

    public int increasePrice() {
        int idx = getPriceStepIndex();
        if (idx < PRICE_STEPS.length - 1) {
            priceCents = PRICE_STEPS[idx + 1];
            setChanged();
        }
        return priceCents;
    }

    private int getPriceStepIndex() {
        for (int i = 0; i < PRICE_STEPS.length; i++) {
            if (PRICE_STEPS[i] == priceCents) {
                return i;
            }
        }
        return 1;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ClipMarketBlockEntity be) {
        be.tickCounter++;
        if (be.tickCounter >= 20) {
            be.tickCounter = 0;
            be.processSales();
        }

        be.pushEnergy(level, pos);
    }

    private void processSales() {
        if (getClipCount() <= 0 || energyStorage.getEnergyStored() >= energyStorage.getMaxEnergyStored()) {
            if (saleProgress > 0.0F) {
                saleProgress = Math.min(saleProgress, 10.0F);
            }
            return;
        }

        float salesPerSecond = (float) (Math.pow(25.0 / priceCents, 1.15) * 2.0);
        saleProgress = Math.min(saleProgress + salesPerSecond, 10.0F);

        while (saleProgress >= 1.0F
                && getClipCount() > 0
                && energyStorage.getEnergyStored() < energyStorage.getMaxEnergyStored()) {
            saleProgress -= 1.0F;
            itemHandler.extractItem(INPUT_SLOT, 1, false);
            energyStorage.generateEnergy(getFePerClip());
            totalClipsSold++;
            setChanged();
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
        tag.putInt("PriceCents", priceCents);
        tag.putLong("TotalClipsSold", totalClipsSold);
        tag.putFloat("SaleProgress", saleProgress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        energyStorage.setEnergy(tag.getInt("Energy"));
        if (tag.contains("PriceCents")) {
            int loadedPrice = tag.getInt("PriceCents");
            priceCents = Math.max(10, loadedPrice);
        }
        totalClipsSold = tag.getLong("TotalClipsSold");
        saleProgress = tag.getFloat("SaleProgress");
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
