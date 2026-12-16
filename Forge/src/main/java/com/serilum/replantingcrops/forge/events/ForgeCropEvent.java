package com.serilum.replantingcrops.forge.events;

import com.natamus.collective.functions.WorldFunctions;
import com.serilum.replantingcrops.events.CropEvent;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

public class ForgeCropEvent {
	public static void registerEventsInBus() {
		// BusGroup.DEFAULT.register(MethodHandles.lookup(), ForgeCropEvent.class);

		BlockEvent.BreakEvent.BUS.addListener(ForgeCropEvent::onHarvest);
	}

	@SubscribeEvent
	public static void onHarvest(BlockEvent.BreakEvent e) {
		Level level = WorldFunctions.getWorldIfInstanceOfAndNotRemote(e.getLevel());
		if (level == null) {
			return;
		}

		CropEvent.onHarvest(level, e.getPlayer(), e.getPos(), e.getState(), null);
	}
}
