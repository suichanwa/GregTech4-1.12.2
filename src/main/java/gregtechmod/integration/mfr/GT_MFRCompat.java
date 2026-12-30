package gregtechmod.integration.mfr;

import gregtechmod.api.util.GT_Log;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import powercrystals.minefactoryreloaded.MFRRegistry;
import powercrystals.minefactoryreloaded.api.plant.IFactoryHarvestable;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableWood;

/**
 * Puts IC2 rubber wood on the MineFactory Reloaded harvester map.
 * Tag 4.16.44 compiled against the MFR jar and had no call site.
 * This class is the 1.12 stand-in. It does not replace a handler MFR already registered.
 */
public final class GT_MFRCompat {
	private GT_MFRCompat() {}

	public static void register() {
		Block block = Block.getBlockFromName("ic2:rubber_wood");
		if (block == null || block == Blocks.AIR) {
			GT_Log.log.info("GT4 phase8 mfr harvestable missing block=ic2:rubber_wood");
			return;
		}
		IFactoryHarvestable existing = MFRRegistry.getHarvestables().get(block);
		boolean added = false;
		if (existing == null) {
			MFRRegistry.registerHarvestable(new HarvestableWood(block));
			existing = MFRRegistry.getHarvestables().get(block);
			added = existing != null;
		}
		GT_Log.log.info("GT4 phase8 mfr harvestable registered block={} handler={} added={}",
				block.getRegistryName(),
				existing == null ? "null" : existing.getClass().getName(),
				Boolean.valueOf(added));
	}
}
