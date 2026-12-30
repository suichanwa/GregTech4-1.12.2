package gregtechmod.compat.net.minecraftforge.fluids;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.FluidUtil;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

/**
 * Stand-in for the 1.7.10 fluid container registry.
 * Registered cells are answered from this list. Everything else goes through {@link FluidUtil}.
 */
public final class FluidContainerRegistry {
	public static final int BUCKET_VOLUME = 1000;

	private static final List<FluidContainerData> DATA = new ArrayList<FluidContainerData>();

	private FluidContainerRegistry() {}

	public static final class FluidContainerData {
		public final FluidStack fluid;
		public final ItemStack filledContainer;
		public final ItemStack emptyContainer;

		public FluidContainerData(FluidStack fluid, ItemStack filledContainer, ItemStack emptyContainer) {
			this.fluid = fluid;
			this.filledContainer = filledContainer;
			this.emptyContainer = emptyContainer;
		}
	}

	public static void registerFluidContainer(FluidStack fluid, ItemStack filledContainer, ItemStack emptyContainer) {
		if (fluid == null || filledContainer == null || emptyContainer == null) {
			return;
		}
		DATA.add(new FluidContainerData(fluid.copy(), filledContainer.copy(), emptyContainer.copy()));
	}

	public static List<FluidContainerData> getRegisteredFluidContainerData() {
		return DATA;
	}

	public static void registerFluidContainer(FluidContainerData data) {
		if (data == null || data.fluid == null || data.filledContainer == null || data.emptyContainer == null) {
			return;
		}
		DATA.add(data);
	}

	public static FluidStack getFluidForFilledItem(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		for (FluidContainerData data : DATA) {
			if (sameItem(stack, data.filledContainer)) {
				return data.fluid.copy();
			}
		}
		return FluidUtil.getFluidContained(stack);
	}

	public static boolean isContainer(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		for (FluidContainerData data : DATA) {
			if (sameItem(stack, data.filledContainer) || sameItem(stack, data.emptyContainer)) {
				return true;
			}
		}
		return FluidUtil.getFluidHandler(stack) != null;
	}

	public static ItemStack fillFluidContainer(FluidStack fluid, ItemStack empty) {
		if (fluid == null || empty == null || empty.isEmpty()) {
			return null;
		}
		for (FluidContainerData data : DATA) {
			if (sameItem(empty, data.emptyContainer) && fluid.containsFluid(data.fluid)) {
				return data.filledContainer.copy();
			}
		}
		IFluidHandlerItem handler = FluidUtil.getFluidHandler(empty.copy());
		if (handler == null) {
			return null;
		}
		int filled = handler.fill(fluid, true);
		if (filled <= 0) {
			return null;
		}
		return handler.getContainer();
	}

	public static ItemStack drainFluidContainer(ItemStack filled) {
		if (filled == null || filled.isEmpty()) {
			return null;
		}
		for (FluidContainerData data : DATA) {
			if (sameItem(filled, data.filledContainer)) {
				return data.emptyContainer.copy();
			}
		}
		IFluidHandlerItem handler = FluidUtil.getFluidHandler(filled.copy());
		if (handler == null) {
			return null;
		}
		FluidStack drained = handler.drain(Integer.MAX_VALUE, true);
		if (drained == null || drained.amount <= 0) {
			return null;
		}
		return handler.getContainer();
	}

	public static int getContainerCapacity(ItemStack container) {
		if (container == null || container.isEmpty()) {
			return 0;
		}
		for (FluidContainerData data : DATA) {
			if (sameItem(container, data.filledContainer) || sameItem(container, data.emptyContainer)) {
				return data.fluid.amount;
			}
		}
		IFluidHandlerItem handler = FluidUtil.getFluidHandler(container.copy());
		if (handler == null) {
			return 0;
		}
		int capacity = 0;
		IFluidTankProperties[] tanks = handler.getTankProperties();
		if (tanks == null) {
			return 0;
		}
		for (IFluidTankProperties tank : tanks) {
			if (tank != null) {
				capacity += tank.getCapacity();
			}
		}
		return capacity;
	}

	private static boolean sameItem(ItemStack a, ItemStack b) {
		return a != null && b != null && !a.isEmpty() && !b.isEmpty() && a.getItem() == b.getItem() && a.getMetadata() == b.getMetadata();
	}
}
