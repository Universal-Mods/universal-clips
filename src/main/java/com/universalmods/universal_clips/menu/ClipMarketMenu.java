package com.universalmods.universal_clips.menu;

import com.universalmods.universal_clips.block.entity.ClipMarketBlockEntity;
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

public class ClipMarketMenu extends AbstractContainerMenu {
    public static final int BUTTON_DECREASE_PRICE = 0;
    public static final int BUTTON_INCREASE_PRICE = 1;

    private static final int MACHINE_SLOT_COUNT = 1;
    private static final int PLAYER_INV_START = MACHINE_SLOT_COUNT;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int HOTBAR_START = PLAYER_INV_END;
    private static final int HOTBAR_END = HOTBAR_START + 9;

    public final ClipMarketBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ClipMarketMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                (ClipMarketBlockEntity) inv.player.level().getBlockEntity(extraData.readBlockPos()),
                new SimpleContainerData(5));
    }

    public ClipMarketMenu(int containerId, Inventory inv, ClipMarketBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.CLIP_MARKET.get(), containerId);
        checkContainerDataCount(data, 5);
        this.blockEntity = blockEntity;
        this.level = inv.player.level();
        this.data = data;

        this.addSlot(new SlotItemHandler(blockEntity.getItemHandler(), ClipMarketBlockEntity.INPUT_SLOT, 26, 35));

        addPlayerInventory(inv);
        addPlayerHotbar(inv);
        addDataSlots(data);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == BUTTON_DECREASE_PRICE) {
            blockEntity.decreasePrice();
            return true;
        }
        if (id == BUTTON_INCREASE_PRICE) {
            blockEntity.increasePrice();
            return true;
        }
        return false;
    }

    public int getEnergy() {
        return data.get(0);
    }

    public int getMaxEnergy() {
        return data.get(1);
    }

    public int getPriceCents() {
        return data.get(2);
    }

    public String getFormattedPrice() {
        int cents = getPriceCents();
        return String.format("$%d.%02d", cents / 100, cents % 100);
    }

    public int getDemandPercent() {
        return data.get(3);
    }

    public int getFePerClip() {
        return getPriceCents() * 10;
    }

    public int getTotalClipsSold() {
        return data.get(4);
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
            if (sourceStack.is(ModItems.PAPERCLIP.get())) {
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
                ModBlocks.CLIP_MARKET.get());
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
