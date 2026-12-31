package gregtechmod.common.items;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemSpade;

public class GT_Vanilla_Shovel extends GT_Vanilla_Tool {
	@SuppressWarnings("unchecked")
	public GT_Vanilla_Shovel(String aUnlocalizedName, String aMaterialName, int aHarvestLevel, int aEnchantability, int aMaxDamage, float aEfficiency, float aEntityDamage) {
		super(aUnlocalizedName, aMaterialName, aHarvestLevel, aEnchantability, aMaxDamage, aEfficiency, aEntityDamage+1.0F, shovelBlocks());
		setHarvestLevel("shovel", mHarvestLevel);
	}
	
	@Override
	protected double getAttackSpeedModifier() {
		return -3.0D;
	}

    public boolean canHarvestBlock(net.minecraft.block.state.IBlockState state) {
        Block aBlock = state.getBlock();
        return aBlock == Blocks.SNOW_LAYER || aBlock == Blocks.SNOW;
    }

    private static java.util.Set<Block> shovelBlocks() {
        java.util.Set<Block> set = new java.util.HashSet<Block>();
        set.add(Blocks.CLAY);
        set.add(Blocks.DIRT);
        set.add(Blocks.FARMLAND);
        set.add(Blocks.GRASS);
        set.add(Blocks.GRAVEL);
        set.add(Blocks.MYCELIUM);
        set.add(Blocks.SAND);
        set.add(Blocks.SNOW);
        set.add(Blocks.SNOW_LAYER);
        set.add(Blocks.SOUL_SAND);
        return set;
    }
}
