package gregtechmod.integration.crafttweaker.recipe;

import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import gregtechmod.api.recipe.ChancedOutput;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenGetter;

@ZenClass("mods.gregtechmod.recipe.ChancedOutput")
public class CTChancedOutput {

	private final IItemStack stack;
	private final int chance;

	public CTChancedOutput(ChancedOutput chancedOutput) {
		this.stack = CraftTweakerMC.getIItemStack(chancedOutput.getStack());
		this.chance = chancedOutput.getChance();
	}

	@ZenGetter
	public IItemStack stack() {
		return stack;
	}

	@ZenGetter
	public int chance() {
		return chance;
	}
}
