package gregtechmod.common.blocks;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.GT_Config;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GT_BlockMetaID_Stone1 extends Block {
	
	public static final int Metablockcount = 16;
	public static IIcon[] mIcons = new IIcon[Metablockcount];
	
	public GT_BlockMetaID_Stone1() {
        super(Material.ROCK);
        setDefaultState(this.blockState.getBaseState().withProperty(META, Integer.valueOf(0)));
        setResistance(60.0F);
        setUnlocalizedName("BlockMetaID_Stone1");
        setSoundType(net.minecraft.block.SoundType.STONE);
		setCreativeTab(GregTech_API.TAB_GREGTECH);
        for (int i = 0; i < 16; i++) setHarvestLevel("pickaxe", 3, getStateFromMeta(i));
	}
	
	@Override
    public float getBlockHardness(net.minecraft.block.state.IBlockState state, World par1World, net.minecraft.util.math.BlockPos pos) {
        return blockHardness = Blocks.STONE.getBlockHardness(Blocks.STONE.getDefaultState(), par1World, pos) * 3.0F;
    }
    
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
    	for (int i = 0; i < mIcons.length; i++) mIcons[i] = par1IconRegister.registerIcon(GregTech_API.TEXTURE_PATH_BLOCK + (GT_Config.system ? "troll" : getUnlocalizedName() + "/" + i));
	}
	
	@Override
    public boolean canCreatureSpawn(net.minecraft.block.state.IBlockState state, IBlockAccess world, net.minecraft.util.math.BlockPos pos, net.minecraft.entity.EntityLiving.SpawnPlacementType type) {
		return getMetaFromState(state) % 8 < 3;
	}
	
    public IIcon getIcon(IBlockAccess aWorld, int xCoord, int yCoord, int zCoord, int aSide) {
		return this.getIcon(aSide, gregtechmod.api.util.GT112.meta(aWorld, xCoord, yCoord, zCoord));
    }
    
	public IIcon getIcon(int aSide, int aMeta) {
		if (aMeta < 0 || aMeta >= mIcons.length) return null;
		return mIcons[aMeta];
	}
	
	@Override
	public int damageDropped(net.minecraft.block.state.IBlockState state) {
        int par1 = getMetaFromState(state);
        return par1%8==0?par1+1:par1;
    }
	
    public int getDamageValue(World par1World, int par2, int par3, int par4) {
        return gregtechmod.api.util.GT112.meta(par1World, par2, par3, par4);
    }
	
	@Override
    public int quantityDropped(Random par1Random) {
        return 1;
    }
	
	@Override
	public boolean isReplaceableOreGen(net.minecraft.block.state.IBlockState state, net.minecraft.world.IBlockAccess world, net.minecraft.util.math.BlockPos pos, com.google.common.base.Predicate<net.minecraft.block.state.IBlockState> target) {
		return true;
	}
	
	@Override
	public float getExplosionResistance(Entity ent) {
		if (gregtechmod.api.util.GT112.isBoss(ent)) {
			return blockResistance / 10.0F;
		}
		
		return super.getExplosionResistance(ent);
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
    public void getSubBlocks(CreativeTabs par2CreativeTabs, net.minecraft.util.NonNullList<ItemStack> par3List) {
        for (int i = 0; i < Metablockcount; ++i) {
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
