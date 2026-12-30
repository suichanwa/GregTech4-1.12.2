package gregtechmod.common.asm;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import ic2.api.energy.tile.IEnergySource;

/**
 * Called from the patched IC2 2.8 {@code EnergyCalculatorLeg.emit}.
 * Returns the highest {@link IEnergySource#getSourceTier()} on the path's grid.
 * The public injectEnergy argument is otherwise {@code getTierFromPower} of the
 * amount after cable loss, which drops when the cable eats a whole tier.
 */
public final class GT_MaxSourceTier {
	private static Field sourceField;
	private static Field nodesField;
	private static Method getGrid;
	private static Method getType;
	private static Method getTile;
	private static Method getMainTile;
	private static volatile boolean loggedFail;

	private GT_MaxSourceTier() {}

	public static int fromPath(Object path) {
		try {
			if (sourceField == null) {
				sourceField = path.getClass().getDeclaredField("source");
				sourceField.setAccessible(true);
			}
			Object source = sourceField.get(path);
			if (getGrid == null) getGrid = source.getClass().getMethod("getGrid");
			Object grid = getGrid.invoke(source);
			if (grid == null) return 0;
			if (nodesField == null) {
				nodesField = grid.getClass().getDeclaredField("nodes");
				nodesField.setAccessible(true);
			}
			Map<?, ?> nodes = (Map<?, ?>) nodesField.get(grid);
			int max = Integer.MIN_VALUE;
			for (Object node : nodes.values()) {
				if (node == null) continue;
				if (getType == null) getType = node.getClass().getMethod("getType");
				Object type = getType.invoke(node);
				if (type == null || !"Source".equals(type.toString())) continue;
				if (getTile == null) getTile = node.getClass().getMethod("getTile");
				Object tile = getTile.invoke(node);
				if (tile == null) continue;
				if (getMainTile == null) getMainTile = tile.getClass().getMethod("getMainTile");
				Object main = getMainTile.invoke(tile);
				if (main instanceof IEnergySource) {
					int tier = ((IEnergySource) main).getSourceTier();
					if (tier > max) max = tier;
				}
			}
			if (max != Integer.MIN_VALUE) return max;
		} catch (Throwable t) {
			if (!loggedFail) {
				loggedFail = true;
				GT_CoreMod.log.error("GT4 max source tier lookup failed", t);
			}
		}
		return 0;
	}
}
