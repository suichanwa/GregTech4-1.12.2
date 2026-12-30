package gregtechmod.api.util;

import ic2.api.crops.CropCard;
import ic2.api.crops.CropProperties;
import ic2.api.crops.Crops;
import ic2.api.crops.ICropTile;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * IC2 2.8 crop card. Numeric crop ids are still stored in {@code IDs.cfg}.
 * {@link Crops#registerCrop(CropCard)} no longer takes that id.
 * Stage textures use the 1.7 IC2 paths shipped under assets/ic2.
 */
public class GT_BaseCrop extends CropCard {
	private String mName = "", mDiscoveredBy = "Gregorius Techneticies", mAttributes[];
	private int mTier = 0, mMaxSize = 0, mAfterHarvestSize = 0, mHarvestSize = 0, mStats[] = new int[5];
	private ItemStack mDrop = null, mSpecialDrops[] = null;

	public static java.util.ArrayList<GT_BaseCrop> sCropList = new java.util.ArrayList<GT_BaseCrop>();

	public GT_BaseCrop(int aID, String aCropName, String aDiscoveredBy, ItemStack aDrop, ItemStack[] aSpecialDrops, ItemStack aBaseSeed, int aTier, int aMaxSize, int aGrowthSpeed, int aAfterHarvestSize, int aHarvestSize, int aStatChemical, int aStatFood, int aStatDefensive, int aStatColor, int aStatWeed, String[] aAttributes) {
		mName = aCropName;
		aID = GT_Config.addIDConfig("crops", mName.replaceAll(" ", "_"), aID);
		if (aDiscoveredBy != null && !aDiscoveredBy.equals("")) mDiscoveredBy = aDiscoveredBy;
		if (aDrop != null && aID > 0 && aID < 256) {
			mDrop = GT_Utility.copy(aDrop);
			mSpecialDrops = aSpecialDrops;
			mTier = Math.max(1, aTier);
			mMaxSize = Math.max(3, aMaxSize);
			mHarvestSize = Math.min(Math.max(aHarvestSize, 2), mMaxSize);
			mAfterHarvestSize = Math.min(Math.max(aAfterHarvestSize, 1), mMaxSize-1);
			mStats[0] = aStatChemical;
			mStats[1] = aStatFood;
			mStats[2] = aStatDefensive;
			mStats[3] = aStatColor;
			mStats[4] = aStatWeed;
			mAttributes = aAttributes;
			if (Crops.instance != null) {
				Crops.instance.registerCrop(this);
				if (aBaseSeed != null) Crops.instance.registerBaseSeed(aBaseSeed, this, 1, 1, 1, 1);
			}
			sCropList.add(this);
		}
	}

	@Override
	public String getId() {
		return mName == null ? "gt_crop" : mName.toLowerCase().replace(' ', '_');
	}

	@Override
	public String getOwner() {
		return "gregtech";
	}

	public CropProperties getProperties() {
		return new CropProperties(mTier, mStats[0], mStats[1], mStats[2], mStats[3], mStats[4]);
	}

	public int getMaxSize() {
		return mMaxSize;
	}

	public List<ResourceLocation> getTexturesLocation() {
		java.util.ArrayList<ResourceLocation> locations = new java.util.ArrayList<ResourceLocation>();
		String name = mName != null && mName.length() > 9 ? GT_Utility.capitalizeString(mName.substring(9)) : "Indigo";
		for (int i = 1; i <= Math.max(1, mMaxSize); i++) {
			locations.add(new ResourceLocation("ic2", "blocks/crop/blockCrop." + name + "." + i));
		}
		return locations;
	}

	@Override
	public String getDiscoveredBy() {
		return mDiscoveredBy;
	}

	@Override
	public String[] getAttributes() {
		return mAttributes == null ? new String[0] : mAttributes;
	}

	@Override
	public int getSizeAfterHarvest(ICropTile crop) {
		return mAfterHarvestSize;
	}

	public boolean canGrow(ICropTile aCrop) {
		return aCrop.getCurrentSize() < getMaxSize();
	}

	@Override
	public boolean canBeHarvested(ICropTile aCrop) {
		return aCrop.getCurrentSize() >= mHarvestSize;
	}

	@Override
	public boolean canCross(ICropTile aCrop) {
		return aCrop.getCurrentSize() + 2 > getMaxSize();
	}

	@Override
	public ItemStack getGain(ICropTile aCrop) {
		int tDrop = 0;
		if (mSpecialDrops != null && (tDrop = new Random().nextInt(mSpecialDrops.length+4)) < mSpecialDrops.length && mSpecialDrops[tDrop] != null) {
			return GT_Utility.copy(mSpecialDrops[tDrop]);
		}
		if (mDrop != null && mDrop.getItem().getContainerItem(mDrop) == null) return GT_Utility.copy(mDrop);
		return ItemStack.EMPTY;
	}

	@Override
	public boolean onRightClick(ICropTile aCrop, EntityPlayer aPlayer) {
		if (!canBeHarvested(aCrop)) return false;
		ItemStack tContainerItem = mDrop.getItem().getContainerItem(mDrop);
		if (tContainerItem == null) {
			return aCrop.performManualHarvest();
		}
		if (aPlayer != null && GT_Utility.areStacksEqual(tContainerItem, aPlayer.getHeldItemMainhand()) && aPlayer.getHeldItemMainhand().getCount() >= mDrop.getCount() && aPlayer.inventory.addItemStackToInventory(GT_Utility.copy(mDrop))) {
			aPlayer.getHeldItemMainhand().shrink(mDrop.getCount());
			return aCrop.performManualHarvest();
		}
		return false;
	}

	@Override
	public int getOptimalHarvestSize(ICropTile crop) {
		return mHarvestSize;
	}
}
