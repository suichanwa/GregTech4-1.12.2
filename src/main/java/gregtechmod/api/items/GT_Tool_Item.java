package gregtechmod.api.items;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_ConfigCategories;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.api.util.GT_Utility;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * This is just a basic Tool, which has normal durability and could break Blocks.
 */
public class GT_Tool_Item extends GT_Generic_Item {

	private static final Multimap<String, Integer> toolEnchants = MultimapBuilder.hashKeys().hashSetValues().build();
	
	public final List<String> mEffectiveAgainstList = new ArrayList<String>();
	public final List<Block> mEffectiveBlocksList = new ArrayList<Block>();
	public final List<String> mEffectiveOreDictList = new ArrayList<String>();
	public final List<Material> mEffectiveMaterialsList = new ArrayList<Material>();
	
	protected final int mEntityDamage, mChargedGTID, mDisChargedGTID, mToolQuality;
	protected final float mToolStrength;
	
	private short mDamagePerContainerCraft = 10, mDamagePerWeaponUse = 3, mDamagePerBlockBreak = 1;
	protected int mTier = 1, mEUperBrokenBlock = -1, mEUperHitEntity = -1, mSilklevel = 0, mFortunelevel = 0, mLootinglevel = 0;
	private String mToolClasses[], mCraftingSound, mBreakingSound, mBlockBreakSound, mEntityHitSound;
	private float mCraftingSoundStrength = 1, mBreakingSoundStrength = 1, mBlockBreakSoundStrength = 1, mEntityHitSoundStrength = 1;
	private final boolean mSwingIfUsed;
	
	public GT_Tool_Item(String aUnlocalized, String aTooltip, int aMaxDamage, int aEntityDamage, boolean aSwingIfUsed) {
		this(aUnlocalized, aTooltip, aMaxDamage, aEntityDamage, aSwingIfUsed, -1, -1);
	}
	
	public GT_Tool_Item(String aUnlocalized, String aTooltip, int aMaxDamage, int aEntityDamage, boolean aSwingIfUsed, int aChargedGTID, int aDisChargedGTID) {
		this(aUnlocalized, aTooltip, aMaxDamage, aEntityDamage, aSwingIfUsed, aChargedGTID, aDisChargedGTID, 0, 0.0F);
	}
	
	public GT_Tool_Item(String aUnlocalized, String aTooltip, int aMaxDamage, int aEntityDamage, boolean aSwingIfUsed, int aChargedGTID, int aDisChargedGTID, int aToolQuality, float aToolStrength) {
		super(aUnlocalized, aTooltip);
		mEntityDamage = aEntityDamage;
		mDisChargedGTID = aDisChargedGTID;
		mChargedGTID = aChargedGTID;
		mToolQuality = Math.max(aToolQuality, 0);
		mToolStrength = aToolStrength;
		mSwingIfUsed = aSwingIfUsed;
		setMaxDamage(aMaxDamage);
		setMaxStackSize(1);
		setNoRepair();
		setFull3D();
		GT_ModHandler.registerBoxableItemToToolBox(this);
	}
	
	// Registry for enhantability config
	public final static void registerTool(GT_Tool_Item item) {
		if (item.delegate == null || GT_Utility.isStringInvalid(item.getRegistryName().getResourcePath()))
			throw new IllegalArgumentException("Wrong item was supplied! May be it still not registered in GameRegistry");
		String regName = item.getRegistryName().getResourcePath();
		int[] enchantIDs = GregTech_API.sSpecialFile.mConfig.get(GT_ConfigCategories.enchants.toString(), regName, new int[0]).getIntList();
		for (int i : enchantIDs) {
			toolEnchants.put(regName, Integer.valueOf(i));
		}
	}
	
	public final GT_Tool_Item addToEffectiveList(String aEntityClassName) {
		mEffectiveAgainstList.add(aEntityClassName.substring(aEntityClassName.lastIndexOf(".")+1));
		return this;
	}
	
	public final GT_Tool_Item addToOreDictList(String aOreName) {
		mEffectiveOreDictList.add(aOreName);
		return this;
	}
	
	public final GT_Tool_Item addToBlockList(ItemStack aBlock) {
		if (aBlock == null || aBlock.isEmpty()) return this;
		return addToBlockList(Block.getBlockFromItem(aBlock.getItem()));
	}
	
	public final GT_Tool_Item addToBlockList(Block aBlock) {
		if (GT_Utility.isBlockValid(aBlock)) mEffectiveBlocksList.add(aBlock);
		return this;
	}
	
	public final GT_Tool_Item addToMaterialList(Material aMaterial) {
		if (aMaterial != null) mEffectiveMaterialsList.add(aMaterial);
		return this;
	}
	
	public final GT_Tool_Item setElectricTier(int aTier) {
		mTier = Math.max(1, aTier);
		return this;
	}

	public final GT_Tool_Item setElectricConsumptionPerBrokenBlock(int aEU) {
		mEUperBrokenBlock = Math.max(0, aEU);
		return this;
	}
	
	public final GT_Tool_Item setElectricConsumptionPerHitEntity(int aEU) {
		mEUperHitEntity = Math.max(0, aEU);
		return this;
	}
	
	public final GT_Tool_Item setToolClasses(String... aClasses) {
		mToolClasses = aClasses;
		return this;
	}
	
	public final GT_Tool_Item setCraftingSound(String aSound) {
		mCraftingSound = aSound;
		return this;
	}
	
	public final GT_Tool_Item setBreakingSound(String aSound) {
		mBreakingSound = aSound;
		return this;
	}
	
	public final GT_Tool_Item setBlockBreakSound(String aSound) {
		mBlockBreakSound = aSound;
		return this;
	}
	
	public final GT_Tool_Item setEntityHitSound(String aSound) {
		mEntityHitSound = aSound;
		return this;
	}
	
	public final GT_Tool_Item setUsageAmounts(int aDamagePerContainerCraft, int aDamagePerWeaponUse, int aDamagePerBlockBreak) {
		mDamagePerContainerCraft = (short)aDamagePerContainerCraft;
		mDamagePerWeaponUse = (short)aDamagePerWeaponUse;
		mDamagePerBlockBreak = (short)aDamagePerBlockBreak;
		return this;
	}
	
	public final GT_Tool_Item setSilkyness(int aLevel) {
		mSilklevel = aLevel;
		return this;
	}

	public final GT_Tool_Item setLuckyness(int aLevel) {
		mFortunelevel = aLevel;
		return this;
	}
	
	public final GT_Tool_Item setLootyness(int aLevel) {
		mLootinglevel = aLevel;
		return this;
	}
	
	public void setMode(ItemStack aStack, int aMode) {
        NBTTagCompound tNBT = aStack.getTagCompound();
        if (tNBT == null) {
            tNBT = new NBTTagCompound();
            aStack.setTagCompound(tNBT);
        }
		checkEnchantmentEffects(aStack);
        tNBT.setInteger("mMode", aMode);
	}
	
	public int getMode(ItemStack aStack) {
		if (aStack == null) return 0;
        NBTTagCompound tNBT = aStack.getTagCompound();
        if (tNBT == null) {
            tNBT = new NBTTagCompound();
            aStack.setTagCompound(tNBT);
        }
		checkEnchantmentEffects(aStack);
        return tNBT.getInteger("mMode");
	}
	
	public final short getDamagePerContainerItemCraft() {
		return mDamagePerContainerCraft;
	}
	
	public final short getDamagePerWeaponUse() {
		return mDamagePerWeaponUse;
	}
	
	public final short getDamagePerBlockBreak() {
		return mDamagePerBlockBreak;
	}
	
	public void onHitEntity(Entity aEntity) {
	}
	
	private String toolRegistryPath() {
		return getRegistryName() == null ? "" : getRegistryName().getResourcePath();
	}

	public void checkEnchantmentEffects(ItemStack aStack) {
		if (aStack != null) {
			Collection<Integer> allowedEnchantIDs = toolEnchants.get(toolRegistryPath());
			
			if (aStack.isItemEnchanted()) {
				Map<Enchantment, Integer> enchs = EnchantmentHelper.getEnchantments(aStack);
				Map<Enchantment, Integer> kept = new java.util.HashMap<Enchantment, Integer>();
				for (java.util.Map.Entry<Enchantment, Integer> entry : enchs.entrySet()) {
					if (allowedEnchantIDs != null && allowedEnchantIDs.contains(Enchantment.getEnchantmentID(entry.getKey()))) {
						kept.put(entry.getKey(), entry.getValue());
					}
				}
				EnchantmentHelper.setEnchantments(kept, aStack);
			}
			
			if (!GT_ModHandler.isElectricItem(aStack) || GT_ModHandler.canUseElectricItem(aStack, mEUperBrokenBlock < 0 ? getDamagePerBlockBreak() * 1000 : mEUperBrokenBlock)) {
				if (mSilklevel		> 0) aStack.addEnchantment(Enchantments.SILK_TOUCH	, mSilklevel);
				if (mFortunelevel	> 0) aStack.addEnchantment(Enchantments.FORTUNE		, mFortunelevel);
				if (mLootinglevel	> 0) aStack.addEnchantment(Enchantments.LOOTING		, mLootinglevel);
			}
		}
	}
	
	/**
	 * Will called through hook in ContainerRepair
	 */
	public boolean checkEnchant(Enchantment ench, ItemStack stack) {
		Collection<Integer> IDs;
		if (this == stack.getItem() && (IDs = toolEnchants.get(toolRegistryPath())) != null) {
			return IDs.contains(Enchantment.getEnchantmentID(ench));
		}
		
		return false;
	}
	
	@SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister aIconRegister) {
		super.registerIcons(aIconRegister);
		if (mChargedGTID >= 0)		((GT_Generic_Item)GregTech_API.sItemList[mChargedGTID])		.mIcon = mIcon;
		if (mDisChargedGTID >= 0)	((GT_Generic_Item)GregTech_API.sItemList[mDisChargedGTID])	.mIcon = mIcon;
    }
	
    public ItemStack onItemRightClick(ItemStack aStack, World aWorld, EntityPlayer aPlayer) {
    	GT_ModHandler.useElectricItem(aStack, 0, aPlayer);
		checkEnchantmentEffects(aStack);
        return aStack;
    }
    
	public boolean onItemUseFirst(ItemStack aStack, EntityPlayer aPlayer, World aWorld, int aX, int aY, int aZ, int aSide, float hitX, float hitY, float hitZ) {
		if (mSwingIfUsed) aPlayer.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
		GT_ModHandler.useElectricItem(aStack, 0, aPlayer);
		checkEnchantmentEffects(aStack);
		return false;
	}
	
	@SuppressWarnings("unchecked")
	@Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(CreativeTabs var2, net.minecraft.util.NonNullList<ItemStack> aList) {
		if (GT_ModHandler.isElectricItem(new ItemStack(this, 1))) {
			ItemStack tCharged = new ItemStack(this, 1);
			if (this instanceof GT_EmptyTool_Item) {
				tCharged.setItemDamage(tCharged.getMaxDamage());
			} else {
				GT_ModHandler.chargeElectricItem(tCharged, Integer.MAX_VALUE, Integer.MAX_VALUE, true, false);
			}
			
			aList.add(tCharged);
			return;
		}
		
		aList.add(new ItemStack(this, 1));
    }
	
	@Override
    public int getItemEnchantability() {
        return 0;
    }
	
	@Override
    public boolean isBookEnchantable(ItemStack aStack, ItemStack aBook) {
		Map<Enchantment, Integer> enchs = EnchantmentHelper.getEnchantments(aBook);
		if (enchs.isEmpty()) return false;
		Entry<Enchantment, Integer> enchant = enchs.entrySet().iterator().next();
		Collection<Integer> IDs;
		if ((IDs = toolEnchants.get(toolRegistryPath())) != null) {
			return IDs.contains(Enchantment.getEnchantmentID(enchant.getKey()));
		}
		
		
        return false;
    }
	
	@Override
    public boolean getIsRepairable(ItemStack aStack, ItemStack aMaterial) {
        return false;
    }
	
	@Override
    public final ItemStack getContainerItem(ItemStack aStack) {
		checkEnchantmentEffects(aStack);
		aStack = GT_Utility.copy(aStack);
		if (aStack == null || aStack.isEmpty()) return ItemStack.EMPTY;
		boolean isElectric = GT_ModHandler.isElectricItem(aStack);
		if (!isElectric) {
			if (aStack.getItemDamage() >= aStack.getMaxDamage()) {
				GT_Utility.doSoundAtClient(mBreakingSound, 1, mBreakingSoundStrength);
				if (mDisChargedGTID >= 0 && GregTech_API.sItemList[mDisChargedGTID] != null) {
					return new ItemStack(GregTech_API.sItemList[mDisChargedGTID]);
				}
				return ItemStack.EMPTY;
			}
			GT_Utility.doSoundAtClient(mCraftingSound, 1, mCraftingSoundStrength);
			GT_ModHandler.damageOrDechargeItem(aStack, getDamagePerContainerItemCraft(), getDamagePerContainerItemCraft()*1000, null);
			if (aStack.getItemDamage() >= aStack.getMaxDamage()) {
				GT_Utility.doSoundAtClient(mBreakingSound, 1, mBreakingSoundStrength);
				if (mDisChargedGTID >= 0 && GregTech_API.sItemList[mDisChargedGTID] != null) {
					return new ItemStack(GregTech_API.sItemList[mDisChargedGTID]);
				}
				return ItemStack.EMPTY;
			}
		} else {
			GT_Utility.doSoundAtClient(mCraftingSound, 1, mCraftingSoundStrength);
			boolean drained = GT_ModHandler.damageOrDechargeItem(aStack, getDamagePerContainerItemCraft(), getDamagePerContainerItemCraft()*1000, null);
			if (!drained && mDisChargedGTID >= 0 && GregTech_API.sItemList[mDisChargedGTID] != null) {
				return new ItemStack(GregTech_API.sItemList[mDisChargedGTID]);
			}
		}
		checkEnchantmentEffects(aStack);
		return aStack;
    }
	
	@Override
    public boolean hasContainerItem() {
        return true;
    }
	
	@Override
    public boolean hasEffect(ItemStack aStack) {
		Collection<Integer> allowed = toolEnchants.get(toolRegistryPath());
		if (allowed == null || aStack == null) return false;
		for (Enchantment enchantment : EnchantmentHelper.getEnchantments(aStack).keySet()) {
			if (allowed.contains(Enchantment.getEnchantmentID(enchantment))) return true;
		}
        return false;
    }
	
	@Override
    public final boolean hitEntity(ItemStack aStack, EntityLivingBase aEntity, EntityLivingBase aPlayer) {
		GT_Utility.sendSoundToPlayers(aEntity.world, mEntityHitSound, mEntityHitSoundStrength, -1, (int)aEntity.posX, (int)aEntity.posY, (int)aEntity.posZ);
		checkEnchantmentEffects(aStack);
		if (mEntityDamage > 1) {
			GT_ModHandler.damageOrDechargeItem(aStack, getDamagePerWeaponUse(), mEUperHitEntity < 0 ? getDamagePerWeaponUse() * 1000 : mEUperHitEntity, aPlayer);
			onHitEntity(aEntity);
			checkEnchantmentEffects(aStack);
			return true;
		}
        return false;
    }
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
    public Multimap getAttributeModifiers(net.minecraft.inventory.EntityEquipmentSlot slot, ItemStack stack) {
        Multimap multimap = super.getAttributeModifiers(slot, stack);
        if (slot == net.minecraft.inventory.EntityEquipmentSlot.MAINHAND && mEntityDamage > 0)
            multimap.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(net.minecraft.item.Item.ATTACK_DAMAGE_MODIFIER, "Weapon modifier", mEntityDamage, 0));
        return multimap;
    }
	
//	@Override // TODO fix dynamic damage
//    public final float getDamageVsEntity() {
//		checkEnchantmentEffects(aStack);
//		int tDamage = mEntityDamage;
//		if (mEffectiveAgainstList.contains(GT_Utility.getClassName(aAttackedEntity))) tDamage *= 2;
//		if (tDamage > 1) {
//			if (GT_ModHandler.isElectricItem(aStack)) {
//				if (GT_ModHandler.canUseElectricItem(aStack, mEUperHitEntity < 0 ? getDamagePerWeaponUse() * 1000 : mEUperHitEntity)) return tDamage;
//				return 1;
//			}
//			return tDamage;
//		}
//        return 1;
//    }
	
	private final boolean isEffectiveAgainst(Block aBlock, int aMeta) {
		if (mToolStrength > 1 && GT_Utility.isBlockValid(aBlock)) {
			return isEffectiveAgainst(aBlock.getStateFromMeta(aMeta == -1 ? 0 : aMeta));
		}
		return false;
	}

	private final boolean isEffectiveAgainst(net.minecraft.block.state.IBlockState state) {
		if (mToolStrength <= 1 || state == null) return false;
		Block aBlock = state.getBlock();
		if (!GT_Utility.isBlockValid(aBlock)) return false;
		String mTool = aBlock.getHarvestTool(state);
		if (mToolClasses != null && mTool != null) {
			for (String tToolClass : mToolClasses) {
				if (tToolClass.equalsIgnoreCase(mTool)) {
					int tHarvestLevel = aBlock.getHarvestLevel(state);
					if (tHarvestLevel <= mToolQuality) return true;
				}
			}
		}
		if (mEffectiveMaterialsList.contains(state.getMaterial())) return true;
		if (mEffectiveBlocksList.contains(aBlock)) return true;
		int meta = aBlock.getMetaFromState(state);
		for (String tString : mEffectiveOreDictList) {
			if (GT_OreDictUnificator.isItemStackInstanceOf(new ItemStack(aBlock, 1, meta), tString)) return true;
		}
		return false;
	}

	@Override
	public java.util.Set<String> getToolClasses(ItemStack stack) {
		if (mToolClasses == null || mToolClasses.length == 0) return java.util.Collections.emptySet();
		java.util.Set<String> set = new java.util.HashSet<String>();
		for (String cls : mToolClasses) {
			if (cls != null && !cls.isEmpty()) set.add(cls);
		}
		return set;
	}

	@Override
	public int getHarvestLevel(ItemStack stack, String toolClass, EntityPlayer player, net.minecraft.block.state.IBlockState blockState) {
		if (mToolClasses != null && toolClass != null && (!GT_ModHandler.isElectricItem(stack) || GT_ModHandler.canUseElectricItem(stack, mEUperBrokenBlock < 0 ? getDamagePerBlockBreak() * 1000 : mEUperBrokenBlock))) {
			for (String cls : mToolClasses) {
				if (toolClass.equalsIgnoreCase(cls)) return mToolQuality;
			}
		}
		return -1;
	}

	@Override
	public boolean canHarvestBlock(net.minecraft.block.state.IBlockState state) {
		return mToolStrength > 1 && isEffectiveAgainst(state);
	}

	@Override
	public boolean canHarvestBlock(net.minecraft.block.state.IBlockState state, ItemStack stack) {
		return canHarvestBlock(state) && (!GT_ModHandler.isElectricItem(stack) || GT_ModHandler.canUseElectricItem(stack, mEUperBrokenBlock < 0 ? getDamagePerBlockBreak() * 1000 : mEUperBrokenBlock));
	}

	@Override
	public float getDestroySpeed(ItemStack aStack, net.minecraft.block.state.IBlockState state) {
		checkEnchantmentEffects(aStack);
		if (mToolStrength <= 1 || !isEffectiveAgainst(state) || (GT_ModHandler.isElectricItem(aStack) && !GT_ModHandler.canUseElectricItem(aStack, mEUperBrokenBlock < 0 ? getDamagePerBlockBreak() * 1000 : mEUperBrokenBlock))) {
			return 1.0F;
		}
		return mToolStrength;
	}
    
    public float getDigSpeed(ItemStack aStack, Block aBlock, int aMeta) {
		return getDestroySpeed(aStack, aBlock.getStateFromMeta(aMeta == -1 ? 0 : aMeta));
    }

	@Override
	public boolean onBlockDestroyed(ItemStack aStack, World aWorld, net.minecraft.block.state.IBlockState state, net.minecraft.util.math.BlockPos pos, EntityLivingBase aPlayer) {
		GT_Utility.sendSoundToPlayers(aWorld, mBlockBreakSound, mBlockBreakSoundStrength, -1, pos.getX(), pos.getY(), pos.getZ());
		checkEnchantmentEffects(aStack);
		if (mToolStrength > 1 && state.getBlockHardness(aWorld, pos) != 0.0F) {
			GT_ModHandler.damageOrDechargeItem(aStack, getDamagePerBlockBreak(), mEUperBrokenBlock < 0 ? getDamagePerBlockBreak() * 1000 : mEUperBrokenBlock, aPlayer);
			checkEnchantmentEffects(aStack);
		}
		return true;
	}
    
    public final boolean onBlockDestroyed(ItemStack aStack, World aWorld, Block aBlock, int aX, int aY, int aZ, EntityLivingBase aPlayer) {
		return onBlockDestroyed(aStack, aWorld, aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)), new net.minecraft.util.math.BlockPos(aX, aY, aZ), aPlayer);
    }
    
    public final boolean doesContainerItemLeaveCraftingGrid(ItemStack aStack) {
        return false;
    }
    
	public boolean canProvideEnergy(ItemStack aStack) {
		return false;
	}
	
	public Item getChargedItem(ItemStack aStack) {
		return mChargedGTID < 0 ? this : GregTech_API.sItemList[mChargedGTID];
	}
	
	public Item getEmptyItem(ItemStack aStack) {
		if (GT_ModHandler.isElectricItem(aStack)) return this;
		return mDisChargedGTID < 0 ? this : GregTech_API.sItemList[mDisChargedGTID];
	}
	
	public final double getMaxCharge(ItemStack aStack) {
		return getMaxDamage() * 1000.0D;
	}
	
	@Override
	public final int getTier(ItemStack aStack) {
		return mTier;
	}
	
	public final double getTransferLimit(ItemStack aStack) {
		return Math.pow(2, mTier) * 128;
	}
}