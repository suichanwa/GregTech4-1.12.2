package gregtechmod.common.blocks;

import gregtechmod.api.GregTech_API;
import gregtechmod.common.tileentities.deprecated.GT_TileEntity_LightSource;

import java.util.List;
import java.util.Random;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GT_Block_LightSource extends BlockContainer {
	
	public GT_Block_LightSource() {
        super(Material.AIR);
        setDefaultState(this.blockState.getBaseState().withProperty(META, Integer.valueOf(0)));
        setUnlocalizedName("GT_LightSource");
        setLightLevel(1.0F);
        setLightOpacity(1);
        
	}
	
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
        
    }
    
	@Override
	public AxisAlignedBB getCollisionBoundingBox(net.minecraft.block.state.IBlockState state, net.minecraft.world.IBlockAccess world, net.minecraft.util.math.BlockPos pos) {
        return null;
    }
    
    @Override
    public boolean canCollideCheck(net.minecraft.block.state.IBlockState state, boolean par2) {
        return par2 && getMetaFromState(state) == 0;
    }
    public int getRenderBlockPass() {
        return 1;
    }
    
    @Override
    public boolean isOpaqueCube(net.minecraft.block.state.IBlockState state) {
        return false;
    }
    
    @Override
    public boolean isFullCube(net.minecraft.block.state.IBlockState state) {
        return false;
    }

	public boolean renderAsNormalBlock() {
        return false;
    }
    
    @Override
    public net.minecraft.util.EnumBlockRenderType getRenderType(net.minecraft.block.state.IBlockState state) {
        return net.minecraft.util.EnumBlockRenderType.INVISIBLE;
    }
    
	@Override
	public int damageDropped(net.minecraft.block.state.IBlockState state) {
        return 0;
    }
	
	@Override
    public int quantityDropped(Random par1Random) {
        return 0;
    }
	
	@Override
	public int quantityDropped(net.minecraft.block.state.IBlockState state, int par3, Random par2Random) {
        return 0;
    }

	@Override
	public TileEntity createNewTileEntity(World aWorld, int meta) {
		return new GT_TileEntity_LightSource();
	}
	
	@SuppressWarnings("rawtypes")
	@Override
    public void getSubBlocks(CreativeTabs par2CreativeTabs, net.minecraft.util.NonNullList<ItemStack> par3List) {
        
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
}
