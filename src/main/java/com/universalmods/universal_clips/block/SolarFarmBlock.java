package com.universalmods.universal_clips.block;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.universalmods.universal_clips.block.entity.SolarFarmBlockEntity;
import com.universalmods.universal_clips.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SolarFarmBlock extends BaseEntityBlock {
    public static final MapCodec<SolarFarmBlock> CODEC = simpleCodec(SolarFarmBlock::new);

    public SolarFarmBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SolarFarmBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.SOLAR_FARM.get(), SolarFarmBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SolarFarmBlockEntity be) {
            player.displayClientMessage(
                    Component.translatable("message.universal_clips.solar_farm.status",
                            be.getLastGeneration(),
                            be.getEnergyStorage().getEnergyStored(),
                            be.getEnergyStorage().getMaxEnergyStored()),
                    true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
