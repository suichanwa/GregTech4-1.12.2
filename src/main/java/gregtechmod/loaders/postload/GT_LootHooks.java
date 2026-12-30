package gregtechmod.loaders.postload;

import gregtechmod.GT_Mod;
import gregtechmod.compat.net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Injects the 4.16.44 chest entries when vanilla loot tables load. */
@Mod.EventBusSubscriber(modid = GT_Mod.MODID)
public final class GT_LootHooks {
	private GT_LootHooks() {}

	@SubscribeEvent
	public static void onLoot(LootTableLoadEvent event) {
		ChestGenHooks.apply(event);
	}
}
