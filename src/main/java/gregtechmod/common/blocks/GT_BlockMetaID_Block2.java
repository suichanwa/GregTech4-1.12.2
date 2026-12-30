package gregtechmod.common.blocks;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.GT_Config;
import gregtechmod.api.util.GT_OreDictUnificator;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GT_BlockMetaID_Block2 extends Block {

	public static IIcon[] mIcons = new IIcon[52];
	
	public GT_BlockMetaID_Block2() {
        super(Material.IRON);
        setDefaultState(this.blockState.getBaseState().withProperty(META, Integer.valueOf(0)));
        setHardness(3.0F);
        setResistance(10.0F);
        setUnlocalizedName("BlockMetaID_Block2");
        setSoundType(net.minecraft.block.SoundType.METAL);
		setCreativeTab(GregTech_API.TAB_GREGTECH);
		for (int i = 0; i < 16; i++) setHarvestLevel("pickaxe", 2, getStateFromMeta(i));
	}
	
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
    	for (int i = 0; i < mIcons.length; i++) mIcons[i] = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system ? "troll" : getUnlocalizedName() + "/" + i));
    	if (GregTech_API.sPostloadFinished) {
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateLead")			, mIcons[ 0]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateElectrum")		, mIcons[ 1]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateZinc")			, mIcons[ 2]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateOlivine")			, mIcons[ 3]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateGreenSapphire")	, mIcons[ 4]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("platePlatinum")		, mIcons[ 5]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateTungsten")		, mIcons[ 6]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateNickel")			, mIcons[ 7]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateTungstenSteel")	, mIcons[ 8]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateAlloyIridium")	, mIcons[ 9]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateInvar")			, mIcons[10]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateOsmium")			, mIcons[11]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateIridium")			, mIcons[12]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateDenseBronze")		, mIcons[13]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateGarnetYellow")	, mIcons[14]);
        	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateGarnetRed")		, mIcons[15]);
    	}
	}
	
	@Override
    public boolean isBeaconBase(IBlockAccess aWorld, net.minecraft.util.math.BlockPos pos, net.minecraft.util.math.BlockPos beacon) {
		int aX = pos.getX(), aY = pos.getY(), aZ = pos.getZ();
		int beaconX = beacon.getX(), beaconY = beacon.getY(), beaconZ = beacon.getZ();
        return !GregTech_API.isMachineBlock(this, gregtechmod.api.util.GT112.meta(aWorld, aX, aY, aZ));
    }
	
	@Override
	public void breakBlock(World aWorld, net.minecraft.util.math.BlockPos pos, net.minecraft.block.state.IBlockState state) {
		int aX = pos.getX(), aY = pos.getY(), aZ = pos.getZ();
		Block par5 = state.getBlock();
		int par6 = par5.getMetaFromState(state);
		if (GregTech_API.isMachineBlock(this, gregtechmod.api.util.GT112.meta(aWorld, aX, aY, aZ))) {
			GregTech_API.causeMachineUpdate(aWorld, aX, aY, aZ);
		}
	}
	
	@Override
    public void onBlockAdded(World aWorld, net.minecraft.util.math.BlockPos pos, net.minecraft.block.state.IBlockState state) {
		int aX = pos.getX(), aY = pos.getY(), aZ = pos.getZ();
		int meta = gregtechmod.api.util.GT112.meta(aWorld, aX, aY, aZ);
		if (GregTech_API.isMachineBlock(this, meta) || (GregTech_API.sMachineIDs.containsKey(this) && meta == 13)) {
			GregTech_API.causeMachineUpdate(aWorld, aX, aY, aZ);
		}
	}
    
	@Override
    public boolean canCreatureSpawn(net.minecraft.block.state.IBlockState state, IBlockAccess world, net.minecraft.util.math.BlockPos pos, net.minecraft.entity.EntityLiving.SpawnPlacementType type) {
		return false;
	}
	
	@Override
    public float getExplosionResistance(World world, net.minecraft.util.math.BlockPos pos, Entity par1Entity, net.minecraft.world.Explosion explosion) {
		int x = pos.getX(), y = pos.getY(), z = pos.getZ();
		if (world == null) return 0;
		Integer tMeta = gregtechmod.api.util.GT112.meta(world, x, y, z);
		if (tMeta ==  0) return  60.0F;
		if (tMeta ==  1) return  30.0F;
		if (tMeta ==  2) return  30.0F;
		if (tMeta ==  3) return  30.0F;
		if (tMeta ==  4) return  30.0F;
		if (tMeta ==  5) return  30.0F;
		if (tMeta ==  6) return 100.0F;
		if (tMeta ==  7) return  45.0F;
		if (tMeta ==  8) return 300.0F;
		if (tMeta ==  9) return 400.0F;
		if (tMeta == 10) return  60.0F;
		if (tMeta == 11) return 900.0F;
		if (tMeta == 12) return 600.0F;
		if (tMeta == 13) return  60.0F;
		if (tMeta == 14) return  30.0F;
		if (tMeta == 15) return  30.0F;
		return super.getExplosionResistance(world, pos, par1Entity, explosion);
    }
	
	@Override
    public float getBlockHardness(net.minecraft.block.state.IBlockState state, World world, net.minecraft.util.math.BlockPos pos) {
		int x = pos.getX(), y = pos.getY(), z = pos.getZ();
		if (world == null) return 0;
		Integer tMeta = gregtechmod.api.util.GT112.meta(world, x, y, z);
		if (tMeta ==  8) return 100.0F;
		if (tMeta ==  9) return 200.0F;
		if (tMeta == 13) return  10.0F;
        return 3.0F;
    }
	
    public IIcon getIcon(IBlockAccess aWorld, int xCoord, int yCoord, int zCoord, int aSide) {
        int tMeta = gregtechmod.api.util.GT112.meta(aWorld, xCoord, yCoord, zCoord);
		if ((tMeta != 8 && tMeta != 9 && tMeta != 13) || (xCoord == 0 && yCoord == 0 && zCoord == 0) || !GT_BlockMetaID_Block.mConnectedMachineTextures) return this.getIcon(aSide, tMeta);
        int tStartIndex=(tMeta==8?16:tMeta==9?28:40);
		
    	boolean[] tConnectedSides = {
    		gregtechmod.api.util.GT112.block(aWorld, xCoord, yCoord-1, zCoord) == this && gregtechmod.api.util.GT112.meta(aWorld, xCoord, yCoord-1, zCoord) == tMeta,
    		gregtechmod.api.util.GT112.block(aWorld, xCoord, yCoord+1, zCoord) == this && gregtechmod.api.util.GT112.meta(aWorld, xCoord, yCoord+1, zCoord) == tMeta,
    		gregtechmod.api.util.GT112.block(aWorld, xCoord+1, yCoord, zCoord) == this && gregtechmod.api.util.GT112.meta(aWorld, xCoord+1, yCoord, zCoord) == tMeta,
    		gregtechmod.api.util.GT112.block(aWorld, xCoord, yCoord, zCoord+1) == this && gregtechmod.api.util.GT112.meta(aWorld, xCoord, yCoord, zCoord+1) == tMeta,
    		gregtechmod.api.util.GT112.block(aWorld, xCoord-1, yCoord, zCoord) == this && gregtechmod.api.util.GT112.meta(aWorld, xCoord-1, yCoord, zCoord) == tMeta,
    		gregtechmod.api.util.GT112.block(aWorld, xCoord, yCoord, zCoord-1) == this && gregtechmod.api.util.GT112.meta(aWorld, xCoord, yCoord, zCoord-1) == tMeta
    	};
    	
    	switch (aSide) {
    	case 0:
    		if (tConnectedSides[0]) return mIcons[tStartIndex+7];
    		
    		if (tConnectedSides[4]&&tConnectedSides[5]&&tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+6];

    		if (!tConnectedSides[4]&&tConnectedSides[5]&&tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+2];
    		if (tConnectedSides[4]&&!tConnectedSides[5]&&tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+3];
    		if (tConnectedSides[4]&&tConnectedSides[5]&&!tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+4];
    		if (tConnectedSides[4]&&tConnectedSides[5]&&tConnectedSides[2]&&!tConnectedSides[3]) return mIcons[tStartIndex+5];

    		if (!tConnectedSides[4]&&!tConnectedSides[5]&&tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+8];
    		if (tConnectedSides[4]&&!tConnectedSides[5]&&!tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+9];
    		if (tConnectedSides[4]&&tConnectedSides[5]&&!tConnectedSides[2]&&!tConnectedSides[3]) return mIcons[tStartIndex+10];
    		if (!tConnectedSides[4]&&tConnectedSides[5]&&tConnectedSides[2]&&!tConnectedSides[3]) return mIcons[tStartIndex+11];
    		
    		if (!tConnectedSides[4]&&!tConnectedSides[5]&&!tConnectedSides[2]&&!tConnectedSides[3]) return mIcons[tStartIndex+7];
    		
    		if (!tConnectedSides[4]&&!tConnectedSides[2]) return mIcons[tStartIndex+1];
    		if (!tConnectedSides[5]&&!tConnectedSides[3]) return mIcons[tStartIndex+0];
    	case 1:
    		if (tConnectedSides[1]) return mIcons[tStartIndex+7];
    		
    		if (tConnectedSides[4]&&tConnectedSides[5]&&tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+6];

    		if (!tConnectedSides[4]&&tConnectedSides[5]&&tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+2];
    		if (tConnectedSides[4]&&!tConnectedSides[5]&&tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+3];
    		if (tConnectedSides[4]&&tConnectedSides[5]&&!tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+4];
    		if (tConnectedSides[4]&&tConnectedSides[5]&&tConnectedSides[2]&&!tConnectedSides[3]) return mIcons[tStartIndex+5];
    		
    		if (!tConnectedSides[4]&&!tConnectedSides[5]&&tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+8];
    		if (tConnectedSides[4]&&!tConnectedSides[5]&&!tConnectedSides[2]&&tConnectedSides[3]) return mIcons[tStartIndex+9];
    		if (tConnectedSides[4]&&tConnectedSides[5]&&!tConnectedSides[2]&&!tConnectedSides[3]) return mIcons[tStartIndex+10];
    		if (!tConnectedSides[4]&&tConnectedSides[5]&&tConnectedSides[2]&&!tConnectedSides[3]) return mIcons[tStartIndex+11];
    		
    		if (!tConnectedSides[4]&&!tConnectedSides[5]&&!tConnectedSides[2]&&!tConnectedSides[3]) return mIcons[tStartIndex+7];
    		
    		if (!tConnectedSides[2]&&!tConnectedSides[4]) return mIcons[tStartIndex+1];
    		if (!tConnectedSides[3]&&!tConnectedSides[5]) return mIcons[tStartIndex+0];
    	case 2:
    		if (tConnectedSides[5]) return mIcons[tStartIndex+7];
    		if (tConnectedSides[2]&&tConnectedSides[0]&&tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+6];

    		if (!tConnectedSides[2]&&tConnectedSides[0]&&tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+2];
    		if (tConnectedSides[2]&&!tConnectedSides[0]&&tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+5];
    		if (tConnectedSides[2]&&tConnectedSides[0]&&!tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+4];
    		if (tConnectedSides[2]&&tConnectedSides[0]&&tConnectedSides[4]&&!tConnectedSides[1]) return mIcons[tStartIndex+3];
    		
    		if (!tConnectedSides[2]&&!tConnectedSides[0]&&tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+11];
    		if (tConnectedSides[2]&&!tConnectedSides[0]&&!tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+10];
    		if (tConnectedSides[2]&&tConnectedSides[0]&&!tConnectedSides[4]&&!tConnectedSides[1]) return mIcons[tStartIndex+9];
    		if (!tConnectedSides[2]&&tConnectedSides[0]&&tConnectedSides[4]&&!tConnectedSides[1]) return mIcons[tStartIndex+8];
    		
    		if (!tConnectedSides[2]&&!tConnectedSides[0]&&!tConnectedSides[4]&&!tConnectedSides[1]) return mIcons[tStartIndex+7];
    		
    		if (!tConnectedSides[2]&&!tConnectedSides[4]) return mIcons[tStartIndex+1];
    		if (!tConnectedSides[0]&&!tConnectedSides[1]) return mIcons[tStartIndex+0];
    	case 3:
    		if (tConnectedSides[3]) return mIcons[tStartIndex+7];
    		if (tConnectedSides[2]&&tConnectedSides[0]&&tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+6];

    		if (!tConnectedSides[2]&&tConnectedSides[0]&&tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+4];
    		if (tConnectedSides[2]&&!tConnectedSides[0]&&tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+5];
    		if (tConnectedSides[2]&&tConnectedSides[0]&&!tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+2];
    		if (tConnectedSides[2]&&tConnectedSides[0]&&tConnectedSides[4]&&!tConnectedSides[1]) return mIcons[tStartIndex+3];
    		
    		if (!tConnectedSides[2]&&!tConnectedSides[0]&&tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+10];
    		if (tConnectedSides[2]&&!tConnectedSides[0]&&!tConnectedSides[4]&&tConnectedSides[1]) return mIcons[tStartIndex+11];
    		if (tConnectedSides[2]&&tConnectedSides[0]&&!tConnectedSides[4]&&!tConnectedSides[1]) return mIcons[tStartIndex+8];
    		if (!tConnectedSides[2]&&tConnectedSides[0]&&tConnectedSides[4]&&!tConnectedSides[1]) return mIcons[tStartIndex+9];
    		
    		if (!tConnectedSides[2]&&!tConnectedSides[0]&&!tConnectedSides[4]&&!tConnectedSides[1]) return mIcons[tStartIndex+7];
    		
    		if (!tConnectedSides[2]&&!tConnectedSides[4]) return mIcons[tStartIndex+1];
    		if (!tConnectedSides[0]&&!tConnectedSides[1]) return mIcons[tStartIndex+0];
    	case 4:
    		if (tConnectedSides[4]) return mIcons[tStartIndex+7];
    		if (tConnectedSides[0]&&tConnectedSides[3]&&tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+6];

    		if (!tConnectedSides[0]&&tConnectedSides[3]&&tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+5];
    		if (tConnectedSides[0]&&!tConnectedSides[3]&&tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+4];
    		if (tConnectedSides[0]&&tConnectedSides[3]&&!tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+3];
    		if (tConnectedSides[0]&&tConnectedSides[3]&&tConnectedSides[1]&&!tConnectedSides[5]) return mIcons[tStartIndex+2];
    		
    		if (!tConnectedSides[0]&&!tConnectedSides[3]&&tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+10];
    		if (tConnectedSides[0]&&!tConnectedSides[3]&&!tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+9];
    		if (tConnectedSides[0]&&tConnectedSides[3]&&!tConnectedSides[1]&&!tConnectedSides[5]) return mIcons[tStartIndex+8];
    		if (!tConnectedSides[0]&&tConnectedSides[3]&&tConnectedSides[1]&&!tConnectedSides[5]) return mIcons[tStartIndex+11];
    		
    		if (!tConnectedSides[0]&&!tConnectedSides[3]&&!tConnectedSides[1]&&!tConnectedSides[5]) return mIcons[tStartIndex+7];
    		
    		if (!tConnectedSides[0]&&!tConnectedSides[1]) return mIcons[tStartIndex+0];
    		if (!tConnectedSides[3]&&!tConnectedSides[5]) return mIcons[tStartIndex+1];
    	case 5:
    		if (tConnectedSides[2]) return mIcons[tStartIndex+7];
    		if (tConnectedSides[0]&&tConnectedSides[3]&&tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+6];

    		if (!tConnectedSides[0]&&tConnectedSides[3]&&tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+5];
    		if (tConnectedSides[0]&&!tConnectedSides[3]&&tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+2];
    		if (tConnectedSides[0]&&tConnectedSides[3]&&!tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+3];
    		if (tConnectedSides[0]&&tConnectedSides[3]&&tConnectedSides[1]&&!tConnectedSides[5]) return mIcons[tStartIndex+4];
    		
    		if (!tConnectedSides[0]&&!tConnectedSides[3]&&tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+11];
    		if (tConnectedSides[0]&&!tConnectedSides[3]&&!tConnectedSides[1]&&tConnectedSides[5]) return mIcons[tStartIndex+8];
    		if (tConnectedSides[0]&&tConnectedSides[3]&&!tConnectedSides[1]&&!tConnectedSides[5]) return mIcons[tStartIndex+9];
    		if (!tConnectedSides[0]&&tConnectedSides[3]&&tConnectedSides[1]&&!tConnectedSides[5]) return mIcons[tStartIndex+10];
    		
    		if (!tConnectedSides[0]&&!tConnectedSides[3]&&!tConnectedSides[1]&&!tConnectedSides[5]) return mIcons[tStartIndex+7];
    		
    		if (!tConnectedSides[0]&&!tConnectedSides[1]) return mIcons[tStartIndex+0];
    		if (!tConnectedSides[3]&&!tConnectedSides[5]) return mIcons[tStartIndex+1];
    	default: return mIcons[tStartIndex+7];
    	}
    }
    
	@Override
	public boolean canEntityDestroy(net.minecraft.block.state.IBlockState state, IBlockAccess world, net.minecraft.util.math.BlockPos pos, Entity entity) {
		int x = pos.getX(), y = pos.getY(), z = pos.getZ();
		if (gregtechmod.api.util.GT112.isBoss(entity) && gregtechmod.api.util.GT112.meta(world, x, y, z) == 9) { // Make wither unable to break iridium reinforced stone
			return false;
		}
		
		return super.canEntityDestroy(state, world, pos, entity);
	}
	
	public IIcon getIcon(int aSide, int aMeta) {
		if (aMeta < 0 || aMeta >= mIcons.length) return null;
		return mIcons[aMeta];
	}
	
	@Override
	public int damageDropped(net.minecraft.block.state.IBlockState state) {
        return state.getBlock().getMetaFromState(state);
    }
	
    public int getDamageValue(World par1World, int par2, int par3, int par4) {
        return gregtechmod.api.util.GT112.meta(par1World, par2, par3, par4);
    }
	
	@Override
    public int quantityDropped(Random par1Random) {
        return 1;
    }
    
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
    public void getSubBlocks(CreativeTabs par2CreativeTabs, net.minecraft.util.NonNullList<ItemStack> par3List) {
        for (int i = 0; i < 16; ++i) {
            par3List.add(new ItemStack(Item.getItemFromBlock(this), 1, i));
        }
    }

	public static final net.minecraft.block.properties.PropertyInteger META = net.minecraft.block.properties.PropertyInteger.create("meta", 0, 15);

	@Override
	protected net.minecraft.block.state.BlockStateContainer createBlockState() {
		return new net.minecraftforge.common.property.ExtendedBlockState(this, new net.minecraft.block.properties.IProperty[]{META}, new net.minecraftforge.common.property.IUnlistedProperty[]{gregtechmod.common.render.GT_IconState.ICONS});
	}

	@Override
	public net.minecraft.block.state.IBlockState getStateFromMeta(int meta) {
		return getDefaultState().withProperty(META, Integer.valueOf(meta & 15));
	}

	@Override
	public int getMetaFromState(net.minecraft.block.state.IBlockState state) {
		return state.getValue(META).intValue();
	}


	@Override
	public net.minecraft.block.state.IBlockState getExtendedState(net.minecraft.block.state.IBlockState state, net.minecraft.world.IBlockAccess world, net.minecraft.util.math.BlockPos pos) {
		return gregtechmod.common.render.GT_IconState.extend(this, state, world, pos);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean addDestroyEffects(World world, net.minecraft.util.math.BlockPos pos, net.minecraft.client.particle.ParticleManager manager) {
		return gregtechmod.client.GT_ModelEvents.addDestroyEffects(world, pos, manager);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean addHitEffects(net.minecraft.block.state.IBlockState state, World world, net.minecraft.util.math.RayTraceResult target, net.minecraft.client.particle.ParticleManager manager) {
		return gregtechmod.client.GT_ModelEvents.addHitEffects(state, world, target, manager);
	}
}
