package gregtechmod.integration.crafttweaker;

import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_Utility;
import ic2.api.recipe.IBasicMachineRecipeManager;
import net.minecraft.item.ItemStack;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenClass("mods.gregtechmod.IC2Util")
public class IC2Util {

	@ZenMethod
	public static boolean removeExtractorRecipe(IItemStack input, @Optional IItemStack output) {
		return removeIC2Recipe(input, GT_ModHandler.getExtractorRecipeList(), output);
	}

	@ZenMethod
	public static boolean removeCompressorRecipe(IItemStack input, @Optional IItemStack output) {
		return removeIC2Recipe(input, GT_ModHandler.getCompressorRecipeList(), output);
	}

	@ZenMethod
	public static boolean removeThermalCentrifugeRecipe(IItemStack input, @Optional IItemStack output) {
		return removeIC2Recipe(input, GT_ModHandler.getThermalCentrifugeRecipeList(), output);
	}

	@ZenMethod
	public static boolean removeOreWashingRecipe(IItemStack input, @Optional IItemStack output) {
		return removeIC2Recipe(input, GT_ModHandler.getOreWashingRecipeList(), output);
	}

	@ZenMethod
	public static boolean removeMaceratorRecipe(IItemStack input, @Optional IItemStack output) {
		return removeIC2Recipe(input, GT_ModHandler.getMaceratorRecipeList(), output);
	}

	private static boolean removeIC2Recipe(IItemStack input, IBasicMachineRecipeManager recipeList, IItemStack output) {
		return GT_Utility.removeSimpleIC2MachineRecipe(toStack(input), recipeList, toStack(output));
	}

	private static ItemStack toStack(IItemStack stack) {
		return stack == null ? null : CraftTweakerMC.getItemStack(stack);
	}
}
