package gregtechmod.integration.crafttweaker.recipe;

import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import gregtechmod.api.recipe.Ingredient;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenGetter;

import java.util.List;
import java.util.stream.Collectors;

@ZenClass("mods.gregtechmod.recipe.Ingredient")
public class CTIngredient {

	private final List<IItemStack> variants;

	public CTIngredient(Ingredient ingredient) {
		this.variants = ingredient.getVariants().stream()
			.map(CraftTweakerMC::getIItemStack)
			.collect(Collectors.toList());
	}

	@ZenGetter("count")
	public int getCount() {
		return 0;
	}

	@ZenGetter("variants")
	public List<IItemStack> getVariants() {
		return this.variants;
	}
}
