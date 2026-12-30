package gregtechmod.common.items;
import net.minecraft.util.text.translation.I18n;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.GT_ModHandler;
import ic2.api.item.ElectricItem;
import ic2.api.item.IElectricItem;

import java.util.Collections;
import java.util.List;

import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GT_Teslastaff_Item extends ItemTool implements IElectricItem {
	public IIcon mIcon;
	public int mCharge, mTransfer, mTier;
	
    public GT_Teslastaff_Item(String aName) {
        super(0.0F, -2.4F, ToolMaterial.GOLD, Collections.<net.minecraft.block.Block>emptySet());
		setCreativeTab(GregTech_API.TAB_GREGTECH);
		setMaxStackSize(1);
		setMaxDamage(100);
		setNoRepair();
		setUnlocalizedName(aName);
        mCharge = 100000000;
        mTransfer = 8192;
        mTier = 4;
    }

	@SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister par1IconRegister) {
		mIcon = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_ITEM + (gregtechmod.api.util.GT_Config.system ? "troll" : getUnlocalizedName()));
    }

	@SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int aMetaData) {
		return mIcon;
    }
    
	@Override
    public void addInformation(ItemStack aStack, World aWorld, List<String> aList, ITooltipFlag aFlag) {
		aList.add(I18n.translateToLocal("item.GT_Teslastaff.tooltip"));
    }
	
    @Override
    public boolean hitEntity(ItemStack aStack, EntityLivingBase aTarget, EntityLivingBase aPlayer) {
        if (aTarget instanceof EntityPlayer && aPlayer instanceof EntityPlayer && ElectricItem.manager.canUse(aStack, 9000000)) {
            EntityPlayer tTarget = (EntityPlayer)aTarget, tPlayer = (EntityPlayer)aPlayer;
            GT_ModHandler.useElectricItem(aStack, 9000000, tPlayer);
            for (int i = 0; i < 4; i++) {
            	if (tTarget.inventory.armorInventory.get(i) != null) {
            		if (tTarget.inventory.armorInventory.get(i).getItem() instanceof IElectricItem) {
            			tTarget.inventory.armorInventory.set(i, ItemStack.EMPTY);
            		}
            	}
            }
            aPlayer.attackEntityFrom(DamageSource.MAGIC, 19);
            aTarget.attackEntityFrom(DamageSource.MAGIC, 19);
        }
        return true;
    }
    
    @Override
	@SideOnly(Side.CLIENT)
    @SuppressWarnings("unchecked")
    public void getSubItems(CreativeTabs tab, net.minecraft.util.NonNullList<ItemStack> items) {
        ItemStack tCharged = new ItemStack(this, 1), tUncharged = new ItemStack(this, 1, getMaxDamage());
        ElectricItem.manager.charge(tCharged, Integer.MAX_VALUE, Integer.MAX_VALUE, true, false);
        items.add(tCharged);
        items.add(tUncharged);
    }
    
	@Override
    public int getItemEnchantability() {
        return 0;
    }
	
	@Override
    public boolean isBookEnchantable(ItemStack itemstack1, ItemStack itemstack2) {
        return false;
    }
	
	@Override
    public boolean getIsRepairable(ItemStack par1ItemStack, ItemStack par2ItemStack) {
        return false;
    }
	
    @Override
    public boolean isFull3D() {
        return true;
    }

    @Override
    public boolean getShareTag() {
        return true;
    }
    
	@Override
	public boolean canProvideEnergy(ItemStack aStack) {
		return false;
	}
	
	@Override
	public double getMaxCharge(ItemStack aStack) {
		return mCharge;
	}
	
	@Override
	public int getTier(ItemStack aStack) {
		return mTier;
	}
	
	@Override
	public double getTransferLimit(ItemStack aStack) {
		return mTransfer;
	}

	public Item getChargedItem(ItemStack itemStack) {
		return new ItemStack(this, 1).getItem();
	}

	public Item getEmptyItem(ItemStack itemStack) {
		return new ItemStack(this, 1, getMaxDamage()).getItem();
	}
}
