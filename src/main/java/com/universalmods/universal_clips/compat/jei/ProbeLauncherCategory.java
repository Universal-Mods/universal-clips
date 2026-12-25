package com.universalmods.universal_clips.compat.jei;

import com.universalmods.universal_clips.UniversalClips;
import com.universalmods.universal_clips.registry.ModBlocks;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class ProbeLauncherCategory implements IRecipeCategory<ProbeLauncherRecipe> {
    public static final RecipeType<ProbeLauncherRecipe> RECIPE_TYPE =
            RecipeType.create(UniversalClips.MODID, "probe_launcher", ProbeLauncherRecipe.class);

    private final IDrawable icon;
    private final Component title;

    public ProbeLauncherCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.PROBE_LAUNCHER.get());
        this.title = Component.translatable("jei.universal_clips.probe_launcher");
    }

    @Override
    public RecipeType<ProbeLauncherRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 148;
    }

    @Override
    public int getHeight() {
        return 44;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ProbeLauncherRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 12, 14).addItemStack(recipe.probeInput());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 118, 14).addItemStack(recipe.clipOutput());
    }

    @Override
    public void draw(ProbeLauncherRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        String top = "Self-Replicating";
        String bottom = "Cosmic FE + Clips";
        guiGraphics.drawString(font, top, 74 - font.width(top) / 2, 10, 0xFF7E22CE, false);
        guiGraphics.drawString(font, "-->", 74 - font.width("-->") / 2, 20, 0xFF404040, false);
        guiGraphics.drawString(font, bottom, 74 - font.width(bottom) / 2, 30, 0xFFB8860B, false);
    }
}
