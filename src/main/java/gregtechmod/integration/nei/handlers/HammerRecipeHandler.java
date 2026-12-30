package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** Steam forge hammer. 4.16.44 had the recipe map and no NEI page, so JEI only showed the machine being smelted. */
public final class HammerRecipeHandler extends GT_RecipeHandler {
	public HammerRecipeHandler() {
		super("hammer", "gregtech.Hammer", "nei.hammer.title", RecipeMaps.HAMMER);
	}
}
