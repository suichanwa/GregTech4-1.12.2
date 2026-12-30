package gregtechmod.integration.nei.handlers;

import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.integration.nei.GT_RecipeHandler;

/** 1.12 stand-in for the 1.7 NEI page. The recipe map and recipe id are unchanged. */
public final class AssemblerRecipeHandler extends GT_RecipeHandler {
	public AssemblerRecipeHandler() {
		super("assembler", "gregtech.Assembler", "nei.assembler.title", RecipeMaps.ASSEMBLING);
	}
}
