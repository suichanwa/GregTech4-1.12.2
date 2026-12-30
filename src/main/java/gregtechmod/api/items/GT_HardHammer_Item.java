package gregtechmod.api.items;
import net.minecraft.util.text.translation.I18n;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_ToolDictNames;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.api.util.GT_Utility;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import gregtechmod.compat.net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.IFluidBlock;

public class GT_HardHammer_Item extends GT_Tool_Item {
	public GT_HardHammer_Item(String aUnlocalized, int aMaxDamage, int aEntityDamage) {
		super(aUnlocalized, "item.GT_Hammer.tooltip", aMaxDamage, aEntityDamage, true);
		GregTech_API.registerHardHammer(new ItemStack(this, 1, GregTech_API.ITEM_WILDCARD_DAMAGE));
		registerAtOreDict(GT_ToolDictNames.craftingToolHardHammer, GregTech_API.ITEM_WILDCARD_DAMAGE);
		addToEffectiveList(EntityIronGolem.class.getName());
		addToEffectiveList("EntityTFTowerGolem");
		addToEffectiveList("EntityGolemBase");
		addToEffectiveList("EntityGolemClay");
		addToEffectiveList("EntityGolemClayAdvanced");
		addToEffectiveList("EntityGolemIronGuardian");
		addToEffectiveList("EntityGolemStone");
		addToEffectiveList("EntityGolemStoneAdvanced");
		addToEffectiveList("EntityGolemStraw");
		addToEffectiveList("EntityGolemTallow");
		addToEffectiveList("EntityGolemTallowAdvanced");
		addToEffectiveList("EntityGolemWarrior");
		addToEffectiveList("EntityGolemWood");
		addToEffectiveList("EntityGolemWorker");
		addToEffectiveList("EntitySummonedEarthGolem");
		addToEffectiveList("EntityTowerGuardian");
		setCraftingSound(GregTech_API.sSoundList.get(1));
		setBreakingSound(GregTech_API.sSoundList.get(2));
		setToolClasses("hammer");
		setUsageAmounts(4, 3, 1);
	}
	
	@Override
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addAdditionalToolTips(List aList, ItemStack aStack) {
		super.addAdditionalToolTips(aList, aStack);
		aList.add(I18n.translateToLocal("item.GT_Hammer.tooltip_1"));
		aList.add(I18n.translateToLocal("item.GT_Hammer.tooltip_2"));
		aList.add(I18n.translateToLocal("item.GT_Hammer.tooltip_3"));
		aList.add(I18n.translateToLocal("item.GT_Hammer.tooltip_4"));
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
    	
    	if (aBlock == Blocks.LOG || aBlock == Blocks.HAY_BLOCK) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta((aMeta + 4) % 12), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(1), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
	    if (aBlock == Blocks.PISTON || aBlock == Blocks.STICKY_PISTON || aBlock == Blocks.DISPENSER || aBlock == Blocks.DROPPER) {
			if (aMeta < 6 && GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta((aMeta+1) % 6), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(1), 1.0F, -1, aX, aY, aZ);
			}
	    	return true;
	    }
	    if (aBlock == Blocks.PUMPKIN || aBlock == Blocks.LIT_PUMPKIN || aBlock == Blocks.FURNACE || aBlock == Blocks.LIT_FURNACE || aBlock == Blocks.CHEST || aBlock == Blocks.TRAPPED_CHEST) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta(((aMeta-1)%4)+2), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(1), 1.0F, -1, aX, aY, aZ);
			}
	    	return true;
	    }
	    if (aBlock == Blocks.HOPPER) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta((aMeta+1)%6==1?(aMeta+1)%6:2), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(1), 1.0F, -1, aX, aY, aZ);
			}
	    	return true;
	    }
	    
    	String tString = GT_OreDictUnificator.getAssociation(new ItemStack(aBlock, 1, aMeta));
    	if (tString != null && tString.startsWith("ore")) {
			GT_Utility.sendChatToPlayer(aPlayer, new TextComponentTranslation("gregtech.tool.hammer.ore.0", new TextComponentTranslation("materials." + tString.replaceFirst("ore", ""))));
			GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(1), 1.0F, -1, aX, aY, aZ);
    		return true;
    	}
    	
	    if (aBlock == Blocks.STONE || aBlock == GregTech_API.sBlockList[5] || aBlock == Blocks.NETHERRACK || aBlock == Blocks.END_STONE) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(1), 1.0F, -1, aX, aY, aZ);
				int tX = aX, tY = aY, tZ = aZ, tMetaID = 0;
				Block tBlock = null;
	            for (byte i = 0; i < 7; i++) {
	            	tX -= ForgeDirection.getOrientation(aSide).offsetX;
	            	tY -= ForgeDirection.getOrientation(aSide).offsetY;
	            	tZ -= ForgeDirection.getOrientation(aSide).offsetZ;
	            	
			    	tBlock = aWorld.getBlockState(new net.minecraft.util.math.BlockPos(tX, tY, tZ)).getBlock();
		    		if (tBlock == Blocks.LAVA || tBlock == Blocks.FLOWING_LAVA) {
		    			GT_Utility.sendChatToPlayer(aPlayer, new TextComponentTranslation("gregtech.tool.hammer.lava"));
				    	break;
		    		}
		    		if (tBlock == Blocks.WATER || tBlock == Blocks.FLOWING_WATER  || (tBlock !=null && tBlock instanceof IFluidBlock)) {
		    			GT_Utility.sendChatToPlayer(aPlayer, new TextComponentTranslation("gregtech.tool.hammer.liquid"));
				    	break;
			    	}
		    		if (tBlock == Blocks.MONSTER_EGG || !GT_Utility.hasBlockHitBox(aWorld, tX, tY, tZ)) {
		    			GT_Utility.sendChatToPlayer(aPlayer, new TextComponentTranslation("gregtech.tool.hammer.air"));
				    	break;
		    		}
		    		if (tBlock != aBlock) {
		    			if (i < 4) GT_Utility.sendChatToPlayer(aPlayer, new TextComponentTranslation("gregtech.tool.hammer.diff"));
				    	break;
		    		}
		    	}
	            
			    Random tRandom = new Random(aX^aY^aZ^aSide);
			    for (byte i = 0; i < 11; i++) {
			    	tX = aX-5+tRandom.nextInt(11);
			    	tY = aY-5+tRandom.nextInt(11);
			    	tZ = aZ-5+tRandom.nextInt(11);
			    	tBlock = aWorld.getBlockState(new net.minecraft.util.math.BlockPos(tX, tY, tZ)).getBlock();
			    	tMetaID = aWorld.getBlockState(new net.minecraft.util.math.BlockPos(tX, tY, tZ)).getBlock().getMetaFromState(aWorld.getBlockState(new net.minecraft.util.math.BlockPos(tX, tY, tZ)));
			    	tString = GT_OreDictUnificator.getAssociation(new ItemStack(tBlock, 1, tMetaID));
			    	if (tString != null && tString.startsWith("ore")) {
			    		GT_Utility.sendChatToPlayer(aPlayer, new TextComponentTranslation("gregtech.tool.hammer.ore.1", new TextComponentTranslation("materials." + tString.replaceFirst("ore", ""))));
						GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(1), 1.0F, -1, aX, aY, aZ);
			    		return true;
			    	}
			    }
			    GT_Utility.sendChatToPlayer(aPlayer, new TextComponentTranslation("gregtech.tool.hammer.ore.2"));
			}
    		return true;
	    }
	    
    	return false;
    }
}