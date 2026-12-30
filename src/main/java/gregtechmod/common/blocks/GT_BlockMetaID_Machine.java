package gregtechmod.common.blocks;

import java.util.ArrayList;
import java.util.Random;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.GT_Config;
import gregtechmod.api.util.GT_Log;
import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import gregtechmod.api.interfaces.IMetaTileEntity;
import gregtechmod.api.interfaces.ICoverable;
import gregtechmod.common.GT_FluidRegistry;
import net.minecraftforge.fluids.Fluid;
import gregtechmod.api.interfaces.IDebugableBlock;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.interfaces.IHasInventory;
import gregtechmod.api.metatileentity.BaseMetaPipeEntity;
import gregtechmod.api.metatileentity.BaseMetaTileEntity;
import gregtechmod.api.metatileentity.BaseTileEntity;
import gregtechmod.api.util.GT_Utility;
import gregtechmod.common.items.GT_MetaItem_Component;
import gregtechmod.common.tileentities.deprecated.GT_TileEntityMetaID_Machine;
import gregtechmod.common.tileentities.deprecated.GT_TileEntity_ComputerCube;
import gregtechmod.common.tileentities.deprecated.GT_TileEntity_PlayerDetector;
import gregtechmod.common.tileentities.deprecated.GT_TileEntity_Sonictron;
import gregtechmod.common.tileentities.deprecated.TileEntitySuperconductor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import gregtechmod.compat.net.minecraftforge.common.util.ForgeDirection;

/**
 * Machine block. Metadata stays 0-15. Icons are registered on the client texture stitch.
 */
public class GT_BlockMetaID_Machine extends BlockContainer implements IDebugableBlock {
	public static final PropertyInteger META = PropertyInteger.create("meta", 0, 15);
	public static gregtechmod.compat.net.minecraft.util.IIcon[] mIcons = new gregtechmod.compat.net.minecraft.util.IIcon[420];

	@net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
	public void registerBlockIcons(IIconRegister aIconRegister) {
		GregTech_API.FAIL_ICON = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system ? "troll" : getUnlocalizedName() + "/failed"));
		
		mIcons[   0] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine");
		mIcons[   2] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_logo");
		
		mIcons[  11] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_uum");
		mIcons[  12] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_lesu");
		mIcons[  13] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_lesu_lv_out");
		mIcons[  14] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_lesu_mv_out");
		mIcons[  15] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_lesu_hv_out");
		
		mIcons[  30] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_matterfab");
		mIcons[  31] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_matterfab_active");
		
		mIcons[  70] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_grinder");
		mIcons[  71] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_connector");
		mIcons[  72] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_fire");
		mIcons[  73] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_implosion");
		mIcons[  74] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_itnt");
		mIcons[  75] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_saw");
		mIcons[  76] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_water");
		mIcons[  77] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_ice");
		mIcons[  78] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_oil");
		
		mIcons[ 109] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pump");
		mIcons[ 110] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_miningpipe");
		mIcons[ 111] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_vent_rotating");
		mIcons[ 112] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_green");
		mIcons[ 113] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_red");
		mIcons[ 114] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_crafting");
		mIcons[ 115] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_cobblegen");
		mIcons[ 116] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_blue");
		mIcons[ 117] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_yellow");
		mIcons[ 118] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_cropharvesting");
		mIcons[ 119] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_scrapbox");
		mIcons[ 120] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_green_redstone");
		mIcons[ 121] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_red_redstone");
		mIcons[ 122] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_crafting_redstone");
		mIcons[ 123] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_cobblegen_redstone");
		mIcons[ 124] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_blue_redstone");
		mIcons[ 125] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_yellow_redstone");
		mIcons[ 126] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_cropharvesting_redstone");
		mIcons[ 127] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_scrapbox_redstone");
		
		mIcons[ 212] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_magenta");
		mIcons[ 213] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_cyan");
		
		mIcons[ 220] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_magenta_redstone");
		mIcons[ 221] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pipe_cyan_redstone");
		
		mIcons[ 258] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_vent");
		
		mIcons[ 270] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_teleporter");
		mIcons[ 271] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_teleporter_active");
		
		mIcons[ 308] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_pump_side");
		mIcons[ 310] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_mv_out");
		mIcons[ 312] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_dimensional");
		
		mIcons[ 128] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_back");
		mIcons[ 129] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_back");
		mIcons[ 130] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_back");
		mIcons[ 131] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_back");
		mIcons[ 132] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_back");
		mIcons[ 133] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_back");
		mIcons[ 134] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_back");
		mIcons[ 135] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_back");
		mIcons[ 136] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_back_redstone");
		mIcons[ 137] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_back_redstone");
		mIcons[ 138] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_back_redstone");
		mIcons[ 139] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_back_redstone");
		mIcons[ 140] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_back_redstone");
		mIcons[ 141] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_back_redstone");
		mIcons[ 142] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_back_redstone");
		mIcons[ 143] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_back_redstone");
		mIcons[ 144] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_right");
		mIcons[ 145] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_right");
		mIcons[ 146] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_right");
		mIcons[ 147] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_right");
		mIcons[ 148] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_right");
		mIcons[ 149] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_right");
		mIcons[ 150] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_right");
		mIcons[ 151] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_right");
		mIcons[ 152] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_right_redstone");
		mIcons[ 153] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_right_redstone");
		mIcons[ 154] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_right_redstone");
		mIcons[ 155] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_right_redstone");
		mIcons[ 156] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_right_redstone");
		mIcons[ 157] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_right_redstone");
		mIcons[ 158] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_right_redstone");
		mIcons[ 159] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_right_redstone");
		mIcons[ 160] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_down");
		mIcons[ 161] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_down");
		mIcons[ 162] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_down");
		mIcons[ 163] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_down");
		mIcons[ 164] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_down");
		mIcons[ 165] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_down");
		mIcons[ 166] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_down");
		mIcons[ 167] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_down");
		mIcons[ 168] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_down_redstone");
		mIcons[ 169] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_down_redstone");
		mIcons[ 170] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_down_redstone");
		mIcons[ 171] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_down_redstone");
		mIcons[ 172] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_down_redstone");
		mIcons[ 173] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_down_redstone");
		mIcons[ 174] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_down_redstone");
		mIcons[ 175] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_down_redstone");
		mIcons[ 176] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_left");
		mIcons[ 177] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_left");
		mIcons[ 178] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_left");
		mIcons[ 179] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_left");
		mIcons[ 180] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_left");
		mIcons[ 181] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_left");
		mIcons[ 182] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_left");
		mIcons[ 183] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_left");
		mIcons[ 184] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_left_redstone");
		mIcons[ 185] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_left_redstone");
		mIcons[ 186] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_left_redstone");
		mIcons[ 187] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_left_redstone");
		mIcons[ 188] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_left_redstone");
		mIcons[ 189] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_left_redstone");
		mIcons[ 190] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_left_redstone");
		mIcons[ 191] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_left_redstone");
		mIcons[ 192] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_up");
		mIcons[ 193] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_up");
		mIcons[ 194] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_up");
		mIcons[ 195] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_up");
		mIcons[ 196] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_up");
		mIcons[ 197] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_up");
		mIcons[ 198] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_up");
		mIcons[ 199] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_up");
		mIcons[ 200] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_translocator_up_redstone");
		mIcons[ 201] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advtranslocator_up_redstone");
		mIcons[ 202] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_buffer_up_redstone");
		mIcons[ 203] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_largebuffer_up_redstone");
		mIcons[ 204] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_advbuffer_up_redstone");
		mIcons[ 205] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_inserter_up_redstone");
		mIcons[ 206] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_sorter_up_redstone");
		mIcons[ 207] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_regulator_up_redstone");
		
		mIcons[ 390] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_back");
		mIcons[ 391] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_right");
		mIcons[ 392] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_down");
		mIcons[ 393] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_left");
		mIcons[ 394] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_up");
		mIcons[ 395] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_back_redstone");
		mIcons[ 396] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_right_redstone");
		mIcons[ 397] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_down_redstone");
		mIcons[ 398] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_left_redstone");
		mIcons[ 399] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_filter_up_redstone");
		
		mIcons[   4] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_square");
		mIcons[   6] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_lightning");
		mIcons[   7] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_crafting");
		mIcons[   8] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_logo");
		mIcons[  23] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_grid");
		mIcons[  24] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_grid_active");
		mIcons[  45] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_scanning");
		mIcons[  46] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_radioactive");
		mIcons[  47] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen");
		mIcons[  48] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_random1");
		mIcons[  49] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_random2");
		mIcons[  50] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_random3");
		mIcons[  55] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_data");
		mIcons[  63] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_text");
		mIcons[  68] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_inactive");
		mIcons[  69] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_active");
		mIcons[ 313] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/adv_machine_screen_frequency");
		
		mIcons[  16] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_adv_machine");
		mIcons[  17] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_adv_machine_hv_out");
		mIcons[  18] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_adv_machine_ev_out");
		mIcons[  19] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_adv_machine_glass");
		mIcons[  20] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_adv_machine_glass_yellow");
		mIcons[  21] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_adv_machine_rod");
		mIcons[  22] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_adv_machine_dimensional");
		mIcons[ 311] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_adv_machine_qev_out");
		
		mIcons[  29] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top");
		mIcons[  37] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_screen_data");
		mIcons[  41] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_centrifuge");
		mIcons[  42] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_centrifuge_active1");
		mIcons[  43] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_centrifuge_active2");
		mIcons[  44] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_centrifuge_active3");
		mIcons[  52] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_redstone_main_off");
		mIcons[  53] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_redstone_main_on");
		mIcons[  57] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_redstone_off");
		mIcons[  58] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_redstone_on");
		mIcons[  79] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_pipe");
		mIcons[  80] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_dieselmotor");
		mIcons[  81] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_turbine");
		mIcons[  83] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_glass");
		mIcons[  84] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_glass_orange");
		mIcons[  85] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_glass_gauge");
		mIcons[  86] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_glass_cyan");
		mIcons[  87] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_glass_magenta");
		mIcons[  88] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_glass_yellow");
		mIcons[  89] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_dragonegg");
		mIcons[  90] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_crystal_cyan");
		mIcons[  91] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_crystal_yellow");
		mIcons[  92] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_crystal");
		mIcons[ 228] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_macerator");
		mIcons[ 229] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_macerator_active");
		mIcons[ 230] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_gauge");
		mIcons[ 231] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_gauge_green");
		mIcons[ 232] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_recycler");
		mIcons[ 233] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_recycler_active");
		mIcons[ 234] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_gauge_brown");
		mIcons[ 235] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_wiremill");
		mIcons[ 236] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_wiremill_active");
		mIcons[ 237] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_circuitry");
		mIcons[ 259] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_vent_rotating");
		mIcons[ 272] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_mv_out");
		mIcons[ 273] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_hv_out");
		mIcons[ 274] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_ev_out");
		mIcons[ 275] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_lv_in");
		mIcons[ 276] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_mv_in");
		mIcons[ 277] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_hv_in");
		mIcons[ 278] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_ev_in");
		mIcons[ 279] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_muffler");
		mIcons[ 281] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_dieselmotor_active");
		mIcons[ 282] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_lv_out");
		mIcons[ 296] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_gear");
		mIcons[ 297] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_gear_active");
		mIcons[ 302] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_dieselmotor2");
		mIcons[ 303] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_dieselmotor2_active");
		mIcons[ 405] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_extruder");
	    mIcons[ 406] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_top_extruder_active");
		
		mIcons[  32] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_bottom");
		mIcons[  38] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_bottom_pipe");
		mIcons[  54] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_bottom_redstone_main_off");
		mIcons[  56] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_bottom_redstone_main_on");
		mIcons[  59] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_bottom_redstone_off");
		mIcons[  60] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_bottom_redstone_on");
		mIcons[  82] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_bottom_turbine");
		mIcons[ 298] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_bottom_gear");
		mIcons[ 299] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_bottom_gear_active");
		
		mIcons[   1] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_microwave");
		mIcons[   5] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_microwave_active");
		mIcons[  25] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_centrifuge");
		mIcons[  26] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_centrifuge_active1");
		mIcons[  27] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_centrifuge_active2");
		mIcons[  28] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_centrifuge_active3");
		mIcons[  33] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_printer");
		mIcons[  34] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_printer_active");
		mIcons[  36] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_pipe");
		mIcons[  40] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side");
		mIcons[  61] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_redstone_off");
		mIcons[  62] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_redstone_on");
		mIcons[  64] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_electrolyzer");
		mIcons[  65] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_electrolyzer_active");
		mIcons[  66] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_chemical");
		mIcons[  67] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_chemical_active");
		mIcons[  93] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_redstone_main_off");
		mIcons[  94] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_redstone_main_on");
		mIcons[ 214] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_safe");
		mIcons[ 215] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_compartment");
		mIcons[ 216] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_shelf");
		mIcons[ 217] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_shelf_paper");
		mIcons[ 218] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_shelf_books");
		mIcons[ 219] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_shelf_cans");
		
		mIcons[ 222] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_desk");
		mIcons[ 223] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_cabinet");
		mIcons[ 224] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_controlpanel");
		mIcons[ 225] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_controlpanel_active");
		mIcons[ 226] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_gauge_red");
		mIcons[ 227] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_gauge_green");
		mIcons[ 238] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_bender");
		mIcons[ 239] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_bender_active");
		mIcons[ 240] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_pump");
		mIcons[ 241] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_pump_active");
		mIcons[ 242] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_gauge");
		mIcons[ 243] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_gauge_blue");
		mIcons[ 244] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_macerator");
		mIcons[ 245] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_macerator_active");
		mIcons[ 246] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_extractor");
		mIcons[ 247] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_extractor_active");
		mIcons[ 248] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_compressor");
		mIcons[ 249] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_compressor_active");
		mIcons[ 250] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_furnace");
		mIcons[ 251] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_furnace_active");
		mIcons[ 252] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_alloysmelter");
		mIcons[ 253] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_alloysmelter_active");
		mIcons[ 254] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_canner");
		mIcons[ 255] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_canner_active");
		mIcons[ 256] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_pulverizer");
		mIcons[ 257] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_pulverizer_active");
		mIcons[ 294] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_maintenance");
		mIcons[ 295] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_maintenance_ducttape");
		mIcons[ 300] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_gear");
		mIcons[ 301] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_gear_active");
		mIcons[ 304] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_lathe");
		mIcons[ 305] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_lathe_active");
		mIcons[ 306] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_cutter");
		mIcons[ 307] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_cutter_active");
		mIcons[ 309] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_tradomat");
	    mIcons[ 407] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_extruder");
	    mIcons[ 408] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/machine_side_extruder_active");
		
		mIcons[  96] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_0");
		mIcons[  97] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_1");
		mIcons[  98] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_2");
		mIcons[  99] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_3");
		mIcons[ 100] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_4");
		mIcons[ 101] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_5");
		mIcons[ 102] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_6");
		mIcons[ 103] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_7");
		mIcons[ 104] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_8");
		mIcons[ 105] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_9");
		mIcons[ 106] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_10");
		mIcons[ 107] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_11");
		mIcons[ 108] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/superconductor_in");
		
		mIcons[   9] = mIcons[   0];
		
		mIcons[  10] = aIconRegister.registerIcon("minecraft:planks_oak"); // wood
		mIcons[ 208] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/wood_shelf");
		mIcons[ 209] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/wood_shelf_paper");
		mIcons[ 210] = aIconRegister.registerIcon("minecraft:bookshelf"); // wood_shelf_books
		mIcons[ 211] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/wood_shelf_cans");
		
		mIcons[  35] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/audio_out_active");
		mIcons[  39] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/audio_out");
		mIcons[ 293] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/audio");
		
		mIcons[ 291] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/lamp_off");
		mIcons[ 292] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/lamp_on");
		
		mIcons[  51] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover");
		mIcons[  95] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_noredstone");
		mIcons[ 260] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_emitter");
		mIcons[ 261] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_controller");
		mIcons[ 262] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_eumeter");
		mIcons[ 263] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_conveyor");
		mIcons[ 264] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_receiver_in");
		mIcons[ 265] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_receiver_out");
		mIcons[ 266] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_transmitter_in");
		mIcons[ 267] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_transmitter_out");
		mIcons[ 268] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_conductor");
		mIcons[ 269] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_signalizer");
		mIcons[ 280] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_valve");
		mIcons[ 283] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_itemvalve");
		mIcons[ 284] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_drain");
		mIcons[ 285] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_solar_0");
		mIcons[ 286] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_itemmeter");
		mIcons[ 287] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_redstone_liquidmeter");
		mIcons[ 288] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_datacircuit");
		mIcons[ 289] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_energycircuit");
		mIcons[ 290] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/cover_crafting");
		
		// Machine -> Bronze Modulation = Colorize 30, 100, -40
		
		mIcons[ 314] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_top");
		mIcons[ 317] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_top_crafting");
		mIcons[ 328] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_top_macerator");
		mIcons[ 329] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_top_macerator_active");
		mIcons[ 344] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_top_pipe");
		
		mIcons[ 315] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_bottom");
		mIcons[ 335] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_bottom_alloysmelter");
		mIcons[ 339] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_bottom_furnace");
		mIcons[ 345] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_bottom_pipe");
		
		mIcons[ 316] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side");
		mIcons[ 318] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_desk");
		mIcons[ 319] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_cabinet");
		mIcons[ 320] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_compartment");
		mIcons[ 326] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_macerator");
		mIcons[ 327] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_macerator_active");
		mIcons[ 330] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_furnace");
		mIcons[ 331] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_furnace_active");
		mIcons[ 338] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_furnace_side");
		mIcons[ 332] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_alloysmelter");
		mIcons[ 333] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_alloysmelter_active");
		mIcons[ 334] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_alloysmelter_side");
		mIcons[ 336] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_hammer");
		mIcons[ 337] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_hammer_active");
		mIcons[ 340] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_compressor");
		mIcons[ 341] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_compressor_active");
		mIcons[ 342] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_extractor");
		mIcons[ 343] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_extractor_active");
		mIcons[ 346] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_pipe");
		mIcons[ 347] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_blastfurnace");
		mIcons[ 348] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_side_blastfurnace_active");
		
		mIcons[ 321] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_boiler_side");
		mIcons[ 322] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_boiler_top");
		mIcons[ 323] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_boiler_bottom");
		mIcons[ 324] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_boiler_front");
		mIcons[ 325] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/bronze_boiler_front_active");
		
		mIcons[ 349] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_boiler_side");
		mIcons[ 350] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_boiler_top");
		mIcons[ 351] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_boiler_bottom");
		mIcons[ 352] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_boiler_front");
		mIcons[ 353] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_boiler_front_active");
		
		mIcons[ 354] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_top");
		mIcons[ 357] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_top_pipe");
		
		mIcons[ 355] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_bottom");
		mIcons[ 358] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_bottom_pipe");
		mIcons[ 363] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_bottom_furnace");
		
		mIcons[ 356] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_side");
		mIcons[ 359] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_side_pipe");
		mIcons[ 360] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_side_furnace");
		mIcons[ 361] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_side_furnace_active");
		mIcons[ 362] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/steel_side_furnace_side");
		
		mIcons[   3] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/frame_iron");
	    mIcons[ 387] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/frame_aluminium");
	    mIcons[ 388] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/frame_steel");
	    mIcons[ 389] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/frame_stainlesssteel");
	    mIcons[ 400] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/frame_tungstensteel");
	    mIcons[ 368] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/concrete_foam");
	    mIcons[ 369] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/concrete_white");
		
		mIcons[ 364] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_bronze");
		mIcons[ 365] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_bronze_connected");
		mIcons[ 366] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_steel");
		mIcons[ 367] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_steel_connected");
		mIcons[ 370] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_brass");
		mIcons[ 371] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_brass_connected");
		mIcons[ 372] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_bronze_connected_large");
		mIcons[ 373] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_steel_connected_large");
		mIcons[ 374] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_brass_connected_large");
		mIcons[ 375] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_electrum");
		mIcons[ 376] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_electrum_connected");
		mIcons[ 377] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_electrum_connected_large");
		mIcons[ 378] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_stainlesssteel");
		mIcons[ 379] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_stainlesssteel_connected");
		mIcons[ 380] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_stainlesssteel_connected_large");
		mIcons[ 381] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_tungstensteel");
		mIcons[ 382] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_tungstensteel_connected");
		mIcons[ 383] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_tungstensteel_connected_large");
		mIcons[ 384] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_platinum");
	    mIcons[ 385] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_platinum_connected");
	    mIcons[ 386] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_platinum_connected_large");
	    mIcons[ 401] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_bronze_connected_small");
	    mIcons[ 402] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_steel_connected_small");
	    mIcons[ 403] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_stainlesssteel_connected_small");
	    mIcons[ 404] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/pipe_tungstensteel_connected_small");
	    mIcons[ 409] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_voltage_charger_bottom");
	    mIcons[ 410] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_voltage_charger_side");
	    mIcons[ 411] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_voltage_charger_top");
	    mIcons[ 412] = aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + getUnlocalizedName() + "/high_voltage_charger_top_active");
		
	    if (GregTech_API.sPostloadFinished) {
	    	GT_Log.log.info("Setting up Icon Register for Blocks");
			GregTech_API.sBlockIcons = aIconRegister;
			
			GT_Log.log.info("Registering MetaTileEntity specific Textures");
			for (IMetaTileEntity tMetaTileEntity : GregTech_API.mMetaTileList) {
				try {
					if (tMetaTileEntity != null) tMetaTileEntity.registerIcons(aIconRegister);
				} catch(Throwable e) {
					GT_Log.log.catching(e);
				}
			}
			
			GT_Log.log.info("Loading Fluid Icons");
	    	for (Fluid tFluid : GT_FluidRegistry.sFluids) {
	    		aIconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + "fluids/" + tFluid.getUnlocalizedName());
	    	}
	    	
	    	GT_Log.log.info("Starting Cover Load Phase Clientside");
	    	for (Runnable tRunnable : GregTech_API.sGTCoverload) {
	    		try {
	    			tRunnable.run();
	    		} catch(Throwable e) {
	    			GT_Log.log.catching(e);
	    		}
	    	}
	    	
	    	GT_Log.log.info("Starting Block Icon Load Phase Clientside");
	    	for (Runnable tRunnable : GregTech_API.sGTBlockIconload) {
	    		try {
	    			tRunnable.run();
	    		} catch(Throwable e) {
	    			GT_Log.log.catching(e);
	    		}
	    	}
	    	
			if (GregTech_API.DEBUG_MODE) {
				GT_Log.log.debug("Dumping out free spaces in the Machine Icon List: ");
				for (int i = 0; i < mIcons.length; i++) if (mIcons[i] == null) GT_Log.log.debug("Free Machine-Icon-ID at: " + i);
			}
	    }
	}

	public GT_BlockMetaID_Machine() {
		super(new GT_MachineMaterial());
		setHardness(10.0F);
		setResistance(10.0F);
		setUnlocalizedName("BlockMetaID_Machine");
		setSoundType(SoundType.METAL);
		setCreativeTab(GregTech_API.TAB_GREGTECH);
		setDefaultState(this.blockState.getBaseState().withProperty(META, Integer.valueOf(0)));
		for (int i = 0; i < 16; i++) setHarvestLevel("wrench", 1, getStateFromMeta(i));
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new net.minecraftforge.common.property.ExtendedBlockState(this, new net.minecraft.block.properties.IProperty[]{META}, new net.minecraftforge.common.property.IUnlistedProperty[]{gregtechmod.common.render.GT_IconState.ICONS, gregtechmod.common.render.GT_IconState.PIPE_INFO});
	}

	@Override
	public net.minecraft.util.BlockRenderLayer getBlockLayer() {
		return net.minecraft.util.BlockRenderLayer.CUTOUT_MIPPED;
	}

	@Override
	public net.minecraft.util.math.AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseMetaPipeEntity) {
			BaseMetaPipeEntity pipe = (BaseMetaPipeEntity) tile;
			float thickness = pipe.getThickNess();
			if ((pipe.mConnections & 192) != 0 || thickness >= 1.0F || thickness <= 0.0F) return FULL_BLOCK_AABB;
			float sp = (1.0F - thickness) * 0.5F;
			int conn = pipe.mConnections & 63;
			float minX = (conn & (1 << 4)) != 0 ? 0.0F : sp;
			float maxX = (conn & (1 << 5)) != 0 ? 1.0F : 1.0F - sp;
			float minY = (conn & (1 << 0)) != 0 ? 0.0F : sp;
			float maxY = (conn & (1 << 1)) != 0 ? 1.0F : 1.0F - sp;
			float minZ = (conn & (1 << 2)) != 0 ? 0.0F : sp;
			float maxZ = (conn & (1 << 3)) != 0 ? 1.0F : 1.0F - sp;
			return new net.minecraft.util.math.AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
		}
		return FULL_BLOCK_AABB;
	}

	@Override
	public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, net.minecraft.util.math.AxisAlignedBB entityBox, java.util.List<net.minecraft.util.math.AxisAlignedBB> collidingBoxes, @javax.annotation.Nullable Entity entity, boolean isActualState) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseMetaPipeEntity) {
			BaseMetaPipeEntity pipe = (BaseMetaPipeEntity) tile;
			float thickness = pipe.getThickNess();
			if ((pipe.mConnections & 192) == 0 && thickness > 0.0F && thickness < 1.0F) {
				float sp = (1.0F - thickness) * 0.5F;
				float hi = 1.0F - sp;
				int conn = pipe.mConnections & 63;
				addCollisionBoxToList(pos, entityBox, collidingBoxes, new net.minecraft.util.math.AxisAlignedBB(sp, sp, sp, hi, hi, hi));
				if ((conn & (1 << 0)) != 0) addCollisionBoxToList(pos, entityBox, collidingBoxes, new net.minecraft.util.math.AxisAlignedBB(sp, 0.0F, sp, hi, sp, hi));
				if ((conn & (1 << 1)) != 0) addCollisionBoxToList(pos, entityBox, collidingBoxes, new net.minecraft.util.math.AxisAlignedBB(sp, hi, sp, hi, 1.0F, hi));
				if ((conn & (1 << 2)) != 0) addCollisionBoxToList(pos, entityBox, collidingBoxes, new net.minecraft.util.math.AxisAlignedBB(sp, sp, 0.0F, hi, hi, sp));
				if ((conn & (1 << 3)) != 0) addCollisionBoxToList(pos, entityBox, collidingBoxes, new net.minecraft.util.math.AxisAlignedBB(sp, sp, hi, hi, hi, 1.0F));
				if ((conn & (1 << 4)) != 0) addCollisionBoxToList(pos, entityBox, collidingBoxes, new net.minecraft.util.math.AxisAlignedBB(0.0F, sp, sp, sp, hi, hi));
				if ((conn & (1 << 5)) != 0) addCollisionBoxToList(pos, entityBox, collidingBoxes, new net.minecraft.util.math.AxisAlignedBB(hi, sp, sp, 1.0F, hi, hi));
				return;
			}
		}
		super.addCollisionBoxToList(state, world, pos, entityBox, collidingBoxes, entity, isActualState);
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		return getDefaultState().withProperty(META, Integer.valueOf(meta & 15));
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(META).intValue();
	}

	@Override
	public net.minecraft.util.EnumBlockRenderType getRenderType(IBlockState state) {
		return net.minecraft.util.EnumBlockRenderType.MODEL;
	}

	@Override
	public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseMetaTileEntity) {
			if (((BaseMetaTileEntity) tile).privateAccess()) return -1;
			if (((BaseMetaTileEntity) tile).unbreakable()) return -1;
		}
		if (tile instanceof GT_TileEntityMetaID_Machine && ((GT_TileEntityMetaID_Machine) tile).ownerControl()) return -1;
		return super.getBlockHardness(state, world, pos);
	}

	@Override
	public float getPlayerRelativeBlockHardness(IBlockState state, EntityPlayer player, World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseMetaTileEntity) {
			if (((BaseMetaTileEntity) tile).privateAccess()) return -1;
			if (((BaseMetaTileEntity) tile).unbreakable()) return -1;
		}
		if (tile instanceof GT_TileEntityMetaID_Machine && ((GT_TileEntityMetaID_Machine) tile).ownerControl()) return -1;
		return super.getPlayerRelativeBlockHardness(state, player, world, pos);
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile == null || player.isSneaking()) return false;
		int side = facing == null ? 0 : facing.getIndex();
		if (tile instanceof GT_TileEntityMetaID_Machine) {
			if (world.isRemote) return true;
			GT_TileEntityMetaID_Machine machine = (GT_TileEntityMetaID_Machine) tile;
			return machine.isUseableByPlayer(player) && machine.openGUI(player, getMetaFromState(state));
		}
		if (tile instanceof IGregTechTileEntity) {
			IGregTechTileEntity machine = (IGregTechTileEntity) tile;
			if (world.isRemote) {
				if (machine.onRightclick(player, (byte) side, hitX, hitY, hitZ)) return true;
				// Prevent client-side block placement when opening a machine GUI with a block in hand.
				return !(machine instanceof gregtechmod.api.metatileentity.BaseMetaPipeEntity);
			}
			return machine.isUsableByPlayer(player) && machine.onRightclick(player, (byte) side, hitX, hitY, hitZ);
		}
		return false;
	}

	@Override
	public void onBlockClicked(World world, BlockPos pos, EntityPlayer player) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof IGregTechTileEntity) ((IGregTechTileEntity) tile).onLeftclick(player);
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, net.minecraft.util.math.RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
		TileEntity tile = world.getTileEntity(pos);
		int damage;
		if (tile instanceof IGregTechTileEntity) {
			damage = ((IGregTechTileEntity) tile).getMetaTileID();
		} else {
			int meta = getMetaFromState(state);
			damage = meta > 0 && meta < 16 ? meta : 0;
		}
		return new ItemStack(this, 1, damage);
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		if (GT_MetaItem_Component.instance == null) return;
		ItemStack stack = GT_MetaItem_Component.instance.getStack(22, 1);
		if (stack != null && !stack.isEmpty()) drops.add(stack);
	}

	@Override
	public void breakBlock(World world, BlockPos pos, IBlockState state) {
		dropItems(world, pos);
		GregTech_API.causeMachineUpdate(world, pos.getX(), pos.getY(), pos.getZ());
		super.breakBlock(world, pos, state);
	}

	private void dropItems(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (!(tile instanceof IGregTechTileEntity)) return;
		IGregTechTileEntity machine = (IGregTechTileEntity) tile;
		Random rand = new Random();
		for (int i = 0; i < machine.getSizeInventory(); i++) {
			ItemStack item = machine.getStackInSlot(i);
			if (item == null || item.isEmpty() || item.getCount() <= 0) continue;
			if (machine instanceof IHasInventory && !((IHasInventory) machine).isValidSlot(i)) continue;
			float rx = rand.nextFloat() * 0.8F + 0.1F;
			float ry = rand.nextFloat() * 0.8F + 0.1F;
			float rz = rand.nextFloat() * 0.8F + 0.1F;
			EntityItem entityItem = new EntityItem(world, pos.getX() + rx, pos.getY() + ry, pos.getZ() + rz, new ItemStack(item.getItem(), item.getCount(), item.getMetadata()));
			if (item.hasTagCompound()) entityItem.getItem().setTagCompound((NBTTagCompound) item.getTagCompound().copy());
			float factor = 0.05F;
			entityItem.motionX = rand.nextGaussian() * factor;
			entityItem.motionY = rand.nextGaussian() * factor + 0.2F;
			entityItem.motionZ = rand.nextGaussian() * factor;
			world.spawnEntity(entityItem);
			item.setCount(0);
			machine.setInventorySlotContents(i, null);
		}
	}

	@Override
	public boolean hasComparatorInputOverride(IBlockState state) {
		return true;
	}

	@Override
	public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof IGregTechTileEntity) return ((IGregTechTileEntity) tile).getComparatorValue((byte) 0);
		return 0;
	}

	@Override
	public boolean canProvidePower(IBlockState state) {
		return true;
	}

	@Override
	public int getWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
		if (side == null) return 0;
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof IGregTechTileEntity) return ((IGregTechTileEntity) tile).getOutputRedstoneSignal(GT_Utility.getOppositeSide(side.getIndex()));
		return 0;
	}

	@Override
	public int getStrongPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
		if (side == null) return 0;
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof IGregTechTileEntity) return ((IGregTechTileEntity) tile).getStrongOutputRedstoneSignal(GT_Utility.getOppositeSide(side.getIndex()));
		return 0;
	}

	@Override
	public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player, boolean willHarvest) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseTileEntity) ((BaseTileEntity) tile).onRemoved();
		if (GregTech_API.sMachineNonWrenchExplosions && (player == null || !player.capabilities.isCreativeMode)) {
			if (tile instanceof GT_TileEntityMetaID_Machine) ((GT_TileEntityMetaID_Machine) tile).doEnergyExplosion();
			else if (tile instanceof BaseMetaTileEntity) ((BaseMetaTileEntity) tile).doEnergyExplosion();
		}
		return world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
	}

	@Override
	public void dropBlockAsItemWithChance(World world, BlockPos pos, IBlockState state, float chance, int fortune) {
		if (world.isRemote || !GregTech_API.sMachineNonWrenchExplosions) return;
		TileEntity tile = world.getTileEntity(pos);
		if (tile != null && chance < 1.0F) {
			if (tile instanceof GT_TileEntityMetaID_Machine) ((GT_TileEntityMetaID_Machine) tile).doEnergyExplosion();
			else if (tile instanceof BaseMetaTileEntity) ((BaseMetaTileEntity) tile).doEnergyExplosion();
		} else {
			super.dropBlockAsItemWithChance(world, pos, state, chance, fortune);
		}
	}

	@Override
	public boolean canConnectRedstone(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
		return true;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isNormalCube(IBlockState state) {
		return false;
	}

	@Override
	public int getLightOpacity(IBlockState state, IBlockAccess world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseMetaTileEntity) return ((BaseMetaTileEntity) tile).getLightValue() == 0 ? 255 : 0;
		return getMetaFromState(state) == 0 ? 255 : 0;
	}

	@Override
	public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseMetaTileEntity) return ((BaseMetaTileEntity) tile).getLightValue();
		return 0;
	}

	@Override
	public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
		if (getMetaFromState(state) == 0) return true;
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof ICoverable && side != null) return ((ICoverable) tile).getCoverIDAtSide((byte) side.getIndex()) != 0;
		return false;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return createForMeta(meta);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return createForMeta(getMetaFromState(state));
	}

	public TileEntity createForMeta(int meta) {
		switch (meta) {
		case 0: return GregTech_API.constructBaseMetaTileEntity();
		case 1:
		case 2:
		case 3: return new BaseMetaPipeEntity();
		case 4: return new GT_TileEntity_ComputerCube();
		case 6: return new GT_TileEntity_Sonictron();
		case 12: return new TileEntitySuperconductor();
		case 13: return new GT_TileEntity_PlayerDetector();
		default: return null;
		}
	}

	@Override
	public float getExplosionResistance(World world, BlockPos pos, Entity exploder, Explosion explosion) {
		return 30.0F;
	}

	@Override
	public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
		ItemStack sample = new ItemStack(this, 1, 0);
		for (int i = 4; i < GregTech_API.mMetaTileList.length; ++i) {
			if (i < 16 && i != 13 && createForMeta(i) != null) items.add(new ItemStack(sample.getItem(), 1, i));
			else if (i > 15 && GregTech_API.mMetaTileList[i] != null) items.add(new ItemStack(sample.getItem(), 1, i));
		}
	}

	@Override
	public boolean canCreatureSpawn(IBlockState state, IBlockAccess world, BlockPos pos, EntityLiving.SpawnPlacementType type) {
		return false;
	}

	@Override
	public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
		TileEntity tile = world.getTileEntity(pos);
		if (!(tile instanceof IGregTechTileEntity)) return;
		IGregTechTileEntity machine = (IGregTechTileEntity) tile;
		if (placer == null) {
			machine.setFrontFacing((byte) 1);
			return;
		}
		int yaw = MathHelper.floor((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
		int pitch = Math.round(placer.rotationPitch);
		if (pitch >= 65 && machine.isValidFacing((byte) 1)) machine.setFrontFacing((byte) 1);
		else if (pitch <= -65 && machine.isValidFacing((byte) 0)) machine.setFrontFacing((byte) 0);
		else if (yaw == 0) machine.setFrontFacing((byte) 2);
		else if (yaw == 1) machine.setFrontFacing((byte) 5);
		else if (yaw == 2) machine.setFrontFacing((byte) 3);
		else if (yaw == 3) machine.setFrontFacing((byte) 4);
	}

	@Override
	public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseTileEntity) ((BaseTileEntity) tile).onPlaced();
		if (GregTech_API.isMachineBlock(this, getMetaFromState(state))) GregTech_API.causeMachineUpdate(world, pos.getX(), pos.getY(), pos.getZ());
	}

	@Override
	public ArrayList<String> getDebugInfo(EntityPlayer player, int x, int y, int z, int logLevel) {
		TileEntity tile = player.world.getTileEntity(new BlockPos(x, y, z));
		if (tile instanceof GT_TileEntityMetaID_Machine) return ((GT_TileEntityMetaID_Machine) tile).getDebugInfo(player, logLevel);
		if (tile instanceof BaseMetaTileEntity) return ((BaseMetaTileEntity) tile).getDebugInfo(player, logLevel);
		return null;
	}

	@Override
	public boolean recolorBlock(World world, BlockPos pos, EnumFacing side, EnumDyeColor color) {
		TileEntity tile = world.getTileEntity(pos);
		if (!(tile instanceof IGregTechTileEntity) || color == null) return false;
		IGregTechTileEntity machine = (IGregTechTileEntity) tile;
		byte dyed = (byte) ((~color.getDyeDamage()) & 15);
		if (machine.getColorization() == dyed) return false;
		machine.setColorization(dyed);
		return true;
	}

	@Override
	public int getFlammability(IBlockAccess world, BlockPos pos, EnumFacing face) {
		return 0;
	}

	@Override
	public boolean isFlammable(IBlockAccess world, BlockPos pos, EnumFacing face) {
		return GregTech_API.sMachineFlammable && getMetaFromState(world.getBlockState(pos)) == 0;
	}

	@Override
	public int getFireSpreadSpeed(IBlockAccess world, BlockPos pos, EnumFacing face) {
		return GregTech_API.sMachineFlammable && getMetaFromState(world.getBlockState(pos)) == 0 ? 100 : 0;
	}

	@Override
	public boolean isFireSource(World world, BlockPos pos, EnumFacing side) {
		return GregTech_API.sMachineFlammable && getMetaFromState(world.getBlockState(pos)) == 0;
	}

	@Override
	public void onNeighborChange(IBlockAccess world, BlockPos pos, BlockPos neighbor) {
		super.onNeighborChange(world, pos, neighbor);
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseTileEntity) ((BaseTileEntity) tile).onAdjacentBlockChange(neighbor.getX(), neighbor.getY(), neighbor.getZ());
	}

	public gregtechmod.compat.net.minecraft.util.IIcon getIcon(net.minecraft.world.IBlockAccess world, int x, int y, int z, int side) {
		net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
		int meta = getMetaFromState(world.getBlockState(pos));
		net.minecraft.tileentity.TileEntity tile = world.getTileEntity(pos);
		gregtechmod.compat.net.minecraft.util.IIcon icon = null;
		int index = -1;
		if (tile == null) {
			index = -2;
		} else if (tile instanceof gregtechmod.common.tileentities.deprecated.GT_TileEntityMetaID_Machine) {
			index = ((gregtechmod.common.tileentities.deprecated.GT_TileEntityMetaID_Machine) tile).getTexture(side, meta);
		} else if (tile instanceof gregtechmod.api.interfaces.IGregTechTileEntity) {
			gregtechmod.api.interfaces.IGregTechTileEntity machine = (gregtechmod.api.interfaces.IGregTechTileEntity) tile;
			if (machine.getMetaTileEntity() != null) {
				icon = machine.getTextureIcon((byte) side, (byte) meta);
				if (icon == null) index = machine.getTextureIndex((byte) side, (byte) meta);
			} else {
				index = -2;
			}
		} else if (tile instanceof gregtechmod.api.interfaces.ITexturesTileEntity) {
			gregtechmod.api.interfaces.ITexturesTileEntity texture = (gregtechmod.api.interfaces.ITexturesTileEntity) tile;
			icon = texture.getTextureIcon((byte) side, (byte) meta);
			if (icon == null) index = texture.getTextureIndex((byte) side, (byte) meta);
		} else {
			index = -2;
		}
		if (icon == null && index >= 0 && index < mIcons.length) icon = mIcons[index];
		if (gregtechmod.api.util.GT_Config.system || icon == null) icon = gregtechmod.api.GregTech_API.FAIL_ICON;
		return icon;
	}

	public gregtechmod.compat.net.minecraft.util.IIcon getIcon(int side, int meta) {
		if (meta < 0 || meta >= gregtechmod.api.GregTech_API.MAXIMUM_METATILE_IDS) return gregtechmod.api.GregTech_API.FAIL_ICON;
		gregtechmod.compat.net.minecraft.util.IIcon icon = null;
		int index = -1;
		try {
			if (meta == 12) {
				index = 103;
			} else if (meta > 0 && meta < 16) {
				net.minecraft.tileentity.TileEntity tile = createForMeta(meta);
				if (tile instanceof gregtechmod.common.tileentities.deprecated.GT_TileEntityMetaID_Machine) {
					index = ((gregtechmod.common.tileentities.deprecated.GT_TileEntityMetaID_Machine) tile).getTexture(side, meta);
				}
			} else if (gregtechmod.api.GregTech_API.mMetaTileList[meta] != null) {
				icon = gregtechmod.api.GregTech_API.mMetaTileList[meta].getTextureIcon((byte) side, (byte) 4, true, false);
				if (icon == null) index = gregtechmod.api.GregTech_API.mMetaTileList[meta].getTextureIndex((byte) side, (byte) 4, true, false);
			}
		} catch (Throwable ignored) {
			index = -2;
		}
		if (icon == null && index >= 0 && index < mIcons.length) icon = mIcons[index];
		if (gregtechmod.api.util.GT_Config.system || icon == null) icon = gregtechmod.api.GregTech_API.FAIL_ICON;
		return icon;
	}

	@Override
	public net.minecraft.block.state.IBlockState getExtendedState(net.minecraft.block.state.IBlockState state, net.minecraft.world.IBlockAccess world, net.minecraft.util.math.BlockPos pos) {
		return gregtechmod.common.render.GT_IconState.extend(this, state, world, pos);
	}

	@Override
	@net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
	public boolean addDestroyEffects(World world, BlockPos pos, net.minecraft.client.particle.ParticleManager manager) {
		return gregtechmod.client.GT_ModelEvents.addDestroyEffects(world, pos, manager);
	}

	@Override
	@net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
	public boolean addHitEffects(IBlockState state, World world, net.minecraft.util.math.RayTraceResult target, net.minecraft.client.particle.ParticleManager manager) {
		return gregtechmod.client.GT_ModelEvents.addHitEffects(state, world, target, manager);
	}
}
