package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** 1.12 stand-in for the 1.7 NEI page. The recipe map and recipe id are unchanged. */
public final class ThermalGeneratorRecipeHandler extends GT_RecipeHandler {
	public ThermalGeneratorRecipeHandler() {
		super("thermal_generator", "gregtech.thermal_generator", "nei.thermal_generator.title", RecipeMaps.HOT_FUELS);
	}
}
