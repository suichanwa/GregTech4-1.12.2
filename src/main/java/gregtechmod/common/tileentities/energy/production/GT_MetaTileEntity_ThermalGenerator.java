package gregtechmod.common.tileentities.energy.production;

import java.util.List;

import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.metatileentity.MetaTileEntity;
import gregtechmod.api.metatileentity.implementations.GT_MetaTileEntity_BasicGenerator;
import gregtechmod.api.recipe.RecipeMap;
import gregtechmod.api.util.ListAdapter;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

public class GT_MetaTileEntity_ThermalGenerator extends GT_MetaTileEntity_BasicGenerator {

	public GT_MetaTileEntity_ThermalGenerator(int aID, String aName, RecipeMap<?> recipeMap, int efficiency) {
		super(aID, aName, recipeMap, efficiency);
		mFluid = new FluidStack[2];
	}

	public GT_MetaTileEntity_ThermalGenerator(RecipeMap<?> recipeMap, int efficiency) {
		super(recipeMap, efficiency);
		mFluid = new FluidStack[2];
	}

	@Override public boolean isFacingValid(byte aFacing) { return false;}
	@Override public int maxEUOutput() {return this.getBaseMetaTileEntity().isAllowedToWork() ? 24 : 0;}
	@Override public void onRightclick(EntityPlayer aPlayer) {this.getBaseMetaTileEntity().openGUI(aPlayer, 119);}

	@Override
	public List<FluidStack> getFluidInputs() {
		return new ListAdapter<FluidStack>(mFluid, 0, 0);
	}

	@Override
	public List<FluidStack> getFluidOutputs() {
		return new ListAdapter<FluidStack>(mFluid, 1, 1);
	}

	@Override
	public FluidStack getDrainableStack() {
		return mFluid[1];
	}

	@Override
	public FluidStack setDrainableStack(FluidStack aFluid) {
		mFluid[1] = aFluid;
		return mFluid[1];
	}

	@Override
	public void onPreTick() {
		if (getBaseMetaTileEntity().isServerSide() && isFluidChangingAllowed() && mFluid[1] != null && mFluid[1].amount <= 0) {
			mFluid[1] = null;
		}
		super.onPreTick();
	}

	@Override
	public void saveNBTData(NBTTagCompound aNBT) {
		super.saveNBTData(aNBT);
		if (mFluid[1] != null) {
			try {
				aNBT.setTag("mLiquidOut", mFluid[1].writeToNBT(new NBTTagCompound()));
			} catch (Throwable e) {}
		}
	}

	@Override
	public void loadNBTData(NBTTagCompound aNBT) {
		super.loadNBTData(aNBT);
		mFluid[1] = FluidStack.loadFluidStackFromNBT(aNBT.getCompoundTag("mLiquidOut"));
	}
	
	@Override
	public MetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
		return new GT_MetaTileEntity_ThermalGenerator(recipeLogic.recipeMap, efficiency);
	}

	@Override
	public int getTextureIndex(byte aSide, byte aFacing, boolean aActive, boolean aRedstone) {
		return aSide == 0 ? 38 : (aSide == 1 ? (aActive ? 84 : 83) : 36);
	}

	@Override
	public String getDescription() {
		return "metatileentity.GT_ThermalGenerator.tooltip";
	}
}