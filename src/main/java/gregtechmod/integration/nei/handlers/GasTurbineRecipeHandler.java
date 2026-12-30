package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** 1.12 stand-in for the 1.7 NEI page. The recipe map and recipe id are unchanged. */
public final class GasTurbineRecipeHandler extends GT_RecipeHandler {
	public GasTurbineRecipeHandler() {
		super("gas_turbine", "gregtech.gas_turbine", "nei.gas_turbine.title", RecipeMaps.TURBINE_FUELS);
	}
}
