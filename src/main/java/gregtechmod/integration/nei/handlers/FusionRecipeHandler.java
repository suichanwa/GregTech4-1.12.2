package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** 1.12 stand-in for the 1.7 NEI page. The recipe map and recipe id are unchanged. */
public final class FusionRecipeHandler extends GT_RecipeHandler {
	public FusionRecipeHandler() {
		super("fusion", "gregtech.Fusionreactor", "nei.fusion_reactor.title", RecipeMaps.FUSION_REACTOR);
	}
}
