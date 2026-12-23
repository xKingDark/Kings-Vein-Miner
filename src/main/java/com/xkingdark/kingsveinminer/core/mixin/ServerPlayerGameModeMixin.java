package com.xkingdark.kingsveinminer.core.mixin;

import com.xkingdark.kingsveinminer.Main;
import com.xkingdark.kingsveinminer.items.Enchantments;
import com.xkingdark.kingsveinminer.items.VeinMiner;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {
    @Final
    @Shadow
    protected ServerPlayer player;

    @Shadow
    protected ServerLevel level;

    @Inject(
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;destroy(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"
        ),
        method = "destroyBlock"
    )
    private void onBlockBroken(
        BlockPos pos,
        CallbackInfoReturnable<Boolean> cir,
        @Local(name = "blockEntity") BlockEntity blockEntity,
        @Local(name = "adjustedState") BlockState adjustedState
    ) {
        ItemStack mainhand = this.player.getMainHandItem();
        if (this.player.isCrouching()) {
            return;
        }

        List<BlockPos> visitedBlocks = new ArrayList<>();

        // Vein Miner
        if (Enchantments.hasEnchantment(this.level, mainhand, Enchantments.VEIN_MINER) && adjustedState.is(BlockTags.ORES)) {
            VeinMiner.apply(
                visitedBlocks,
                this.level, this.player, mainhand,
                blockEntity, adjustedState, pos
            );
        }
        // Tree Capitator
        else if (Enchantments.hasEnchantment(this.level, mainhand, Enchantments.TREE_CAPITATOR) && adjustedState.is(BlockTags.LOGS)) {
            VeinMiner.apply(
                visitedBlocks,
                this.level, this.player, mainhand,
                blockEntity, adjustedState, pos
            );
        }

        mainhand.hurtWithoutBreaking(visitedBlocks.size(), this.player);
    }
}