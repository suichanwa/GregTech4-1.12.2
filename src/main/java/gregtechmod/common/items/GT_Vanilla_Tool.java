package gregtechmod.common.items;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;

import java.util.Set;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GT_Vanilla_Tool extends ItemTool {
    protected final int mHarvestLevel, mEnchantability;
    protected final String mMaterialName;
    protected IIcon mIcon;
    
	public GT_Vanilla_Tool(String aUnlocalizedName, String aMaterialName, int aHarvestLevel, int aEnchantability, int aMaxDamage, float aEfficiency, float aEntityDamage, Set<Block> aBlockList) {
		super(ToolMaterial.STONE, aBlockList);
		mHarvestLevel = aHarvestLevel;
		mEnchantability = aEnchantability;
		efficiency = aEfficiency;
		attackDamage = aEntityDamage;
		mMaterialName = aMaterialName;
		setCreativeTab(CreativeTabs.TOOLS);
		setUnlocalizedName(aUnlocalizedName);
		setMaxDamage(aMaxDamage);
		setMaxStackSize(1);
	}
	
    @SideOnly(Side.CLIENT)
    public boolean isFull3D() {
        return true;
    }
    
    public int getItemEnchantability() {
        return mEnchantability;
    }
    
    public String getToolMaterialName() {
        return mMaterialName;
    }
    
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister aIconRegister) {
        mIcon = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_ITEM + getUnlocalizedName());
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return mIcon;
    }

    public boolean getIsRepairable(ItemStack aStack1, ItemStack aStack2) {
        return GT_OreDictUnificator.isItemStackInstanceOf(aStack2, "ingot" + mMaterialName) || GT_OreDictUnificator.isItemStackInstanceOf(aStack2, "gem" + mMaterialName);
    }
}