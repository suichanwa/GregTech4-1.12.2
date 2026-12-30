package gregtechmod.compat.net.minecraft.util;

import net.minecraft.item.ItemStack;

/**
 * 1.7.10 chest-loot entry. The port records these and injects them into 1.12.2 loot tables.
 */
public class WeightedRandomChestContent {
	public final ItemStack theItemStack;
	public final int theMinimumChanceToGenerateItem;
	public final int theMaximumChanceToGenerateItem;
	public final int itemWeight;

	public WeightedRandomChestContent(ItemStack stack, int min, int max, int weight) {
		this.theItemStack = stack;
		this.theMinimumChanceToGenerateItem = min;
		this.theMaximumChanceToGenerateItem = max;
		this.itemWeight = weight;
	}
}
