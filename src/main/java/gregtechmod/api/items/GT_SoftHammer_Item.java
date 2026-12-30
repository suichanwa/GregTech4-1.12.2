package gregtechmod.api.items;
import net.minecraft.util.text.translation.I18n;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_ToolDictNames;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_Utility;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class GT_SoftHammer_Item extends GT_Tool_Item {
	public GT_SoftHammer_Item(String aUnlocalized, int aMaxDamage, int aEntityDamage) {
		super(aUnlocalized, "item.GT_Hammer_Rubber.tooltip_main", aMaxDamage, aEntityDamage, true);
		GregTech_API.registerSoftHammer(new ItemStack(this, 1, GregTech_API.ITEM_WILDCARD_DAMAGE));
		registerAtOreDictWildcard(GT_ToolDictNames.craftingToolSoftHammer);
		setCraftingSound(GregTech_API.sSoundList.get(101));
		setBreakingSound(GregTech_API.sSoundList.get(101));
		setEntityHitSound(GregTech_API.sSoundList.get(101));
	}
	
	@Override
	public void checkEnchantmentEffects(ItemStack aStack) {
		super.checkEnchantmentEffects(aStack);
		if (aStack != null) aStack.addEnchantment(net.minecraft.init.Enchantments.KNOCKBACK, 2);
	}
	
	@Override
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addAdditionalToolTips(List aList, ItemStack aStack) {
		super.addAdditionalToolTips(aList, aStack);
		aList.add(I18n.translateToLocal("item.GT_Hammer_Rubber.tooltip_1"));
		aList.add(I18n.translateToLocal("item.GT_Hammer_Rubber.tooltip_2"));
		aList.add(I18n.translateToLocal("item.GT_Hammer_Rubber.tooltip_4"));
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
//    	TileEntity aTileEntity = aWorld.getBlockTileEntity(aX, aY, aZ);
    	
    	if (aBlock == Blocks.LIT_REDSTONE_LAMP) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), Blocks.REDSTONE_LAMP.getStateFromMeta(0), 0);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(101), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
    	if (aBlock == Blocks.REDSTONE_LAMP) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), Blocks.LIT_REDSTONE_LAMP.getStateFromMeta(0), 0);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(101), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
    	if (aBlock == Blocks.GOLDEN_RAIL) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aBlock.getStateFromMeta((aMeta + 8) % 16), 0);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(101), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
    	if (aBlock == Blocks.ACTIVATOR_RAIL) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aBlock.getStateFromMeta((aMeta + 8) % 16), 0);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(101), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
    	if (aBlock == Blocks.LOG || aBlock == Blocks.HAY_BLOCK) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta((aMeta + 4) % 12), 3);
			}
    		return true;
    	}
	    if (aBlock == Blocks.PISTON || aBlock == Blocks.STICKY_PISTON || aBlock == Blocks.DISPENSER || aBlock == Blocks.DROPPER) {
			if (aMeta < 6 && GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta((aMeta+1) % 6), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(101), 1.0F, -1, aX, aY, aZ);
			}
	    	return true;
	    }
	    if (aBlock == Blocks.PUMPKIN || aBlock == Blocks.LIT_PUMPKIN || aBlock == Blocks.FURNACE || aBlock == Blocks.LIT_FURNACE || aBlock == Blocks.CHEST || aBlock == Blocks.TRAPPED_CHEST) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta(((aMeta-1)%4)+2), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(101), 1.0F, -1, aX, aY, aZ);
			}
	    	return true;
	    }
	    if (aBlock == Blocks.HOPPER) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta((aMeta+1)%6==1?(aMeta+1)%6:2), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(101), 1.0F, -1, aX, aY, aZ);
			}
	    	return true;
	    }
    	return false;
    }
}