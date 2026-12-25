package com.universalmods.universal_clips.compat.jei;

import java.util.List;

import com.universalmods.universal_clips.UniversalClips;
import com.universalmods.universal_clips.block.entity.AutoClipperBlockEntity;
import com.universalmods.universal_clips.block.entity.ClipSimulatorBlockEntity;
import com.universalmods.universal_clips.client.screen.AutoClipperScreen;
import com.universalmods.universal_clips.client.screen.ClipMarketScreen;
import com.universalmods.universal_clips.client.screen.ClipSimulatorScreen;
import com.universalmods.universal_clips.client.screen.ProbeLauncherScreen;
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
import net.minecraft.world.item.Items;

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
                new ClipMarketCategory(registration.getJeiHelpers().getGuiHelper()),
                new ClipSimulatorCategory(registration.getJeiHelpers().getGuiHelper()),
                new ProbeLauncherCategory(registration.getJeiHelpers().getGuiHelper()));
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

        registration.addRecipes(
                ClipSimulatorCategory.RECIPE_TYPE,
                List.of(new ClipSimulatorRecipe(
                        List.of(
                                new ItemStack(Items.COBBLESTONE),
                                new ItemStack(Items.DIRT),
                                new ItemStack(Items.STONE),
                                new ItemStack(ModItems.PAPERCLIP.get())),
                        ClipSimulatorBlockEntity.OPS_COST_PER_MATTER,
                        ClipSimulatorBlockEntity.BASE_FE_PER_MATTER)));

        registration.addRecipes(
                ProbeLauncherCategory.RECIPE_TYPE,
                List.of(new ProbeLauncherRecipe(
                        new ItemStack(ModItems.VON_NEUMANN_PROBE.get()),
                        new ItemStack(ModItems.PAPERCLIP.get(), 64))));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CLIP_PRESS.get()), ClipProductionCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.AUTO_CLIPPER.get()), ClipProductionCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CLIP_MARKET.get()), ClipMarketCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CLIP_SIMULATOR.get()), ClipSimulatorCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.PROCESSOR_CORE.get()), ClipSimulatorCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MEMORY_BANK.get()), ClipSimulatorCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.PROBE_LAUNCHER.get()), ProbeLauncherCategory.RECIPE_TYPE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(AutoClipperScreen.class, 78, 34, 32, 18, ClipProductionCategory.RECIPE_TYPE);
        registration.addRecipeClickArea(ClipMarketScreen.class, 54, 18, 78, 30, ClipMarketCategory.RECIPE_TYPE);
        registration.addRecipeClickArea(ClipSimulatorScreen.class, 54, 18, 78, 24, ClipSimulatorCategory.RECIPE_TYPE);
        registration.addRecipeClickArea(ProbeLauncherScreen.class, 48, 18, 68, 30, ProbeLauncherCategory.RECIPE_TYPE);
    }
}
