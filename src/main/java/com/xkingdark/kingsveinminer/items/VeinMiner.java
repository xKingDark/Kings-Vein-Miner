package com.xkingdark.kingsveinminer.items;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class VeinMiner {
    private static List<BlockPos> getShape(BlockPos pos) {
        return List.of(
            pos.above(), pos.below(),

            pos.north(), pos.south(),
            pos.east(), pos.west()
        );
    }

    public static void apply(
        List<BlockPos> visitedBlocks,
        ServerLevel level, ServerPlayer player,
        ItemStack itemStack,
        BlockEntity blockEntity, BlockState mainState,
        BlockPos pos
    ) {
        List<BlockPos> blocks = VeinMiner.getShape(pos);

        for (BlockPos blockPos : blocks) {
            if (visitedBlocks.size() >= 128 || itemStack.getDamageValue() + visitedBlocks.size() == itemStack.getMaxDamage()) {
                break;
            }

            if (visitedBlocks.contains(blockPos)) {
                continue;
            }

            BlockState blockState = level.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (!block.equals(mainState.getBlock()) || !itemStack.isCorrectToolForDrops(blockState)) {
                continue;
            }

            visitedBlocks.add(blockPos);

            block.playerDestroy(level, player, blockPos, blockState, blockEntity, itemStack);
            level.setBlockAndUpdate(blockPos, Blocks.AIR.defaultBlockState());
            block.playerWillDestroy(level, blockPos, blockState, player);

            VeinMiner.apply(
                visitedBlocks,
                level, player, itemStack,
                blockEntity, mainState, blockPos
            );
        }
    }
}
