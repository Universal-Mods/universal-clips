package com.universalmods.universal_clips.block;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.universalmods.universal_clips.block.entity.AutoClipperBlockEntity;
import com.universalmods.universal_clips.registry.ModBlockEntities;
import com.universalmods.universal_clips.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class AutoClipperBlock extends BaseEntityBlock {
    public static final MapCodec<AutoClipperBlock> CODEC = simpleCodec(AutoClipperBlock::new);

    public AutoClipperBlock(Properties properties) {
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
        return new AutoClipperBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.AUTO_CLIPPER.get(), AutoClipperBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(ModItems.WIRE_SPOOL.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AutoClipperBlockEntity be) {
            ItemStack remainder = be.getItemHandler().insertItem(AutoClipperBlockEntity.INPUT_SLOT, stack.copy(), false);
            if (remainder.getCount() != stack.getCount()) {
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, remainder);
                }
            }
            sendStatus(player, be);
        }

        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AutoClipperBlockEntity be) {
            ItemStack output = be.getItemHandler().getStackInSlot(AutoClipperBlockEntity.OUTPUT_SLOT);
            if (!output.isEmpty()) {
                ItemStack extracted = be.getItemHandler().extractItem(
                        AutoClipperBlockEntity.OUTPUT_SLOT, output.getCount(), false);
                if (!player.addItem(extracted)) {
                    Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, extracted);
                }
            }
            sendStatus(player, be);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof AutoClipperBlockEntity be) {
            be.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    private static void sendStatus(Player player, AutoClipperBlockEntity be) {
        player.displayClientMessage(
                Component.translatable("message.universal_clips.auto_clipper.status",
                        be.getWireCount(), be.getClipCount()), true);
    }
}
