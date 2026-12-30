package gregtechmod.api.items;
import net.minecraft.util.text.translation.I18n;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.*;

import java.util.List;

import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Extended by most Items, also used as a fallback Item, to prevent the accidental deletion when Errors occur.
 */
public class GT_Generic_Item extends Item {
	public IIcon mIcon;
	protected final String mTooltip;
	
	public GT_Generic_Item(String aUnlocalized, String aTooltipKey) {
		this.mTooltip = aTooltipKey;
		setUnlocalizedName(aUnlocalized);
		setCreativeTab(GregTech_API.TAB_GREGTECH);
	}
	
	public final GT_Generic_Item registerAtOreDict(Object aName, short aDamage) {
		GT_OreDictUnificator.registerOreLater(aName, new ItemStack(this, 1, aDamage));
		return this;
	}
	
	public final GT_Generic_Item registerAtOreDictWildcard(Object aName) {
		return registerAtOreDict(aName, GregTech_API.ITEM_WILDCARD_DAMAGE);
	}
	
	@SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister aIconRegister) {
		mIcon = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_ITEM + (GT_Config.system?"troll":getUnlocalizedName()));
    }
	
    public boolean doesSneakBypassUse(World aWorld, int aX, int aY, int aZ) {
        return true;
    }
	
    public IIcon getIconFromDamage(int par1) {
        return mIcon;
    }
	
	public int getTier(ItemStack aStack) {
		return 0;
	}
	
	@Override
    public void addInformation(ItemStack aStack, World aWorld, List<String> aList, ITooltipFlag aFlag) {
		boolean advanced = aFlag != null && aFlag.isAdvanced();
		if (getMaxDamage() > 0 && !getHasSubtypes() && advanced) aList.add((aStack.getMaxDamage() - getDamage(aStack)) + " / " + aStack.getMaxDamage());
	    if (GT_Utility.isStringValid(mTooltip)) aList.add(I18n.translateToLocal(mTooltip));
	    if (GT_ModHandler.isElectricItem(aStack)) aList.add(I18n.translateToLocalFormatted("item.electric.tier.tooltip", getTier(aStack)));
	    addAdditionalToolTips(aList, aStack);
	}
	
	@SideOnly(Side.CLIENT)
	protected void addAdditionalToolTips(List<String> aList, ItemStack aStack) {
	}

	/**
	 * 1.7 click callback. Subclasses override this. The 1.12 methods below forward to it.
	 */
	public boolean onItemUse(ItemStack aStack, EntityPlayer aPlayer, World aWorld, int aX, int aY, int aZ, int aSide, float hitX, float hitY, float hitZ) {
		return false;
	}

	public boolean onItemUseFirst(ItemStack aStack, EntityPlayer aPlayer, World aWorld, int aX, int aY, int aZ, int aSide, float hitX, float hitY, float hitZ) {
		return false;
	}

	public ItemStack onItemRightClick(ItemStack aStack, World aWorld, EntityPlayer aPlayer) {
		return aStack;
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem(hand);
		int side = facing == null ? 255 : facing.ordinal();
		boolean used = onItemUse(stack, player, world, pos.getX(), pos.getY(), pos.getZ(), side, hitX, hitY, hitZ);
		return used ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
	}

	@Override
	public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, EnumHand hand) {
		ItemStack stack = player.getHeldItem(hand);
		int face = side == null ? 255 : side.ordinal();
		boolean used = onItemUseFirst(stack, player, world, pos.getX(), pos.getY(), pos.getZ(), face, hitX, hitY, hitZ);
		return used ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		ItemStack stack = player.getHeldItem(hand);
		ItemStack result = onItemRightClick(stack, world, player);
		if (result == null) result = ItemStack.EMPTY;
		return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, result);
	}
}