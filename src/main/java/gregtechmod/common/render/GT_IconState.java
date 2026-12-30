package gregtechmod.common.render;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.IIcon;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;

/**
 * Per-face icons for the 1.12 block model. The 1.7 renderer asked the block
 * for an icon per side. The model reads the array this property holds.
 */
public final class GT_IconState {
	public static final IUnlistedProperty<IIcon[]> ICONS = new IUnlistedProperty<IIcon[]>() {
		@Override public String getName() { return "gticons"; }
		@Override public boolean isValid(IIcon[] value) { return value == null || value.length == 6; }
		@Override public Class<IIcon[]> getType() { return IIcon[].class; }
		@Override public String valueToString(IIcon[] value) { return "icons"; }
	};

	private static final Map<Class<?>, Method> WORLD = new HashMap<Class<?>, Method>();
	private static final Map<Class<?>, Method> SIDE_META = new HashMap<Class<?>, Method>();

	private GT_IconState() {}

	public static IBlockState extend(Block block, IBlockState state, IBlockAccess world, BlockPos pos) {
		IIcon[] icons = new IIcon[6];
		for (int side = 0; side < 6; side++) icons[side] = worldIcon(block, world, pos, side);
		if (state instanceof IExtendedBlockState) return ((IExtendedBlockState) state).withProperty(ICONS, icons);
		return state;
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
