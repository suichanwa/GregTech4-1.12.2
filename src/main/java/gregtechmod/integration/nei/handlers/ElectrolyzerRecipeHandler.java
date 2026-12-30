package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** 1.12 stand-in for the 1.7 NEI page. The recipe map and recipe id are unchanged. */
public final class ElectrolyzerRecipeHandler extends GT_RecipeHandler {
	public ElectrolyzerRecipeHandler() {
		super("electrolyzer", "gregtech.Electrolyzer", "nei.electrolyzer.title", RecipeMaps.ELECTROLYZER);
	}
}
