package com.universalmods.universal_clips.compat.jei;

import java.util.List;

import net.minecraft.world.item.ItemStack;

public record ClipSimulatorRecipe(List<ItemStack> sampleMatter, int opsCost, int baseFe) {
}
