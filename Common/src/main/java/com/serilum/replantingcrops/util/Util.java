package com.serilum.replantingcrops.util;

import com.serilum.collective.functions.TaskFunctions;
import com.serilum.collective.services.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.List;

public class Util {
	public static InteractionHand getReplantingToolHand(Player player, Block block) {
		if (isReplantingTool(player.getMainHandItem(), block)) {
			return InteractionHand.MAIN_HAND;
		}
		if (isReplantingTool(player.getOffhandItem(), block)) {
			return InteractionHand.OFF_HAND;
		}

		return null;
	}

	public static boolean isReplantingTool(ItemStack itemStack, Block block) {
		if (Services.TOOLFUNCTIONS.isHoe(itemStack)) {
			return true;
		}

		return block.equals(Blocks.COCOA) && Services.TOOLFUNCTIONS.isAxe(itemStack);
	}

	public static boolean isReplantable(Block block) {
		if (block instanceof CropBlock) {
			return true;
		}

		return block.equals(Blocks.NETHER_WART) || block.equals(Blocks.COCOA);
	}

	public static BlockState getReplantState(BlockState harvestedState) {
		if (harvestedState.is(Blocks.COCOA)) {
			return harvestedState.setValue(CocoaBlock.AGE, 0);
		}

		return harvestedState.getBlock().defaultBlockState();
	}

	public static boolean takeSeed(List<ItemStack> drops, Item seedItem) {
		for (ItemStack drop : drops) {
			if (drop.is(seedItem)) {
				drop.shrink(1);
				return true;
			}
		}

		return false;
	}

	public static BlockPos getPlantPos(BlockState state, BlockPos harvestPos) {
		if (!state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			return harvestPos;
		}

		if (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF).equals(DoubleBlockHalf.UPPER)) {
			return harvestPos.below();
		}

		return harvestPos;
	}

	public static void replant(Level level, BlockPos plantPos, BlockState replantState, Item seedItem) {
		if (level.getBlockState(plantPos).isAir()) {
			level.setBlockAndUpdate(plantPos, replantState);
			return;
		}

		TaskFunctions.enqueueCollectiveServerTask(level.getServer(), () -> {
			if (level.getBlockState(plantPos).isAir()) {
				level.setBlockAndUpdate(plantPos, replantState);
			}
			else {
				Block.popResource(level, plantPos, new ItemStack(seedItem));
			}
		}, 0);
	}
}
