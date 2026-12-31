package gregtechmod.common.items;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;

public class GT_Vanilla_Axe extends GT_Vanilla_Tool {
	@SuppressWarnings("unchecked")
	public GT_Vanilla_Axe(String aUnlocalizedName, String aMaterialName, int aHarvestLevel, int aEnchantability, int aMaxDamage, float aEfficiency, float aEntityDamage) {
		super(aUnlocalizedName, aMaterialName, aHarvestLevel, aEnchantability, aMaxDamage, aEfficiency, aEntityDamage+3.0F, new java.util.HashSet<Block>());
		setHarvestLevel("axe", mHarvestLevel);
	}
	
	@Override
	protected double getAttackSpeedModifier() {
		return -3.1D;
	}

    @Override
    public float getDestroySpeed(ItemStack aStack, net.minecraft.block.state.IBlockState state) {
        Block aBlock = state.getBlock();
        return aBlock != null && (state.getMaterial() == Material.WOOD || state.getMaterial() == Material.PLANTS || state.getMaterial() == Material.VINE) ? this.efficiency : super.getDestroySpeed(aStack, state);
    }
}