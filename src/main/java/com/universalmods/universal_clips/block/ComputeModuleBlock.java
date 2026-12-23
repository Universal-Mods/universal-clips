package com.universalmods.universal_clips.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ComputeModuleBlock extends Block {
    private final String hintTranslationKey;

    public ComputeModuleBlock(Properties properties, String hintTranslationKey) {
        super(properties);
        this.hintTranslationKey = hintTranslationKey;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable(hintTranslationKey), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
