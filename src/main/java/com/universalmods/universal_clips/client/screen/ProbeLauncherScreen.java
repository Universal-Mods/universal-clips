package com.universalmods.universal_clips.client.screen;

import com.universalmods.universal_clips.menu.ProbeLauncherMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ProbeLauncherScreen extends AbstractContainerScreen<ProbeLauncherMenu> {
    private static final int COLOR_BG = 0xFF2D333B;
    private static final int COLOR_BORDER_LIGHT = 0xFF6E7681;
    private static final int COLOR_BORDER_DARK = 0xFF161B22;
    private static final int COLOR_SLOT = 0xFF1F242C;
    private static final int COLOR_BAR_BG = 0xFF161B22;
    private static final int COLOR_UNIVERSE_FILL = 0xFFC084FC;
    private static final int COLOR_ENERGY_FILL = 0xFFF6C63E;

    public ProbeLauncherScreen(ProbeLauncherMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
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

        // Input probe slot & output paperclip slot
        drawSlot(guiGraphics, x + 25, y + 34);
        drawSlot(guiGraphics, x + 121, y + 34);

        // Universe exploration horizontal bar
        int uniX = x + 48;
        int uniY = y + 52;
        int uniW = 68;
        int uniH = 10;
        guiGraphics.fill(uniX, uniY, uniX + uniW, uniY + uniH, COLOR_BAR_BG);
        int uniFill = this.menu.getScaledUniverse(uniW - 2);
        if (uniFill > 0) {
            guiGraphics.fill(uniX + 1, uniY + 1, uniX + 1 + uniFill, uniY + uniH - 1, COLOR_UNIVERSE_FILL);
        }

        // Energy vertical bar
        int barX = x + 148;
        int barY = y + 18;
        int barW = 16;
        int barH = 52;
        guiGraphics.fill(barX, barY, barX + barW, barY + barH, COLOR_BAR_BG);
        int energyFill = this.menu.getScaledEnergy(barH - 2);
        if (energyFill > 0) {
            guiGraphics.fill(barX + 1, barY + barH - 1 - energyFill, barX + barW - 1, barY + barH - 1, COLOR_ENERGY_FILL);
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
                Component.translatable("gui.universal_clips.probes", this.menu.getActiveProbes()),
                48, 20, 0xFFC084FC, false);
        guiGraphics.drawString(this.font,
                Component.translatable("gui.universal_clips.universe", this.menu.getFormattedUniverse()),
                48, 30, 0xFFE6EDF3, false);
        guiGraphics.drawString(this.font,
                Component.translatable("gui.universal_clips.fe_per_sec", this.menu.getFePerSec()),
                48, 40, 0xFFF6C63E, false);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        if (isHovering(48, 52, 68, 10, mouseX, mouseY)) {
            guiGraphics.renderTooltip(this.font,
                    Component.translatable("gui.universal_clips.universe", this.menu.getFormattedUniverse()),
                    mouseX, mouseY);
        } else if (isHovering(148, 18, 16, 52, mouseX, mouseY)) {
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
