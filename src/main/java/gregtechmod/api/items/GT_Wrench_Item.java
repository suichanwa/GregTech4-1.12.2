package gregtechmod.api.items;
import net.minecraft.util.text.translation.I18n;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_ToolDictNames;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_Utility;

import java.util.Arrays;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Optional;
import cofh.api.item.IToolHammer;
import gregtechmod.compat.net.minecraftforge.common.util.ForgeDirection;

@Optional.Interface(iface = "cofh.api.item.IToolHammer", modid = "cofhcore")
public class GT_Wrench_Item extends GT_Tool_Item implements IToolHammer {
	
	public GT_Wrench_Item(String aUnlocalized, int aMaxDamage, int aEntityDamage, int aDischargedGTID) {
		super(aUnlocalized, "item.GT_Wrech.tooltip", aMaxDamage, aEntityDamage, true, -1, aDischargedGTID);
		GregTech_API.registerWrench(new ItemStack(this, 1, GregTech_API.ITEM_WILDCARD_DAMAGE));
		registerAtOreDictWildcard(GT_ToolDictNames.craftingToolWrench);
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
		setCraftingSound(GregTech_API.sSoundList.get(100));
		setBreakingSound(GregTech_API.sSoundList.get(100));
		setUsageAmounts(8, 3, 1);
	}

	@Override
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addAdditionalToolTips(List aList, ItemStack aStack) {
		aList.add(I18n.translateToLocal("item.GT_Wrech.tooltip_1"));
	}
	
	@Override
    public boolean onItemUseFirst(ItemStack aStack, EntityPlayer aPlayer, World aWorld, int aX, int aY, int aZ, int aSide, float hitX, float hitY, float hitZ) {
		super.onItemUseFirst(aStack, aPlayer, aWorld, aX, aY, aZ, aSide, hitX, hitY, hitZ);
    	if (aWorld.isRemote) {
    		return false;
    	}
    	Block aBlock = aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock();
    	if (aBlock == null) return false;
    	byte aMeta = (byte)aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getMetaFromState(aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ))), aTargetSide = GT_Utility.determineWrenchingSide((byte)aSide, hitX, hitY, hitZ);
    	TileEntity aTileEntity = aWorld.getTileEntity(new net.minecraft.util.math.BlockPos(aX, aY, aZ));
    	
    	try {
        	if (aTileEntity != null && aTileEntity instanceof ic2.api.tile.IWrenchable) {
        		if (ForgeDirection.getOrientation(aTargetSide).getFacing() != null && ((ic2.api.tile.IWrenchable)aTileEntity).canSetFacing(aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ), ForgeDirection.getOrientation(aTargetSide).getFacing(), aPlayer)) {
        			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
            			((ic2.api.tile.IWrenchable)aTileEntity).setFacing(aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ), ForgeDirection.getOrientation(aTargetSide).getFacing(), aPlayer);
            			GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
            		}
        			return true;
        		}
        		if (((ic2.api.tile.IWrenchable)aTileEntity).wrenchCanRemove(aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ), aPlayer)) {
        			int tDamage = 3;
        			if (GT_ModHandler.damageOrDechargeItem(aStack, tDamage, tDamage*1000, aPlayer)) {
        				java.util.List<ItemStack> tDrops = ((ic2.api.tile.IWrenchable)aTileEntity).getWrenchDrops(aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)), aTileEntity, aPlayer, 0); ItemStack tOutput = tDrops.isEmpty() ? null : tDrops.get(0);
            			for (ItemStack tStack : aBlock.getDrops(aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ), aBlock.getStateFromMeta(aMeta), 0)) {
            				if (tOutput == null) {
                				aWorld.spawnEntity(new EntityItem(aWorld, aX+0.5, aY+0.5, aZ+0.5, tStack));
            				} else {
                				aWorld.spawnEntity(new EntityItem(aWorld, aX+0.5, aY+0.5, aZ+0.5, tOutput));
                				tOutput = null;
            				}
            			}
            			aWorld.setBlockToAir(new net.minecraft.util.math.BlockPos(aX, aY, aZ));
            			GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
            		}
        			return true;
        		}
        		return true;
        	}
        } catch(Throwable e) {/*Do nothing*/}
//    	try {
//        	if (aTileEntity instanceof universalelectricity.prefab.tile.IRotatable) {
//        		if (((universalelectricity.prefab.tile.IRotatable)aTileEntity).getDirection().ordinal() != aTargetSide) {
//        			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
//            			((universalelectricity.prefab.tile.IRotatable)aTileEntity).setDirection(ForgeDirection.getOrientation(aTargetSide));
//            			GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
//            		}
//        			return true;
//        		}
//        		return true;
//        	}
//        } catch(Throwable e) {/*Do nothing*/}
    	
    	if (aBlock == Blocks.LOG || aBlock == Blocks.HAY_BLOCK) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta((aMeta + 4) % 12), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
    	
    	if (aBlock == Blocks.POWERED_REPEATER || aBlock == Blocks.UNPOWERED_REPEATER) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta((aMeta / 4) * 4  + (((aMeta%4) + 1) % 4)), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
    	
    	if (aBlock == Blocks.POWERED_COMPARATOR || aBlock == Blocks.UNPOWERED_COMPARATOR) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
				aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta((aMeta / 4) * 4  + (((aMeta%4) + 1) % 4)), 3);
				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
			}
    		return true;
    	}
    	
    	if (aBlock == Blocks.CRAFTING_TABLE || aBlock == Blocks.BOOKSHELF) {
			if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
    			aWorld.spawnEntity(new EntityItem(aWorld, aX+0.5, aY+0.5, aZ+0.5, new ItemStack(aBlock, 1, aMeta)));
    			aWorld.setBlockToAir(new net.minecraft.util.math.BlockPos(aX, aY, aZ));
    			GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
    		}
    		return true;
    	}
    	
    	if (aMeta == aTargetSide) {
	    	if (aBlock == Blocks.PISTON || aBlock == Blocks.STICKY_PISTON || aBlock == Blocks.DISPENSER || aBlock == Blocks.DROPPER || aBlock == Blocks.FURNACE || aBlock == Blocks.LIT_FURNACE || aBlock == Blocks.CHEST || aBlock == Blocks.TRAPPED_CHEST || aBlock == Blocks.HOPPER) {
	    		if (GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
        			aWorld.spawnEntity(new EntityItem(aWorld, aX+0.5, aY+0.5, aZ+0.5, new ItemStack(aBlock, 1, 0)));
        			aWorld.setBlockToAir(new net.minecraft.util.math.BlockPos(aX, aY, aZ));
        			GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
	    		}
	    		return true;
	    	}
    	} else {
	    	if (aBlock == Blocks.PISTON || aBlock == Blocks.STICKY_PISTON || aBlock == Blocks.DISPENSER || aBlock == Blocks.DROPPER) {
				if (aMeta < 6 && GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
					aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta(aTargetSide), 3);
					GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
		    	}
	    		return true;
	    	}
	    	if (aBlock == Blocks.PUMPKIN || aBlock == Blocks.LIT_PUMPKIN || aBlock == Blocks.FURNACE || aBlock == Blocks.LIT_FURNACE || aBlock == Blocks.CHEST || aBlock == Blocks.TRAPPED_CHEST) {
				if (aTargetSide > 1 && GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
					aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta(aTargetSide), 3);
					GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
		    	}
	    		return true;
	    	}
	    	if (aBlock == Blocks.HOPPER) {
				if (aTargetSide != 1 && GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer)) {
					aWorld.setBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ), aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getStateFromMeta(aTargetSide), 3);
					GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
		    	}
	    		return true;
	    	}
    	}
    	
    	net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(aX, aY, aZ);
    	net.minecraft.util.EnumFacing targetFacing = ForgeDirection.getOrientation(aTargetSide).getFacing();
    	net.minecraft.util.EnumFacing[] validRotations = aBlock.getValidRotations(aWorld, pos);
    	if (targetFacing != null && validRotations != null && Arrays.asList(validRotations).contains(targetFacing)) {
    		if (!GT_ModHandler.isElectricItem(aStack) || GT_ModHandler.canUseElectricItem(aStack, 1000)) {
    			if (aBlock.rotateBlock(aWorld, pos, targetFacing)) {
    				GT_ModHandler.damageOrDechargeItem(aStack, 1, 1000, aPlayer);
    				GT_Utility.sendSoundToPlayers(aWorld, GregTech_API.sSoundList.get(100), 1.0F, -1, aX, aY, aZ);
    				return true;
    			}
    		}
    	}
    	
    	return false;
    }

	@Override
	@Optional.Method(modid = "cofhcore")
	public boolean isUsable(ItemStack item, EntityLivingBase user, BlockPos pos) {
		return !GT_ModHandler.isElectricItem(item) || GT_ModHandler.canUseElectricItem(item, 1000);
	}

	@Override
	@Optional.Method(modid = "cofhcore")
	public boolean isUsable(ItemStack item, EntityLivingBase user, Entity entity) {
		return !GT_ModHandler.isElectricItem(item) || GT_ModHandler.canUseElectricItem(item, 1000);
	}

	@Override
	@Optional.Method(modid = "cofhcore")
	public void toolUsed(ItemStack item, EntityLivingBase user, BlockPos pos) {
		if (user != null && !user.world.isRemote) {
			GT_ModHandler.damageOrDechargeItem(item, 1, 1000, user);
			GT_Utility.sendSoundToPlayers(user.world, GregTech_API.sSoundList.get(100), 1.0F, -1, pos.getX(), pos.getY(), pos.getZ());
		}
	}

	@Override
	@Optional.Method(modid = "cofhcore")
	public void toolUsed(ItemStack item, EntityLivingBase user, Entity entity) {
		if (user != null && !user.world.isRemote) {
			GT_ModHandler.damageOrDechargeItem(item, 1, 1000, user);
			BlockPos pos = entity != null ? entity.getPosition() : user.getPosition();
			GT_Utility.sendSoundToPlayers(user.world, GregTech_API.sSoundList.get(100), 1.0F, -1, pos.getX(), pos.getY(), pos.getZ());
		}
	}
}