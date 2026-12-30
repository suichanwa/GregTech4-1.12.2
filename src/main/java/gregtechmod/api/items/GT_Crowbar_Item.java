package gregtechmod.api.items;
import net.minecraft.util.text.translation.I18n;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_ToolDictNames;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_Utility;

import java.util.List;

import net.minecraftforge.fml.common.Loader;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class GT_Crowbar_Item extends GT_Tool_Item {
	public GT_Crowbar_Item(String aUnlocalized, int aMaxDamage, int aEntityDamage) {
		super(aUnlocalized, "item.GT_Crowbar.tooltip_main", aMaxDamage, aEntityDamage, true, -1, -1, 5, 20.0F);
		GregTech_API.registerCrowbar(new ItemStack(this, 1, GregTech_API.ITEM_WILDCARD_DAMAGE));
		registerAtOreDict(GT_ToolDictNames.craftingToolCrowbar, GregTech_API.ITEM_WILDCARD_DAMAGE);
		addToBlockList(Blocks.RAIL);
		addToBlockList(Blocks.GOLDEN_RAIL);
		addToBlockList(Blocks.DETECTOR_RAIL);
		addToBlockList(Blocks.ACTIVATOR_RAIL);
		if (Loader.isModLoaded("railcraft")) {
			// Railcraft 12 has no boarding track. Elevator is a block, registered before items.
			try {
				addToBlockList(mods.railcraft.common.blocks.RailcraftBlocks.TRACK_ELEVATOR.block());
			} catch (Throwable ignored) {}
			addToBlockList(GT_ModHandler.getRCItem("track.elevator", 1));
		}
		setUsageAmounts(1, 2, 1);
	}
	
	protected boolean isRCCrowbar() {
		return false;
	}
	
	@Override
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addAdditionalToolTips(List aList, ItemStack aStack) {
		super.addAdditionalToolTips(aList, aStack);
		aList.add(I18n.translateToLocal("item.GT_Crowbar.tooltip_1"));
	}
	
	@Override
    public boolean onItemUseFirst(ItemStack aStack, EntityPlayer aPlayer, World aWorld, int aX, int aY, int aZ, int aSide, float hitX, float hitY, float hitZ) {
		super.onItemUseFirst(aStack, aPlayer, aWorld, aX, aY, aZ, aSide, hitX, hitY, hitZ);
		if (aWorld.isRemote) {
    		return false;
    	}
		if (isRCCrowbar()) return false;
    	Block aBlock = aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock();
    	if (aBlock == null) return false;
    	byte aMeta = (byte)aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getMetaFromState(aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)));
    	
    	if (aBlock == Blocks.RAIL) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aBlock.getStateFromMeta((aMeta + 1) % 10), 0);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(0), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
    	if (aBlock == Blocks.GOLDEN_RAIL || aBlock == Blocks.DETECTOR_RAIL || aBlock == Blocks.ACTIVATOR_RAIL) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aBlock.getStateFromMeta(((aMeta / 8) * 8) + (((aMeta%8)+1) % 6)), 0);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(0), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
    	return false;
    }
}