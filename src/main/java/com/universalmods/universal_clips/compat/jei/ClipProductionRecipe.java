package com.universalmods.universal_clips.compat.jei;

import net.minecraft.world.item.ItemStack;

public record ClipProductionRecipe(ItemStack input, ItemStack output, int ticks) {
}
