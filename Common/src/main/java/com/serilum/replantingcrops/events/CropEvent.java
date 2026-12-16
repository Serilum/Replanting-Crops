package com.serilum.replantingcrops.events;

import com.serilum.collective.functions.ItemFunctions;
import com.serilum.collective.functions.TaskFunctions;
import com.serilum.replantingcrops.config.ConfigHandler;
import com.serilum.replantingcrops.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.List;

public class CropEvent {
	private static final HashMap<BlockPos, BlockState> pendingReplants = new HashMap<>();

	public static boolean onHarvest(Level level, Player player, BlockPos harvestPos, BlockState state, BlockEntity blockEntity) {
		if (level.isClientSide()) {
			return true;
		}

		if (player == null) {
			return true;
		}

		Block block = state.getBlock();

		InteractionHand hand = null;
		if (ConfigHandler.mustHoldToolForReplanting) {
			hand = Util.getReplantingToolHand(player, block);
			if (hand == null) {
				return true;
			}
		}

		if (player.isShiftKeyDown()) {
			return true;
		}

		if (!Util.isReplantable(block)) {
			return true;
		}

		BlockPos plantPos = Util.getPlantPos(state, harvestPos);
		pendingReplants.put(plantPos, state);
		TaskFunctions.enqueueCollectiveServerTask(level.getServer(), () -> pendingReplants.remove(plantPos), 0);

		if (hand != null && !player.isCreative()) {
			ItemFunctions.itemHurtBreakAndEvent(player.getItemInHand(hand), (ServerPlayer)player, hand, 1);
		}

		return true;
	}

	public static void onCropDrops(Level level, BlockPos dropPos, List<ItemStack> drops) {
		if (!pendingReplants.containsKey(dropPos)) {
			return;
		}

		BlockState harvestedState = pendingReplants.remove(dropPos);
		Item seedItem = harvestedState.getBlock().asItem();
		if (!Util.takeSeed(drops, seedItem)) {
			return;
		}

		Util.replant(level, dropPos, Util.getReplantState(harvestedState), seedItem);
	}
}
