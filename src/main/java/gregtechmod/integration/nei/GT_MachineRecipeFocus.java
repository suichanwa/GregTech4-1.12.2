package gregtechmod.integration.nei;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import gregtechmod.api.util.GT_Log;
import gregtechmod.common.items.GT_MetaMachine_Item;
import mezz.jei.api.IRecipeRegistry;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.item.ItemStack;

/**
 * JEI opens the first matching category. A machine that is also a smelting
 * input therefore opens on the recycle smelt. Uses of a bound machine open
 * the category that machine runs, and that page lists the category's recipes.
 */
public final class GT_MachineRecipeFocus {
	private static final Map<Integer, String> CATEGORY_BY_META = new HashMap<Integer, String>();
	private static final Set<String> LOGGED = new HashSet<String>();
	private static IRecipeRegistry registry;

	private GT_MachineRecipeFocus() {}

	public static void bind(int meta, String categoryUid) {
		if (meta < 0 || categoryUid == null) return;
		CATEGORY_BY_META.put(Integer.valueOf(meta), categoryUid);
	}

	public static void setRegistry(IRecipeRegistry recipeRegistry) {
		registry = recipeRegistry;
	}

	/**
	 * @return a category list with this machine's category first, or null when
	 *         the focus is not a bound machine use
	 */
	public static List<?> prefer(IFocus<?> focus, List<?> categories) {
		try {
			String uid = categoryFor(focus);
			if (uid == null || categories == null) return null;
			Object match = null;
			for (int i = 0; i < categories.size(); i++) {
				Object category = categories.get(i);
				if (uid.equals(uidOf(category))) {
					match = category;
					break;
				}
			}
			if (match == null && registry != null) match = registry.getRecipeCategory(uid);
			if (match == null) return null;
			ArrayList<Object> ordered = new ArrayList<Object>();
			ordered.add(match);
			for (int i = 0; i < categories.size(); i++) {
				Object category = categories.get(i);
				if (category != match && !uid.equals(uidOf(category))) ordered.add(category);
			}
			if (LOGGED.add(uid)) {
				ItemStack stack = (ItemStack) focus.getValue();
				GT_Log.log.info("GT4 jei focus opens {} for machine meta {}", uid, Integer.valueOf(stack.getItemDamage()));
			}
			return ordered;
		} catch (Throwable t) {
			GT_Log.log.warn("GT4 jei focus failed", t);
			return null;
		}
	}

	/** Bound machine uses show every recipe of the category that machine runs. */
	public static boolean wantsAll(IFocus<?> focus, IRecipeCategory<?> category) {
		try {
			String uid = categoryFor(focus);
			return uid != null && category != null && uid.equals(category.getUid());
		} catch (Throwable ignored) {
			return false;
		}
	}

	private static String categoryFor(IFocus<?> focus) {
		if (focus == null || focus.getMode() != IFocus.Mode.INPUT) return null;
		Object value = focus.getValue();
		if (!(value instanceof ItemStack)) return null;
		ItemStack stack = (ItemStack) value;
		if (stack.isEmpty() || !(stack.getItem() instanceof GT_MetaMachine_Item)) return null;
		return CATEGORY_BY_META.get(Integer.valueOf(stack.getItemDamage()));
	}

	private static String uidOf(Object category) {
		if (category instanceof IRecipeCategory) return ((IRecipeCategory<?>) category).getUid();
		return null;
	}
}
