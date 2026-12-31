package gregtechmod.common.blocks;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.util.GT_Config;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.common.tileentities.energy.production.multi.GT_MetaTileEntity_Multi_GasTurbine;
import gregtechmod.common.tileentities.energy.production.multi.GT_MetaTileEntity_Multi_SteamTurbine;
import gregtechmod.common.tileentities.energy.production.multi.MultiPlasmaTurbine;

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
import net.minecraft.tileentity.TileEntity;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GT_BlockMetaID_Block extends Block {
	
	public static IIcon[] mIcons 	= new IIcon[52],
			mIconGasTurbine 		= new IIcon[9],
			mIconGasTurbineActive 	= new IIcon[9],
			mIconSteamTurbine 		= new IIcon[9],
			mIconSteamTurbineActive = new IIcon[9],
			mIconPlasmaTurbine 		= new IIcon[9],
			mIconPlasmaTurbineActive= new IIcon[9];
	
	public static boolean mConnectedMachineTextures = true;
	
	public GT_BlockMetaID_Block() {
        super(Material.IRON);
        setDefaultState(this.blockState.getBaseState().withProperty(META, Integer.valueOf(0)));
        setHardness(3.0F);
        setResistance(10.0F);
        setUnlocalizedName("BlockMetaID_Block");
        setSoundType(net.minecraft.block.SoundType.METAL);
		setCreativeTab(GregTech_API.TAB_GREGTECH);
        for (int i = 0; i < 16; i++) setHarvestLevel("pickaxe", 2, getStateFromMeta(i));
	}
	
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
    	for (int i = 0; i < mIcons					.length; i++) mIcons					[i] = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system?"troll":getUnlocalizedName() + "/" + i));
    	for (int i = 0; i < mIconGasTurbine			.length; i++) mIconGasTurbine			[i] = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system?"troll":"tile.GasTurbine/GasTurbine" + (i+1)));
    	for (int i = 0; i < mIconGasTurbineActive	.length; i++) mIconGasTurbineActive		[i] = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system?"troll":"tile.GasTurbine/GasTurbineActive" + (i+1)));
    	for (int i = 0; i < mIconSteamTurbine		.length; i++) mIconSteamTurbine			[i] = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system?"troll":"tile.SteamTurbine/SteamTurbine" + (i+1)));
    	for (int i = 0; i < mIconSteamTurbineActive	.length; i++) mIconSteamTurbineActive	[i] = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system?"troll":"tile.SteamTurbine/SteamTurbineActive" + (i+1)));
    	for (int i = 0; i < mIconPlasmaTurbine		.length; i++) mIconPlasmaTurbine		[i] = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system?"troll":"tile.PlasmaTurbine/PlasmaTurbine" + (i+1)));
    	for (int i = 0; i < mIconPlasmaTurbineActive.length; i++) mIconPlasmaTurbineActive	[i] = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system?"troll":"tile.PlasmaTurbine/PlasmaTurbineActive" + (i+1)));
    	
    	if(GregTech_API.sPostloadFinished) {
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateSilver")			, mIcons[ 3]);
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateRuby")			, mIcons[ 4]);
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateSapphire")		, mIcons[ 5]);
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateAluminium")		, mIcons[ 7]);
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateTitanium")		, mIcons[ 8]);
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateChrome")			, mIcons[ 9]);
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateSteel")			, mIcons[11]);
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateBrass")			, mIcons[12]);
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
		if (GregTech_API.isMachineBlock(this, gregtechmod.api.util.GT112.meta(aWorld, aX, aY, aZ))) {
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
		if (tMeta ==  0) return  30.0F;
		if (tMeta ==  1) return  30.0F;
		if (tMeta ==  2) return 300.0F;
		if (tMeta ==  3) return  30.0F;
		if (tMeta ==  4) return  30.0F;
		if (tMeta ==  5) return  30.0F;
		if (tMeta ==  6) return  30.0F;
		if (tMeta ==  7) return  30.0F;
		if (tMeta ==  8) return 200.0F;
		if (tMeta ==  9) return 100.0F;
		if (tMeta == 10) return 200.0F;
		if (tMeta == 11) return 100.0F;
		if (tMeta == 12) return  30.0F;
		if (tMeta == 13) return  30.0F;
		if (tMeta == 14) return  60.0F;
		if (tMeta == 15) return  30.0F;
		return super.getExplosionResistance(world, pos, par1Entity, explosion);
    }
	
	@Override
    public float getBlockHardness(net.minecraft.block.state.IBlockState state, World world, net.minecraft.util.math.BlockPos pos) {
		int x = pos.getX(), y = pos.getY(), z = pos.getZ();
		if (world == null) return 0;
		Integer tMeta = gregtechmod.api.util.GT112.meta(world, x, y, z);
		if (tMeta ==  2) return 100.0F;
		if (tMeta ==  8) return 10.0F;
		if (tMeta ==  9) return 10.0F;
		if (tMeta == 10) return 10.0F;
        return 3.0F;
    }
    
	public IIcon getIcon(int aSide, int aMeta) {
		if (aMeta < 0 || aMeta >= mIcons.length) return null;
		return mIcons[aMeta];
	}
	
	@Override
	public int damageDropped(net.minecraft.block.state.IBlockState state) {
        return state.getBlock().getMetaFromState(state);
	}
	
	@Override
    public int quantityDropped(Random par1Random) {
        return 1;
    }
    
	@Override 
	@SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubBlocks(CreativeTabs par2CreativeTabs, net.minecraft.util.NonNullList<ItemStack> par3List) {
        for (int i = 1; i < 16; ++i) {
        	if (i != 6) {
        		par3List.add(new ItemStack(Item.getItemFromBlock(this), 1, i));
        	}
        }
    }
	
    public IIcon getIcon(IBlockAccess aWorld, int xCoord, int yCoord, int zCoord, int aSide) {
        int tMeta = gregtechmod.api.util.GT112.meta(aWorld, xCoord, yCoord, zCoord);
        if (tMeta < 13 || (xCoord == 0 && yCoord == 0 && zCoord == 0) || !mConnectedMachineTextures) return this.getIcon(aSide, tMeta);
        int tStartIndex = (tMeta == 15 ? 40 : tMeta == 14 ? 28 : 16);

        if (aSide >= 2 && aSide <= 5) {
            IIcon turbineIcon = null;
            if (tMeta == 13)      turbineIcon = getTurbineIcon(aWorld, xCoord, yCoord, zCoord, aSide, GT_MetaTileEntity_Multi_SteamTurbine.class, mIconSteamTurbine, mIconSteamTurbineActive);
            else if (tMeta == 14) turbineIcon = getTurbineIcon(aWorld, xCoord, yCoord, zCoord, aSide, GT_MetaTileEntity_Multi_GasTurbine.class, mIconGasTurbine, mIconGasTurbineActive);
            else if (tMeta == 15) turbineIcon = getTurbineIcon(aWorld, xCoord, yCoord, zCoord, aSide, MultiPlasmaTurbine.class, mIconPlasmaTurbine, mIconPlasmaTurbineActive);
            if (turbineIcon != null) return turbineIcon;
        }

        boolean[] c = {
            sameMeta(aWorld, xCoord, yCoord - 1, zCoord, tMeta),
            sameMeta(aWorld, xCoord, yCoord + 1, zCoord, tMeta),
            sameMeta(aWorld, xCoord + 1, yCoord, zCoord, tMeta),
            sameMeta(aWorld, xCoord, yCoord, zCoord + 1, tMeta),
            sameMeta(aWorld, xCoord - 1, yCoord, zCoord, tMeta),
            sameMeta(aWorld, xCoord, yCoord, zCoord - 1, tMeta)
        };

        switch (aSide) {
        case 0:  return getConnectedIcon(c, tStartIndex, 0, 4, 5, 2, 3, 2, 3, 4, 5,  8,  9, 10, 11, 1);
        case 1:  return getConnectedIcon(c, tStartIndex, 1, 4, 5, 2, 3, 2, 3, 4, 5,  8,  9, 10, 11, 1);
        case 2:  return getConnectedIcon(c, tStartIndex, 5, 2, 0, 4, 1, 2, 5, 4, 3, 11, 10,  9,  8, 1);
        case 3:  return getConnectedIcon(c, tStartIndex, 3, 2, 0, 4, 1, 4, 5, 2, 3, 10, 11,  8,  9, 1);
        case 4:  return getConnectedIcon(c, tStartIndex, 4, 0, 3, 1, 5, 5, 4, 3, 2, 10,  9,  8, 11, 0);
        case 5:  return getConnectedIcon(c, tStartIndex, 2, 0, 3, 1, 5, 5, 2, 3, 4, 11,  8,  9, 10, 0);
        default: return mIcons[tStartIndex + 7];
        }
    }

    private boolean sameMeta(IBlockAccess world, int x, int y, int z, int meta) {
        return gregtechmod.api.util.GT112.block(world, x, y, z) == this && gregtechmod.api.util.GT112.meta(world, x, y, z) == meta;
    }

    private IIcon getTurbineIcon(IBlockAccess world, int x, int y, int z, int side, Class<?> turbineClass, IIcon[] idle, IIcon[] active) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int h = -1; h <= 1; h++) {
                if (h == 0 && dy == 0) continue;
                int ox = (side == 2) ? h : (side == 3) ? -h : 0;
                int oz = (side == 4) ? -h : (side == 5) ? h : 0;
                TileEntity te = world.getTileEntity(new net.minecraft.util.math.BlockPos(x + ox, y + dy, z + oz));
                if (te instanceof IGregTechTileEntity && ((IGregTechTileEntity) te).getFrontFacing() == side) {
                    Object mte = ((IGregTechTileEntity) te).getMetaTileEntity();
                    if (turbineClass.isInstance(mte)) {
                        int idx = (dy + 1) * 3 + (h + 1);
                        return ((IGregTechTileEntity) te).isActive() ? active[idx] : idle[idx];
                    }
                }
            }
        }
        return null;
    }

    private IIcon getConnectedIcon(boolean[] c, int s, int front, int i0, int i1, int i2, int i3,
            int p0, int p1, int p2, int p3, int c0, int c1, int c2, int c3, int pair02) {
        if (c[front]) return mIcons[s + 7];
        boolean a = c[i0], b = c[i1], d = c[i2], e = c[i3];
        if (a && b && d && e) return mIcons[s + 6];
        if (!a && b && d && e) return mIcons[s + p0];
        if (a && !b && d && e) return mIcons[s + p1];
        if (a && b && !d && e) return mIcons[s + p2];
        if (a && b && d && !e) return mIcons[s + p3];
        if (!a && !b && d && e) return mIcons[s + c0];
        if (a && !b && !d && e) return mIcons[s + c1];
        if (a && b && !d && !e) return mIcons[s + c2];
        if (!a && b && d && !e) return mIcons[s + c3];
        if (!a && !b && !d && !e) return mIcons[s + 7];
        if (!a && !d) return mIcons[s + pair02];
        if (!b && !e) return mIcons[s + (pair02 ^ 1)];
        return mIcons[s + 7];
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
