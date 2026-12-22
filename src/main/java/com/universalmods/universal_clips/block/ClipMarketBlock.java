package com.universalmods.universal_clips.block;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.universalmods.universal_clips.block.entity.ClipMarketBlockEntity;
import com.universalmods.universal_clips.registry.ModBlockEntities;
import com.universalmods.universal_clips.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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

public class ClipMarketBlock extends BaseEntityBlock {
    public static final MapCodec<ClipMarketBlock> CODEC = simpleCodec(ClipMarketBlock::new);

    public ClipMarketBlock(Properties properties) {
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
        return new ClipMarketBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.CLIP_MARKET.get(), ClipMarketBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(ModItems.PAPERCLIP.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ClipMarketBlockEntity be) {
            ItemStack remainder = be.getItemHandler().insertItem(ClipMarketBlockEntity.INPUT_SLOT, stack.copy(), false);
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
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ClipMarketBlockEntity be) {
            if (player.isShiftKeyDown()) {
                be.cyclePrice();
                player.displayClientMessage(
                        Component.translatable("message.universal_clips.clip_market.price_changed",
                                be.getFormattedPrice(), be.getDemandPercent(), be.getFePerClip()), true);
            } else {
                sendStatus(player, be);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ClipMarketBlockEntity be) {
            be.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    private static void sendStatus(Player player, ClipMarketBlockEntity be) {
        player.displayClientMessage(
                Component.translatable("message.universal_clips.clip_market.status",
                        be.getClipCount(),
                        be.getFormattedPrice(),
                        be.getDemandPercent(),
                        be.getEnergyStorage().getEnergyStored(),
                        be.getEnergyStorage().getMaxEnergyStored(),
                        be.getTotalClipsSold()),
                true);
    }
}
