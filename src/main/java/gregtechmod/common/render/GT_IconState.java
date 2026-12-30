package gregtechmod.common.render;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import gregtechmod.api.interfaces.IMetaTileEntity;
import gregtechmod.api.metatileentity.BaseMetaPipeEntity;
import gregtechmod.common.blocks.GT_BlockMetaID_Machine;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;

/**
 * Per-face icons and pipe geometry metadata for the 1.12 block model.
 */
public final class GT_IconState {
	public static final IUnlistedProperty<IIcon[]> ICONS = new IUnlistedProperty<IIcon[]>() {
		@Override public String getName() { return "gticons"; }
		@Override public boolean isValid(IIcon[] value) { return value == null || value.length == 6; }
		@Override public Class<IIcon[]> getType() { return IIcon[].class; }
		@Override public String valueToString(IIcon[] value) { return "icons"; }
	};

	public static final IUnlistedProperty<PipeInfo> PIPE_INFO = new IUnlistedProperty<PipeInfo>() {
		@Override public String getName() { return "gtpipe"; }
		@Override public boolean isValid(PipeInfo value) { return true; }
		@Override public Class<PipeInfo> getType() { return PipeInfo.class; }
		@Override public String valueToString(PipeInfo value) { return value == null ? "none" : ("t=" + value.thickness + ",c=" + value.connections); }
	};

	public static final class PipeInfo {
		public final float thickness;
		public final byte connections;
		public final boolean renderInside;
		public final int[] covers;
		public final IIcon sideIcon;
		public final IIcon[] icons;

		public PipeInfo(float thickness, byte connections, boolean renderInside, int[] covers, IIcon sideIcon, IIcon[] icons) {
			this.thickness = thickness;
			this.connections = connections;
			this.renderInside = renderInside;
			this.covers = covers;
			this.sideIcon = sideIcon;
			this.icons = icons;
		}
	}

	private static final Map<Class<?>, Method> WORLD = new HashMap<Class<?>, Method>();
	private static final Map<Class<?>, Method> SIDE_META = new HashMap<Class<?>, Method>();

	private GT_IconState() {}

	public static IBlockState extend(Block block, IBlockState state, IBlockAccess world, BlockPos pos) {
		IIcon[] icons = new IIcon[6];
		for (int side = 0; side < 6; side++) icons[side] = worldIcon(block, world, pos, side);
		if (!(state instanceof IExtendedBlockState)) return state;
		IExtendedBlockState extended = ((IExtendedBlockState) state).withProperty(ICONS, icons);
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseMetaPipeEntity) {
			BaseMetaPipeEntity pipe = (BaseMetaPipeEntity) tile;
			IMetaTileEntity mte = pipe.getMetaTileEntity();
			if (mte != null) {
				int[] covers = new int[6];
				for (byte side = 0; side < 6; side++) covers[side] = pipe.getCoverIDAtSide(side);
				IIcon sideIcon = mte.getTextureIcon((byte) 2, (byte) 0, false, false);
				if (sideIcon == null) {
					int idx = mte.getTextureIndex((byte) 2, (byte) 0, false, false);
					if (idx >= 0 && idx < GT_BlockMetaID_Machine.mIcons.length) sideIcon = GT_BlockMetaID_Machine.mIcons[idx];
				}
				if (sideIcon == null) sideIcon = icons[2];
				PipeInfo info = new PipeInfo(pipe.getThickNess(), pipe.mConnections, pipe.renderInside(), covers, sideIcon, icons);
				extended = extended.withProperty(PIPE_INFO, info);
			}
		}
		return extended;
	}

	public static IIcon worldIcon(Block block, IBlockAccess world, BlockPos pos, int side) {
		Method method = worldMethod(block.getClass());
		if (method == null) return null;
		try {
			return (IIcon) method.invoke(block, world, pos.getX(), pos.getY(), pos.getZ(), side);
		} catch (Throwable ignored) {
			return null;
		}
	}

	public static IIcon sideMetaIcon(Block block, int side, int meta) {
		Method method = sideMetaMethod(block.getClass());
		if (method == null) return null;
		try {
			return (IIcon) method.invoke(block, side, meta);
		} catch (Throwable ignored) {
			return null;
		}
	}

	private static Method worldMethod(Class<?> type) {
		if (WORLD.containsKey(type)) return WORLD.get(type);
		Method found = find(type, IBlockAccess.class, int.class, int.class, int.class, int.class);
		WORLD.put(type, found);
		return found;
	}

	private static Method sideMetaMethod(Class<?> type) {
		if (SIDE_META.containsKey(type)) return SIDE_META.get(type);
		Method found = find(type, int.class, int.class);
		SIDE_META.put(type, found);
		return found;
	}

	private static Method find(Class<?> type, Class<?>... params) {
		Class<?> cursor = type;
		while (cursor != null && cursor != Block.class && cursor != Object.class) {
			try {
				Method method = cursor.getDeclaredMethod("getIcon", params);
				method.setAccessible(true);
				return method;
			} catch (NoSuchMethodException ignored) {
				cursor = cursor.getSuperclass();
			}
		}
		return null;
	}
}
