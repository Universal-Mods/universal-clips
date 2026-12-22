package com.universalmods.universal_clips.compat.jei;

import java.util.List;

import com.universalmods.universal_clips.UniversalClips;
import com.universalmods.universal_clips.block.entity.AutoClipperBlockEntity;
import com.universalmods.universal_clips.client.screen.AutoClipperScreen;
import com.universalmods.universal_clips.client.screen.ClipMarketScreen;
import com.universalmods.universal_clips.registry.ModBlocks;
import com.universalmods.universal_clips.registry.ModItems;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class UniversalClipsJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID =
            ResourceLocation.fromNamespaceAndPath(UniversalClips.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new ClipProductionCategory(registration.getJeiHelpers().getGuiHelper()),
                new ClipMarketCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(
                ClipProductionCategory.RECIPE_TYPE,
                List.of(new ClipProductionRecipe(
                        new ItemStack(ModItems.WIRE_SPOOL.get()),
                        new ItemStack(ModItems.PAPERCLIP.get(), AutoClipperBlockEntity.CLIPS_PER_SPOOL),
                        AutoClipperBlockEntity.TICKS_PER_SPOOL)));

        registration.addRecipes(
                ClipMarketCategory.RECIPE_TYPE,
                List.of(new ClipMarketRecipe(
                        new ItemStack(ModItems.PAPERCLIP.get()),
                        100,
                        1000)));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CLIP_PRESS.get()), ClipProductionCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.AUTO_CLIPPER.get()), ClipProductionCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CLIP_MARKET.get()), ClipMarketCategory.RECIPE_TYPE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(AutoClipperScreen.class, 78, 34, 32, 18, ClipProductionCategory.RECIPE_TYPE);
        registration.addRecipeClickArea(ClipMarketScreen.class, 54, 18, 78, 30, ClipMarketCategory.RECIPE_TYPE);
    }
}
