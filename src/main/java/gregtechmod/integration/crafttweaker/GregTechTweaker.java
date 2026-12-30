package gregtechmod.integration.crafttweaker;

import crafttweaker.CraftTweakerAPI;
import gregtechmod.api.GTConsts;
import gregtechmod.api.recipe.RecipeMap;
import gregtechmod.api.util.GT_Log;
import gregtechmod.integration.crafttweaker.recipe.CTChancedOutput;
import gregtechmod.integration.crafttweaker.recipe.CTIngredient;
import gregtechmod.integration.crafttweaker.recipe.CTRecipe;
import gregtechmod.integration.crafttweaker.recipe.CTRecipeFactory;
import gregtechmod.integration.crafttweaker.recipe.CTRecipeMaps;

public class GregTechTweaker {

	public static void init() {
		CraftTweakerAPI.registerClass(RecipeMap.class);
		CraftTweakerAPI.registerClass(CTRecipeMaps.class);
		CraftTweakerAPI.registerClass(CTRecipeFactory.class);
		CraftTweakerAPI.registerClass(CTIngredient.class);
		CraftTweakerAPI.registerClass(CTChancedOutput.class);
		CraftTweakerAPI.registerClass(CTRecipe.class);
		CraftTweakerAPI.registerClass(IC2Util.class);
		CraftTweakerAPI.logInfo("GregTech 4 Mod support loaded");
		GT_Log.log.info("GT4 phase8 ct support loaded mod={}", GTConsts.CT_MODID);
	}
}
