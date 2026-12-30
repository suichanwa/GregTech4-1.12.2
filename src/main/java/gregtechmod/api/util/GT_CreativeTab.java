package gregtechmod.api.util;

import gregtechmod.api.enums.GT_Items;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class GT_CreativeTab extends CreativeTabs {
	
	/**
	 * Will create tab with translate key itemGroup. + categoryTranslateKey
	 * @param categoryTranslateKey
	 */
	public GT_CreativeTab(String categoryTranslateKey) {
		super(categoryTranslateKey);
	}
	
	@Override
    public ItemStack getIconItemStack() {
        return GT_Items.Tool_Cheat.getUndamaged(1, new ItemStack(Blocks.IRON_BLOCK, 1));
    }

	@Override
	public ItemStack getTabIconItem() {
		return getIconItemStack();
	}
}