package gregtechmod.integration.nei;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import codechicken.nei.api.NEIPlugin;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_ModHandler;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * 1.12.2 NEI plugin. NEI 2.4 discovers this through {@link NEIPlugin}.
 * Recipe pages are registered on JEI, because this NEI build has no
 * {@code TemplateRecipeHandler}. NEI 2.4 requires JEI.
 */
@NEIPlugin
public class GT_NEIPlugin implements IConfigureNEI {
	@Override
	public void loadConfig() {
		int hidden = hideConfiguredItems();
		GT_Log.log.info("GT4 phase8 nei plugin name={} version={} hideItem={} count={} first={}",
				getName(), getVersion(), Boolean.valueOf(hidden > 0), Integer.valueOf(hidden), firstHidden);
	}

	private static String firstHidden;

	/**
	 * Same hide list as {@code GT_ItemLoader}. Indices 4, 5, 6, 7, and 15 are
	 * unused in 4.16.44, so a null stack is skipped instead of aborting the rest.
	 */
	public static int hideConfiguredItems() {
		firstHidden = "none";
		int hidden = 0;
		hidden += hideStack(blockStack(3));
		int[] items = new int[] { 4, 5, 6, 7, 15, 16 };
		if (GregTech_API.sItemList != null) {
			for (int i = 0; i < items.length; i++) hidden += hideStack(itemStack(GregTech_API.sItemList[items[i]]));
		}
		hidden += hideStack(GT_ModHandler.getIC2Item("wrench", 1));
		hidden += hideStack(GT_ModHandler.getIC2Item("electricWrench", 1));
		hidden += hideStack(GT_ModHandler.getIC2Item("chainsaw", 1));
		return hidden;
	}

	private static ItemStack blockStack(int index) {
		if (GregTech_API.sBlockList == null || GregTech_API.sBlockList[index] == null) return ItemStack.EMPTY;
		return new ItemStack(GregTech_API.sBlockList[index]);
	}

	private static ItemStack itemStack(Item item) {
		if (item == null) return ItemStack.EMPTY;
		return new ItemStack(item, 1, GregTech_API.ITEM_WILDCARD_DAMAGE);
	}

	private static int hideStack(ItemStack stack) {
		if (stack == null || stack.isEmpty() || stack.getItem() == null) return 0;
		API.hideItem(stack);
		if ("none".equals(firstHidden) && stack.getItem().getRegistryName() != null) {
			firstHidden = stack.getItem().getRegistryName().toString();
		}
		return 1;
	}

	@Override
	public String getName() {
		return "GregTech";
	}

	@Override
	public String getVersion() {
		return "4.16.44";
	}
}
