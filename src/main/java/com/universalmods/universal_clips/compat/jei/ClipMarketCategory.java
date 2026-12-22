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

public class ClipMarketCategory implements IRecipeCategory<ClipMarketRecipe> {
    public static final RecipeType<ClipMarketRecipe> RECIPE_TYPE =
            RecipeType.create(UniversalClips.MODID, "clip_market", ClipMarketRecipe.class);

    private final IDrawable icon;
    private final Component title;

    public ClipMarketCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.CLIP_MARKET.get());
        this.title = Component.translatable("jei.universal_clips.clip_market");
    }

    @Override
    public RecipeType<ClipMarketRecipe> getRecipeType() {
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
        return 140;
    }

    @Override
    public int getHeight() {
        return 44;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ClipMarketRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 12, 14).addItemStack(recipe.input());
    }

    @Override
    public void draw(ClipMarketRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        guiGraphics.drawString(font, "-->", 36, 18, 0xFF404040, false);
        guiGraphics.drawString(font, recipe.minFe() + " - " + recipe.maxFe() + " FE / clip", 58, 12, 0xFFB8860B, false);
        guiGraphics.drawString(font, "$0.10 - $1.00", 58, 24, 0xFF505050, false);
    }
}
