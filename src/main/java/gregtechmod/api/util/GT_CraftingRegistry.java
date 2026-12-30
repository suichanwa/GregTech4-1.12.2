package gregtechmod.api.util;

import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * 1.12.2 replacement for GameRegistry.addRecipe(IRecipe).
 * Callers must run while the recipe registry is still open.
 */
public final class GT_CraftingRegistry {
	private static int serial;

	private GT_CraftingRegistry() {}

	public static void add(IRecipe recipe) {
		if (recipe == null) return;
		if (recipe.getRegistryName() == null) {
			recipe.setRegistryName(new ResourceLocation("gregtech_addon", "auto_" + (serial++)));
		}
		ForgeRegistries.RECIPES.register(recipe);
	}
}
