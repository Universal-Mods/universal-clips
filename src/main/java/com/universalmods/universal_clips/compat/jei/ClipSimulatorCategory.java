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

public class ClipSimulatorCategory implements IRecipeCategory<ClipSimulatorRecipe> {
    public static final RecipeType<ClipSimulatorRecipe> RECIPE_TYPE =
            RecipeType.create(UniversalClips.MODID, "clip_simulator", ClipSimulatorRecipe.class);

    private final IDrawable icon;
    private final Component title;

    public ClipSimulatorCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.CLIP_SIMULATOR.get());
        this.title = Component.translatable("jei.universal_clips.clip_simulator");
    }

    @Override
    public RecipeType<ClipSimulatorRecipe> getRecipeType() {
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
    public void setRecipe(IRecipeLayoutBuilder builder, ClipSimulatorRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 12, 14).addItemStacks(recipe.sampleMatter());
    }

    @Override
    public void draw(ClipSimulatorRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        guiGraphics.drawString(font, "-->", 36, 18, 0xFF404040, false);
        guiGraphics.drawString(font, recipe.baseFe() + "+ FE / matter", 58, 12, 0xFFB8860B, false);
        guiGraphics.drawString(font, recipe.opsCost() + " Ops (x Memory)", 58, 24, 0xFF2B6CB0, false);
    }
}
