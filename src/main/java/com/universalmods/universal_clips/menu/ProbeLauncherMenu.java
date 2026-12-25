package com.universalmods.universal_clips.menu;

import com.universalmods.universal_clips.block.entity.ProbeLauncherBlockEntity;
import com.universalmods.universal_clips.registry.ModBlocks;
import com.universalmods.universal_clips.registry.ModItems;
import com.universalmods.universal_clips.registry.ModMenuTypes;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.SlotItemHandler;

public class ProbeLauncherMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOT_COUNT = 2;
    private static final int PLAYER_INV_START = MACHINE_SLOT_COUNT;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int HOTBAR_START = PLAYER_INV_END;
    private static final int HOTBAR_END = HOTBAR_START + 9;

    public final ProbeLauncherBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ProbeLauncherMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                (ProbeLauncherBlockEntity) inv.player.level().getBlockEntity(extraData.readBlockPos()),
                new SimpleContainerData(6));
    }

    public ProbeLauncherMenu(int containerId, Inventory inv, ProbeLauncherBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.PROBE_LAUNCHER.get(), containerId);
        checkContainerDataCount(data, 6);
        this.blockEntity = blockEntity;
        this.level = inv.player.level();
        this.data = data;

        this.addSlot(new SlotItemHandler(blockEntity.getItemHandler(), ProbeLauncherBlockEntity.INPUT_SLOT, 26, 35));
        this.addSlot(new SlotItemHandler(blockEntity.getItemHandler(), ProbeLauncherBlockEntity.OUTPUT_SLOT, 122, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        addPlayerInventory(inv);
        addPlayerHotbar(inv);
        addDataSlots(data);
    }

    public int getEnergy() {
        return data.get(0);
    }

    public int getMaxEnergy() {
        return data.get(1);
    }

    public int getActiveProbes() {
        return data.get(2);
    }

    public int getUniversePermille() {
        return data.get(3);
    }

    public String getFormattedUniverse() {
        int pm = getUniversePermille();
        return String.format("%d.%02d%%", pm / 100, pm % 100);
    }

    public int getFePerSec() {
        return data.get(4);
    }

    public int getScaledUniverse(int barWidth) {
        int pm = getUniversePermille();
        if (pm <= 0) {
            return 0;
        }
        return Math.min(barWidth, (int) ((long) pm * barWidth / ProbeLauncherBlockEntity.MAX_UNIVERSE_PERMILLE));
    }

    public int getScaledEnergy(int barHeight) {
        int energy = getEnergy();
        int maxEnergy = getMaxEnergy();
        if (maxEnergy <= 0 || energy <= 0) {
            return 0;
        }
        return Math.min(barHeight, (int) ((long) energy * barHeight / maxEnergy));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (!sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();

        if (index < MACHINE_SLOT_COUNT) {
            if (!this.moveItemStackTo(sourceStack, PLAYER_INV_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (sourceStack.is(ModItems.VON_NEUMANN_PROBE.get())) {
                if (!this.moveItemStackTo(sourceStack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < PLAYER_INV_END) {
                if (!this.moveItemStackTo(sourceStack, HOTBAR_START, HOTBAR_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(sourceStack, PLAYER_INV_START, PLAYER_INV_END, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }

        sourceSlot.onTake(player, sourceStack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(
                ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player,
                ModBlocks.PROBE_LAUNCHER.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }
}
