package gregtechmod.common.items;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;

public class GT_Vanilla_Pickaxe extends GT_Vanilla_Tool {
	@SuppressWarnings("unchecked")
	public GT_Vanilla_Pickaxe(String aUnlocalizedName, String aMaterialName, int aHarvestLevel, int aEnchantability, int aMaxDamage, float aEfficiency, float aEntityDamage) {
		super(aUnlocalizedName, aMaterialName, aHarvestLevel, aEnchantability, aMaxDamage, aEfficiency, aEntityDamage+1.0F, new java.util.HashSet<Block>());
		setHarvestLevel("pickaxe", mHarvestLevel);
	}
	
	@Override
    public boolean canHarvestBlock(net.minecraft.block.state.IBlockState state) {
        Block aBlock = state.getBlock();
        return aBlock == Blocks.OBSIDIAN ? mHarvestLevel >= 3 : (aBlock != Blocks.DIAMOND_BLOCK && aBlock != Blocks.DIAMOND_ORE ? (aBlock != Blocks.EMERALD_ORE && aBlock != Blocks.EMERALD_BLOCK ? (aBlock != Blocks.GOLD_BLOCK && aBlock != Blocks.GOLD_ORE ? (aBlock != Blocks.IRON_BLOCK && aBlock != Blocks.IRON_ORE ? (aBlock != Blocks.LAPIS_BLOCK && aBlock != Blocks.LAPIS_ORE ? (aBlock != Blocks.REDSTONE_ORE && aBlock != Blocks.LIT_REDSTONE_ORE ? (state.getMaterial() == Material.ROCK ? true : (state.getMaterial() == Material.IRON ? true : state.getMaterial() == Material.ANVIL)) : mHarvestLevel >= 2) : mHarvestLevel >= 1) : mHarvestLevel >= 1) : mHarvestLevel >= 2) : mHarvestLevel >= 2) : mHarvestLevel >= 2);
    }
    
    @Override
    public float getDestroySpeed(ItemStack aStack, net.minecraft.block.state.IBlockState state) {
        Block aBlock = state.getBlock();
        return aBlock != null && (state.getMaterial() == Material.IRON || state.getMaterial() == Material.ANVIL || state.getMaterial() == Material.ROCK) ? this.efficiency : super.getDestroySpeed(aStack, state);
    }
}