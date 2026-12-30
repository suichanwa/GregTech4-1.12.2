package gregtechmod.common.tileentities.deprecated;

import gregtechmod.GT_Mod;
import gregtechmod.api.enums.GT_Items;
import gregtechmod.api.util.GT_LanguageManager;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_Utility;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;

public class GT_TileEntity_Sonictron extends GT_TileEntityMetaID_Machine {
	
	public int mCurrentIndex = -1;
	
	public boolean sendClientData = true, sendStacksizeData = false;
	
    public int getInventorySlotCount() 					{return 64;}
    public boolean isValidSlot(int aIndex)				{return false;}
    
	public float getWrenchDropRate() {
		return 1.0F;
	}
	
    public void storeAdditionalData(NBTTagCompound aNBT) {
    	aNBT.setInteger("mCurrentIndex", mCurrentIndex);
    }
    
    public void getAdditionalData(NBTTagCompound aNBT) {
    	mCurrentIndex = aNBT.getInteger("mCurrentIndex");
    }
    
    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        super.setInventorySlotContents(slot, stack);
    	sendClientData = true;
    }
    
    public void onPostTickUpdate() {
    	try {
	    	if (isServerSide()) {
	    		if (world.isBlockPowered(new net.minecraft.util.math.BlockPos(xCoord, yCoord, zCoord))) {
			    	if (mCurrentIndex<0) {
			    		sendBlockEvent((byte)10, (byte)0);
			    		mCurrentIndex=0;
			    	}
			    	if (sendStacksizeData) {
			        	for (int i = 0; i < getInventorySlotCount(); i++) {
			        		if (mInventory[i] != null) sendBlockEvent((byte)(i-100), (byte)mInventory[i].getCount());
			        	}
			    		sendStacksizeData = false;
			    	}
			    	if (sendClientData) {
			        	for (int i = 0; i < getInventorySlotCount(); i++) {
			        		sendBlockEvent((byte)(i+20), (byte)getSoundIndex(mInventory[i]));
			        	}
			    		sendClientData = false;
			    		sendStacksizeData = true;
			    	}
	    		}
		    	mRedstone = (mCurrentIndex == 63);
	    	}
	    	
			if (mTickTimer%2==0&&mCurrentIndex>-1) {
				GT_Mod.gregtechproxy.doSonictronSound(mInventory[mCurrentIndex], world, xCoord+0.5, yCoord+0.5, zCoord+0.5);
				if (++mCurrentIndex>63) mCurrentIndex=-1;
			}
		} catch (Throwable e) {
			GT_Log.log.catching(e);
		}
    }
    
    public short getSoundIndex(ItemStack aStack) {
    	for (short i = 0; i < GT_Mod.mSoundItems.size(); i++) if (GT_Utility.areStacksEqual(GT_Mod.mSoundItems.get(i), aStack)) return i;
    	return (short)GT_Mod.mSoundItems.size();
    }
    
    @Override
    public net.minecraft.network.play.server.SPacketUpdateTileEntity getUpdatePacket() {
    	sendClientData = true;
        return super.getUpdatePacket();
    }
    
    public boolean isAccessible(EntityPlayer aPlayer) {
    	ItemStack tStack = aPlayer.getHeldItemMainhand();
    	if (tStack == null) return true;
    	if (GT_Items.Tool_Sonictron.isStackEqual(tStack, true, true)) return false;
    	if (GT_Items.Tool_DataOrb.isStackEqual(tStack, true, true)) return false;
    	return true;
    }
    
    public boolean receiveClientEvent(int aEventID, int aValue) {
    	super.receiveClientEvent(aEventID, aValue);
    	try {
	    	if (world.isRemote) {
		    	switch(aEventID) {
		    	case 10:
		    		mCurrentIndex = aValue;
		    		break;
		    	}
		    	if (aEventID >= 20 && aEventID - 20 < getInventorySlotCount() && aValue >= 0) {
		    		mInventory[aEventID-20] = (aValue < GT_Mod.mSoundItems.size() ? GT_Utility.copy(GT_Mod.mSoundItems.get(aValue)) : null);
		    	}
		    	if (aEventID >= -100 && aEventID + 100 < getInventorySlotCount() && aValue >= 0) {
		    		if (mInventory[aEventID+100]!=null) mInventory[aEventID+100].setCount(aValue);
		    	}
	    	}
    	} catch (Throwable e) {
    		GT_Log.log.catching(e);
    	}
    	return true;
    }
    
    public String getInventoryName() {return GT_LanguageManager.mNameList1[6];}
    
    @Override
    public int getTexture(int aSide, int aMeta) {
    	return mCurrentIndex>-1?35:39;
    }
	@Override
	public void doEnergyExplosion() {}
}
