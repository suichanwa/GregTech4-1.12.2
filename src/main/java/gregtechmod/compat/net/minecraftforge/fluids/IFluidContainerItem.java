package gregtechmod.compat.net.minecraftforge.fluids;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.FluidUtil;

import net.minecraft.item.ItemStack;

/**
 * 1.7.10 fluid-container item. Forge 1.12.2 uses {@code IFluidHandlerItem} instead.
 * GregTech still branches on this type for cells that implement it themselves.
 */
public interface IFluidContainerItem {
	FluidStack getFluid(ItemStack container);

	int getCapacity(ItemStack container);

	int fill(ItemStack container, FluidStack resource, boolean doFill);

	FluidStack drain(ItemStack container, int maxDrain, boolean doDrain);
}
