package gregtechmod.api.items;
import net.minecraft.util.text.translation.I18n;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.Dyes;
import gregtechmod.api.enums.GT_Items;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_Utility;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import gregtechmod.compat.net.minecraftforge.common.util.ForgeDirection;

public class GT_Spray_Color_Item extends GT_Tool_Item {
	public byte mColorMeta = 0;
	
	public GT_Spray_Color_Item(String aUnlocalized, int aMaxDamage, int aEntityDamage, byte aColorMeta) {
		super(aUnlocalized, "item.GT_Spray_Color_Item.tooltip_1", aMaxDamage, aEntityDamage, true);
		registerAtOreDictWildcard(Dyes.get(mColorMeta = aColorMeta));
		setCraftingSound(GregTech_API.sSoundList.get(102));
		setBreakingSound(GregTech_API.sSoundList.get(102));
		setEntityHitSound(GregTech_API.sSoundList.get(102));
		setUsageAmounts(32, 3, 1);
	}
	
	@Override
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addAdditionalToolTips(List aList, ItemStack aStack) {
		aList.add(I18n.translateToLocalFormatted("item.GT_Spray_Color_Item.tooltip_3", getMaxDamage(), Dyes.get(mColorMeta).mName.toLowerCase()));
		aList.add(I18n.translateToLocalFormatted("item.GT_Spray_Color_Item.tooltip_2", getMaxDamage() / getDamagePerContainerItemCraft()));
	}
	
	@Override
	public Item getEmptyItem(ItemStack aStack) {
		ItemStack empty = GT_Items.Spray_Empty.get(1);
		gregtechmod.api.util.GT_Utility.changeItem(aStack, empty.getItem());
		aStack.setCount(1);
		aStack.setTagCompound(empty.getTagCompound());
		aStack.setItemDamage(empty.getItemDamage());
		return empty.getItem();
	}
	
	@Override
    public boolean onItemUseFirst(ItemStack aStack, EntityPlayer aPlayer, World aWorld, int aX, int aY, int aZ, int aSide, float hitX, float hitY, float hitZ) {
		super.onItemUseFirst(aStack, aPlayer, aWorld, aX, aY, aZ, aSide, hitX, hitY, hitZ);
		if (aWorld.isRemote) {
    		return false;
    	}
    	Block aBlock = aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock();
    	if (aBlock == null) return false;
    	byte aMeta = (byte)aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getMetaFromState(aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)));
    	
    	if (aBlock == Blocks.CARPET || aBlock == Blocks.HARDENED_CLAY || aBlock == Blocks.STAINED_HARDENED_CLAY || aBlock == GT_Items.TE_Rockwool.getBlock()) {
    		if (aMeta == (~mColorMeta & 15) && aBlock != Blocks.HARDENED_CLAY) return false;
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(102), 1.0F, -1, aX, aY, aZ);
	    		if (aBlock == Blocks.HARDENED_CLAY)
					aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), Blocks.STAINED_HARDENED_CLAY.getStateFromMeta(~mColorMeta & 15), 3);
				else
					aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta(~mColorMeta & 15), 3);
			}
    		return true;
    	}
    	
    	if (ForgeDirection.getOrientation(aSide).getFacing() != null && aBlock.recolorBlock(aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ), ForgeDirection.getOrientation(aSide).getFacing(), net.minecraft.item.EnumDyeColor.byMetadata(~mColorMeta & 15))) {
    		GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer);
			GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(102), 1.0F, -1, aX, aY, aZ);
    		return true;
    	}
    	
    	return false;
    }
}