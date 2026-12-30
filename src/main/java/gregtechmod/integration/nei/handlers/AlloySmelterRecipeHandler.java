package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** 1.12 stand-in for the 1.7 NEI page. The recipe map and recipe id are unchanged. */
public final class AlloySmelterRecipeHandler extends GT_RecipeHandler {
	public AlloySmelterRecipeHandler() {
		super("alloy", "gregtech.Alloy", "nei.alloy_smelter.title", RecipeMaps.ALLOY_SMELTING);
	}
}
