package gregtechmod.api.metatileentity.implementations;

import java.util.List;

import gregtechmod.api.recipe.Recipe;
import gregtechmod.api.recipe.RecipeLogic;
import gregtechmod.api.recipe.RecipeMap;
import gregtechmod.api.util.GT_Utility;
import gregtechmod.api.util.InventoryHandler;

import net.minecraft.nbt.NBTTagCompound;
import gregtechmod.compat.net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

/**
 * @author TheDarkDnKTv
 *
 */
public abstract class BaseMultiFluidWorkable extends BaseMultiWorkable {
	
	public int MAX_FLUID_STACK = 16_000;
	protected final List<FluidStack> fluidInputs, fluidOutputs;

	public BaseMultiFluidWorkable(int aID, String aBasicName, RecipeMap<?> map, int fluidInputs, int fluidOutputs) {
		super(aID, aBasicName, map);
		this.fluidInputs = new InventoryHandler<>(fluidInputs);
		this.fluidOutputs = new InventoryHandler<>(fluidOutputs);
		recipeLogic = new RecipeLogic(map, this) {
			@Override protected void triggerMachine(boolean value) {}
		};
	}

	public BaseMultiFluidWorkable(RecipeMap<?> map, int fluidInputs, int fluidOutputs) {
		super(map);
		this.fluidInputs = new InventoryHandler<>(fluidInputs);
		this.fluidOutputs = new InventoryHandler<>(fluidOutputs);
		recipeLogic = new RecipeLogic(map, this) {
			@Override protected void triggerMachine(boolean value) {}
		};
	}

	@Override // Fuck this shit, called before i init fluid IO
	protected void initRecipeLogic(RecipeMap<?> map) {}
	
	@Override
	public boolean spaceForOutput(Recipe recipe) {
		int[] simAmounts = new int[fluidOutputs.size()];
		FluidStack[] simFluids = new FluidStack[fluidOutputs.size()];
		for (int i = 0; i < fluidOutputs.size(); i++) {
			FluidStack s = fluidOutputs.get(i);
			simFluids[i] = s;
			simAmounts[i] = s == null ? 0 : s.amount;
		}
		for (FluidStack fluid : recipe.getFluidOutputs()) {
			int amount = fluid.amount;
			for (int i = 0; amount > 0 && i < simFluids.length; i++) {
				FluidStack stackInSlot = simFluids[i];
				if (GT_Utility.isFluidStackValid(stackInSlot) && stackInSlot.isFluidEqual(fluid)) {
					int space = MAX_FLUID_STACK - simAmounts[i];
					int put = Math.min(space, amount);
					if (put > 0) {
						simAmounts[i] += put;
						amount -= put;
					}
				} else if (stackInSlot == null && amount <= MAX_FLUID_STACK) {
					simFluids[i] = fluid;
					simAmounts[i] = amount;
					amount = 0;
				}
			}
			if (amount > 0)
				return false;
		}
		
		return super.spaceForOutput(recipe);
	}
	
	@Override
	public void saveNBTData(NBTTagCompound aNBT) {
		super.saveNBTData(aNBT);
		if (!fluidInputs.isEmpty()) {
			NBTTagCompound data = new NBTTagCompound();
			for (int i = 0; i < fluidInputs.size(); i++) {
				FluidStack fluid = fluidInputs.get(i);
				if (fluid != null) data.setTag("fluid." + i, fluid.writeToNBT(new NBTTagCompound()));
			}
			if (!data.hasNoTags()) aNBT.setTag("FluidInputs", data);
		}
		
		if (!fluidOutputs.isEmpty()) {
			NBTTagCompound data = new NBTTagCompound();
			for (int i = 0; i < fluidOutputs.size(); i++) {
				FluidStack fluid = fluidOutputs.get(i);
				if (fluid != null) data.setTag("fluid." + i, fluid.writeToNBT(new NBTTagCompound()));
			}
			if (!data.hasNoTags()) aNBT.setTag("FluidOutputs", data);
		}
	}
	
	@Override
	public void loadNBTData(NBTTagCompound aNBT) {
		super.loadNBTData(aNBT);
		
		if (aNBT.hasKey("FluidInputs")) {
			NBTTagCompound data = aNBT.getCompoundTag("FluidInputs");
			for (int i = 0; i < fluidInputs.size(); i++) {
				NBTTagCompound fluid = data.hasKey("fluid." + i) ? data.getCompoundTag("fluid." + i) : null;
				if (fluid != null) {
					fluidInputs.set(i, FluidStack.loadFluidStackFromNBT(fluid));
				}
			}
		}
		
		if (aNBT.hasKey("FluidOutputs")) {
			NBTTagCompound data = aNBT.getCompoundTag("FluidOutputs");
			for (int i = 0; i < fluidOutputs.size(); i++) {
				NBTTagCompound fluid = data.hasKey("fluid." + i) ? data.getCompoundTag("fluid." + i) : null;
				if (fluid != null) {
					fluidOutputs.set(i, FluidStack.loadFluidStackFromNBT(fluid));
				}
			}
		}
	}
	
	@Override
	public List<FluidStack> getFluidInputs() {
		return fluidInputs;
	}
	
	@Override
	public List<FluidStack> getFluidOutputs() {
		return fluidOutputs;
	}
	
	@Override
	public int getCapacity() {
		return MAX_FLUID_STACK;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection aSide) {
		int cap = getCapacity();
		int total = fluidInputs.size() + fluidOutputs.size();
		FluidTankInfo[] infos = new FluidTankInfo[total];
		int idx = 0;
		for (int i = 0; i < fluidInputs.size(); i++) {
			FluidStack s = fluidInputs.get(i);
			infos[idx++] = new FluidTankInfo(s == null ? null : s.copy(), cap);
		}
		for (int i = 0; i < fluidOutputs.size(); i++) {
			FluidStack s = fluidOutputs.get(i);
			infos[idx++] = new FluidTankInfo(s == null ? null : s.copy(), cap);
		}
		return infos;
	}

	@Override
	public boolean canFill(ForgeDirection aSide, Fluid aFluid) {
		if (aFluid == null || fluidInputs.isEmpty()) return false;
		for (int i = 0; i < fluidInputs.size(); i++) {
			FluidStack s = fluidInputs.get(i);
			if (s == null || (s.getFluid() == aFluid && s.amount < getCapacity())) return true;
		}
		return false;
	}
	
	@Override
	public boolean canDrain(ForgeDirection aSide, Fluid aFluid) {
		for (int i = 0; i < fluidOutputs.size(); i++) {
			FluidStack s = fluidOutputs.get(i);
			if (GT_Utility.isFluidStackValid(s) && (aFluid == null || s.getFluid() == aFluid)) return true;
		}
		return false;
	}
	
	@Override
	public int fill(FluidStack resource, boolean doFill) {
		if (GT_Utility.isFluidStackValid(resource)) {
			List<FluidStack> fluidInputs = this.getFluidInputs();
			for (int i = 0; i < fluidInputs.size(); i++) {
				FluidStack stackInSlot = fluidInputs.get(i);
				if (GT_Utility.isFluidStackValid(stackInSlot)) {
					if (stackInSlot.isFluidEqual(resource)) {
						int space = getCapacity() - stackInSlot.amount;
						int toFill = resource.amount <= space  ? resource.amount : space;
						if (doFill) {
							stackInSlot.amount += toFill;
						}
						
						return toFill;
					}
				} else {
					int amount = Math.min(getCapacity(), resource.amount);
					FluidStack copy = resource.copy();
					copy.amount = amount;
					if (doFill)
						fluidInputs.set(i, copy);
					
					return amount;
				}
				
			}
		}
		
		return 0;
	}
	
	@Override
	public FluidStack drain(ForgeDirection aSide, FluidStack aFluid, boolean doDrain) {
		if (GT_Utility.isFluidStackValid(aFluid)) 
		for (int i = 0; i < fluidOutputs.size(); i++) {
			FluidStack stackInSlot = fluidOutputs.get(i);
			if (GT_Utility.isFluidStackValid(stackInSlot) && aFluid.isFluidEqual(stackInSlot)) {
				int amount = Math.min(aFluid.amount, stackInSlot.amount);
				FluidStack result = stackInSlot.copy();
				result.amount = amount;
				if (doDrain) {
					if (stackInSlot.amount == amount) {
						fluidOutputs.set(i, null);
					} else stackInSlot.amount -= amount;
				}
				
				return result;
			}
		}
		
		return null;
	}
	
	@Override
	public FluidStack drain(ForgeDirection aSide, int maxDrain, boolean doDrain) {
		for (int i = 0; i < fluidOutputs.size(); i++) {
			FluidStack stackInSlot = fluidOutputs.get(i);
			if (GT_Utility.isFluidStackValid(stackInSlot)) {
				int amount = Math.min(maxDrain, stackInSlot.amount);
				FluidStack result = stackInSlot.copy();
				result.amount = amount;
				if (doDrain) {
					if (stackInSlot.amount == amount) {
						fluidOutputs.set(i, null);
					} else stackInSlot.amount -= amount;
				}
				
				return result;
			}
		}
		
		return null;
	}
}
