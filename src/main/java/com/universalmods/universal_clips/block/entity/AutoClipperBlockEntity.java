package com.universalmods.universal_clips.block.entity;

import com.universalmods.universal_clips.registry.ModBlockEntities;
import com.universalmods.universal_clips.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class AutoClipperBlockEntity extends BlockEntity {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int TICKS_PER_SPOOL = 40;
    public static final int CLIPS_PER_SPOOL = 16;

    private int progress = 0;

    private final ItemStackHandler itemHandler = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT && stack.is(ModItems.WIRE_SPOOL.get());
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

    public AutoClipperBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.AUTO_CLIPPER.get(), pos, blockState);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public IItemHandler getAutomationHandler() {
        return automationHandler;
    }

    public int getWireCount() {
        return itemHandler.getStackInSlot(INPUT_SLOT).getCount();
    }

    public int getClipCount() {
        return itemHandler.getStackInSlot(OUTPUT_SLOT).getCount();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutoClipperBlockEntity be) {
        ItemStack input = be.itemHandler.getStackInSlot(INPUT_SLOT);
        ItemStack output = be.itemHandler.getStackInSlot(OUTPUT_SLOT);

        boolean hasInput = !input.isEmpty() && input.is(ModItems.WIRE_SPOOL.get());
        boolean canOutput = output.isEmpty()
                || (output.is(ModItems.PAPERCLIP.get()) && output.getCount() + CLIPS_PER_SPOOL <= output.getMaxStackSize());

        if (hasInput && canOutput) {
            be.progress++;
            if (be.progress >= TICKS_PER_SPOOL) {
                be.progress = 0;
                be.itemHandler.extractItem(INPUT_SLOT, 1, false);
                if (output.isEmpty()) {
                    be.itemHandler.setStackInSlot(OUTPUT_SLOT, new ItemStack(ModItems.PAPERCLIP.get(), CLIPS_PER_SPOOL));
                } else {
                    output.grow(CLIPS_PER_SPOOL);
                    be.itemHandler.setStackInSlot(OUTPUT_SLOT, output);
                }
                be.setChanged();
            }
        } else if (be.progress > 0) {
            be.progress = 0;
            be.setChanged();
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
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        progress = tag.getInt("Progress");
    }
}
