package gregtechmod.api.util;

import com.google.common.base.Predicate;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import gregtechmod.compat.net.minecraft.util.IIcon;

/**
 * 1.12.2 wrappers for the 1.7.10 world calls GregTech still writes as x, y, z.
 */
public final class GT112 {
	private GT112() {}

	public static Block block(IBlockAccess world, int x, int y, int z) {
		return world.getBlockState(new BlockPos(x, y, z)).getBlock();
	}

	public static int meta(IBlockAccess world, int x, int y, int z) {
		IBlockState state = world.getBlockState(new BlockPos(x, y, z));
		return state.getBlock().getMetaFromState(state);
	}

	public static boolean setBlock(World world, int x, int y, int z, Block block, int meta, int flags) {
		return world.setBlockState(new BlockPos(x, y, z), block.getStateFromMeta(meta), flags);
	}

	public static boolean replaceable(Block block, IBlockAccess world, int x, int y, int z, final Block target) {
		BlockPos pos = new BlockPos(x, y, z);
		return block.isReplaceableOreGen(world.getBlockState(pos), world, pos, new Predicate<IBlockState>() {
			@Override
			public boolean apply(IBlockState state) {
				return state != null && state.getBlock() == target;
			}
		});
	}

	/** 1.7.10 {@code IBossDisplayData}: wither, dragon, and any other living boss. */
	/** Phase 6 binds real sprites. Server cover registration only needs a stable icon reference, and null is valid. */
	public static IIcon icon(Block block, int side, int meta) {
		return null;
	}

	public static boolean isBoss(Entity entity) {
		return entity instanceof EntityLivingBase && !((EntityLivingBase) entity).isNonBoss();
	}
}
