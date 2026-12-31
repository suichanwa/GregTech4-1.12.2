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
	
    // Connected-casing neighbor indices (matching GT4's side probe order)
    private static final int NB_DOWN = 0, NB_UP = 1, NB_EAST = 2, NB_SOUTH = 3, NB_WEST = 4, NB_NORTH = 5;

    // Connected-casing sprite offsets inside each 12-tile casing bank (std/reinf/adv)
    private static final int TILE_LINE_H = 0, TILE_LINE_V = 1, TILE_CENTER = 6, TILE_SINGLE = 7;

    private static final class FaceRule {
        final int front;
        final int[] sides;
        final int[] oneMissing;
        final int[] adjTwoMissing;
        final int opp02Missing;
        final int opp13Missing;

        FaceRule(int front, int[] sides, int[] oneMissing, int[] adjTwoMissing, int opp02Missing, int opp13Missing) {
            this.front = front;
            this.sides = sides;
            this.oneMissing = oneMissing;
            this.adjTwoMissing = adjTwoMissing;
            this.opp02Missing = opp02Missing;
            this.opp13Missing = opp13Missing;
        }
    }

    private static final FaceRule[] CASING_RULES = {
        // case 0: DOWN
        new FaceRule(NB_DOWN,  new int[]{NB_WEST, NB_NORTH, NB_EAST, NB_SOUTH}, new int[]{2, 3, 4, 5}, new int[]{ 8,  9, 10, 11}, TILE_LINE_V, TILE_LINE_H),
        // case 1: UP
        new FaceRule(NB_UP,    new int[]{NB_WEST, NB_NORTH, NB_EAST, NB_SOUTH}, new int[]{2, 3, 4, 5}, new int[]{ 8,  9, 10, 11}, TILE_LINE_V, TILE_LINE_H),
        // case 2: NORTH
        new FaceRule(NB_NORTH, new int[]{NB_EAST, NB_DOWN,  NB_WEST, NB_UP},    new int[]{2, 5, 4, 3}, new int[]{11, 10,  9,  8}, TILE_LINE_V, TILE_LINE_H),
        // case 3: SOUTH
        new FaceRule(NB_SOUTH, new int[]{NB_EAST, NB_DOWN,  NB_WEST, NB_UP},    new int[]{4, 5, 2, 3}, new int[]{10, 11,  8,  9}, TILE_LINE_V, TILE_LINE_H),
        // case 4: WEST
        new FaceRule(NB_WEST,  new int[]{NB_DOWN, NB_SOUTH, NB_UP,   NB_NORTH}, new int[]{5, 4, 3, 2}, new int[]{10,  9,  8, 11}, TILE_LINE_H, TILE_LINE_V),
        // case 5: EAST
        new FaceRule(NB_EAST,  new int[]{NB_DOWN, NB_SOUTH, NB_UP,   NB_NORTH}, new int[]{5, 2, 3, 4}, new int[]{11,  8,  9, 10}, TILE_LINE_H, TILE_LINE_V)
    };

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

        if (aSide < 0 || aSide >= CASING_RULES.length) return mIcons[tStartIndex + TILE_SINGLE];

        boolean[] connected = {
            sameMeta(aWorld, xCoord, yCoord - 1, zCoord, tMeta),
            sameMeta(aWorld, xCoord, yCoord + 1, zCoord, tMeta),
            sameMeta(aWorld, xCoord + 1, yCoord, zCoord, tMeta),
            sameMeta(aWorld, xCoord, yCoord, zCoord + 1, tMeta),
            sameMeta(aWorld, xCoord - 1, yCoord, zCoord, tMeta),
            sameMeta(aWorld, xCoord, yCoord, zCoord - 1, tMeta)
        };

        return mIcons[tStartIndex + resolveConnectedTile(connected, CASING_RULES[aSide])];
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

    private static int resolveConnectedTile(boolean[] connected, FaceRule rule) {
        if (connected[rule.front]) return TILE_SINGLE;

        boolean s0 = connected[rule.sides[0]];
        boolean s1 = connected[rule.sides[1]];
        boolean s2 = connected[rule.sides[2]];
        boolean s3 = connected[rule.sides[3]];

        // All 4 neighbors connected -> flat interior tile
        if (s0 && s1 && s2 && s3) return TILE_CENTER;
        // 1 edge exposed
        if (!s0 &&  s1 &&  s2 &&  s3) return rule.oneMissing[0];
        if ( s0 && !s1 &&  s2 &&  s3) return rule.oneMissing[1];
        if ( s0 &&  s1 && !s2 &&  s3) return rule.oneMissing[2];
        if ( s0 &&  s1 &&  s2 && !s3) return rule.oneMissing[3];
        // 2 adjacent edges exposed (outer corners)
        if (!s0 && !s1 &&  s2 &&  s3) return rule.adjTwoMissing[0];
        if ( s0 && !s1 && !s2 &&  s3) return rule.adjTwoMissing[1];
        if ( s0 &&  s1 && !s2 && !s3) return rule.adjTwoMissing[2];
        if (!s0 &&  s1 &&  s2 && !s3) return rule.adjTwoMissing[3];
        // Isolated face or 2 opposite edges exposed (line/strip)
        if (!s0 && !s1 && !s2 && !s3) return TILE_SINGLE;
        if (!s0 && !s2) return rule.opp02Missing;
        if (!s1 && !s3) return rule.opp13Missing;
        return TILE_SINGLE;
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
