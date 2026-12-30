package gregtechmod.compat.net.minecraftforge.fluids;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.FluidUtil;

import gregtechmod.compat.net.minecraftforge.common.util.ForgeDirection;

/**
 * Stand-in for the 1.7.10 tile-entity fluid interface.
 * 1.12.2 uses {@code net.minecraftforge.fluids.capability.IFluidHandler}.
 * Phase 5 deletes this class and moves call sites onto the capability.
 */
public interface IFluidHandler {
    int fill(ForgeDirection from, FluidStack resource, boolean doFill);

    FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain);

    FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain);

    boolean canFill(ForgeDirection from, Fluid fluid);

    boolean canDrain(ForgeDirection from, Fluid fluid);

    FluidTankInfo[] getTankInfo(ForgeDirection from);
}
