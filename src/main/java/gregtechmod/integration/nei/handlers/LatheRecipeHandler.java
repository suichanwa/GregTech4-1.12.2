package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** 1.12 stand-in for the 1.7 NEI page. The recipe map and recipe id are unchanged. */
public final class LatheRecipeHandler extends GT_RecipeHandler {
	public LatheRecipeHandler() {
		super("lathe", "gregtech.Lathe", "nei.lathe.title", RecipeMaps.LATHE);
	}
}
