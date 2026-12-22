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

public class ClipProductionCategory implements IRecipeCategory<ClipProductionRecipe> {
    public static final RecipeType<ClipProductionRecipe> RECIPE_TYPE =
            RecipeType.create(UniversalClips.MODID, "clip_production", ClipProductionRecipe.class);

    private final IDrawable icon;
    private final Component title;

    public ClipProductionCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.AUTO_CLIPPER.get());
        this.title = Component.translatable("jei.universal_clips.clip_production");
    }

    @Override
    public RecipeType<ClipProductionRecipe> getRecipeType() {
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
        return 120;
    }

    @Override
    public int getHeight() {
        return 44;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ClipProductionRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 14, 14).addItemStack(recipe.input());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 88, 14).addItemStack(recipe.output());
    }

    @Override
    public void draw(ClipProductionRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        guiGraphics.drawString(font, "-->", 48, 18, 0xFF404040, false);

        String timeText = String.format("%.1fs (%dt)", recipe.ticks() / 20.0, recipe.ticks());
        int textWidth = font.width(timeText);
        guiGraphics.drawString(font, timeText, 60 - textWidth / 2, 32, 0xFF606060, false);
    }
}
