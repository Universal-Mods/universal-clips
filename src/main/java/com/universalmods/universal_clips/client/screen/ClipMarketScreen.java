package com.universalmods.universal_clips.client.screen;

import com.universalmods.universal_clips.menu.ClipMarketMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ClipMarketScreen extends AbstractContainerScreen<ClipMarketMenu> {
    private static final int COLOR_BG = 0xFF2D333B;
    private static final int COLOR_BORDER_LIGHT = 0xFF6E7681;
    private static final int COLOR_BORDER_DARK = 0xFF161B22;
    private static final int COLOR_SLOT = 0xFF1F242C;
    private static final int COLOR_ENERGY_BG = 0xFF161B22;
    private static final int COLOR_ENERGY_FILL = 0xFFF6C63E;

    public ClipMarketScreen(ClipMarketMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.literal("-"), button -> sendButton(ClipMarketMenu.BUTTON_DECREASE_PRICE))
                .bounds(this.leftPos + 54, this.topPos + 50, 18, 16)
                .build());
        this.addRenderableWidget(Button.builder(Component.literal("+"), button -> sendButton(ClipMarketMenu.BUTTON_INCREASE_PRICE))
                .bounds(this.leftPos + 114, this.topPos + 50, 18, 16)
                .build());
    }

    private void sendButton(int buttonId) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Main panel
        guiGraphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, COLOR_BG);
        guiGraphics.fill(x, y, x + this.imageWidth, y + 1, COLOR_BORDER_LIGHT);
        guiGraphics.fill(x, y, x + 1, y + this.imageHeight, COLOR_BORDER_LIGHT);
        guiGraphics.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, COLOR_BORDER_DARK);
        guiGraphics.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, COLOR_BORDER_DARK);

        // Input clip slot
        drawSlot(guiGraphics, x + 25, y + 34);

        // Energy bar
        int barX = x + 148;
        int barY = y + 18;
        int barW = 16;
        int barH = 52;
        guiGraphics.fill(barX, barY, barX + barW, barY + barH, COLOR_ENERGY_BG);
        int fill = this.menu.getScaledEnergy(barH - 2);
        if (fill > 0) {
            guiGraphics.fill(barX + 1, barY + barH - 1 - fill, barX + barW - 1, barY + barH - 1, COLOR_ENERGY_FILL);
        }

        // Player inventory slots
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlot(guiGraphics, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        // Hotbar slots
        for (int col = 0; col < 9; col++) {
            drawSlot(guiGraphics, x + 7 + col * 18, y + 141);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFE6EDF3, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFB1BAC4, false);

        guiGraphics.drawString(this.font,
                Component.translatable("gui.universal_clips.demand", this.menu.getDemandPercent()),
                54, 20, 0xFF7EE787, false);
        guiGraphics.drawString(this.font,
                Component.translatable("gui.universal_clips.fe_per_clip", this.menu.getFePerClip()),
                54, 30, 0xFFF6C63E, false);
        guiGraphics.drawString(this.font,
                Component.translatable("gui.universal_clips.sold", this.menu.getTotalClipsSold()),
                54, 40, 0xFFB1BAC4, false);

        String price = this.menu.getFormattedPrice();
        int priceWidth = this.font.width(price);
        guiGraphics.drawString(this.font, price, 93 - priceWidth / 2, 54, 0xFFE6EDF3, false);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        if (isHovering(148, 18, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(this.font,
                    Component.translatable("gui.universal_clips.energy",
                            this.menu.getEnergy(), this.menu.getMaxEnergy()),
                    mouseX, mouseY);
        }
    }

    private static void drawSlot(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x, y, x + 18, y + 18, COLOR_BORDER_DARK);
        guiGraphics.fill(x + 1, y + 1, x + 18, y + 18, COLOR_BORDER_LIGHT);
        guiGraphics.fill(x + 1, y + 1, x + 17, y + 17, COLOR_SLOT);
    }
}
