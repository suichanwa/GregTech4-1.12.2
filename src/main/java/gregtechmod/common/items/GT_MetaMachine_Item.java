package gregtechmod.common.items;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.util.GT_LanguageManager;
import gregtechmod.common.blocks.GT_BlockMetaID_Machine;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GT_MetaMachine_Item extends ItemBlock {
	public String[] mString0 = new String[GregTech_API.MAXIMUM_METATILE_IDS],
			mString1 = new String[GregTech_API.MAXIMUM_METATILE_IDS],
			mString2 = new String[GregTech_API.MAXIMUM_METATILE_IDS],
			mString3 = new String[GregTech_API.MAXIMUM_METATILE_IDS],
			mString4 = new String[GregTech_API.MAXIMUM_METATILE_IDS],
			mString5 = new String[GregTech_API.MAXIMUM_METATILE_IDS],
			mString6 = new String[GregTech_API.MAXIMUM_METATILE_IDS];

	public GT_MetaMachine_Item(Block block) {
		super(block);
		setMaxDamage(0);
		setHasSubtypes(true);
		setUnlocalizedName(GT_LanguageManager.mNameList1[0]);
		setCreativeTab(GregTech_API.TAB_GREGTECH);
	}

	@Override
	public int getMetadata(int damage) {
		return damage & 15;
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		short damage = (short) stack.getItemDamage();
		if (damage < 0 || damage >= GregTech_API.MAXIMUM_METATILE_IDS) return "";
		if (damage < 16) return getUnlocalizedName() + "." + GT_LanguageManager.mNameList1[damage];
		if (GregTech_API.mMetaTileList[damage] != null) return "metatileentity." + GregTech_API.mMetaTileList[damage].getMetaName();
		return "null";
	}

	@Override
	public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, IBlockState newState) {
		short damage = (short) stack.getItemDamage();
		if (stack.getItemDamage() > 15) {
			if (GregTech_API.mMetaTileList[damage] == null) return false;
			IBlockState placed = this.block.getDefaultState().withProperty(GT_BlockMetaID_Machine.META, Integer.valueOf(GregTech_API.mMetaTileList[damage].getTileEntityBaseType() & 15));
			if (!world.setBlockState(pos, placed, 3)) return false;
			TileEntity tile = world.getTileEntity(pos);
			if (tile instanceof IGregTechTileEntity) {
				IGregTechTileEntity machine = (IGregTechTileEntity) tile;
				machine.setInitialValuesAsNBT(stack.getTagCompound() != null && machine.isServerSide() ? stack.getTagCompound() : null, damage);
				if (player != null) machine.setOwnerName(player.getName());
			}
		} else if (!world.setBlockState(pos, this.block.getDefaultState().withProperty(GT_BlockMetaID_Machine.META, Integer.valueOf(damage & 15)), 3)) {
			return false;
		}
		if (world.getBlockState(pos).getBlock() == this.block) {
			this.block.onBlockPlacedBy(world, pos, world.getBlockState(pos), player, stack);
		}
		return true;
	}
}
