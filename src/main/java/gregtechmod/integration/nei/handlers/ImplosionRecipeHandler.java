package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** 1.12 stand-in for the 1.7 NEI page. The recipe map and recipe id are unchanged. */
public final class ImplosionRecipeHandler extends GT_RecipeHandler {
	public ImplosionRecipeHandler() {
		super("implosion", "gregtech.Implosion", "nei.implosion_compressor.title", RecipeMaps.IMPLOSION_COMPRESSOR);
	}
}
