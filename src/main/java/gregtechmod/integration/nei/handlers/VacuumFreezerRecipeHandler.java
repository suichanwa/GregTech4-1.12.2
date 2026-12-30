package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** 1.12 stand-in for the 1.7 NEI page. The recipe map and recipe id are unchanged. */
public final class VacuumFreezerRecipeHandler extends GT_RecipeHandler {
	public VacuumFreezerRecipeHandler() {
		super("vacuum_freezer", "gregtech.VacuumFreezer", "nei.vacuum_freezer.title", RecipeMaps.VACUUM_FREEZER);
	}
}
