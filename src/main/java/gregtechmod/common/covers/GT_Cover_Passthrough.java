package gregtechmod.common.covers;

import gregtechmod.api.interfaces.ICoverable;
import gregtechmod.api.util.GT_CoverBehavior;
import net.minecraft.item.ItemStack;

/**
 * Shared base for covers that allow energy, fluids, and items to pass through.
 */
abstract class GT_Cover_Passthrough extends GT_CoverBehavior {
	GT_Cover_Passthrough(ItemStack aStack) {
		super(aStack);
	}

	GT_Cover_Passthrough(int aCover) {
		super(aCover);
	}

	GT_Cover_Passthrough() {
		super();
	}

	@Override public boolean letsEnergyIn(byte aSide, int aCoverID, int aCoverVariable, ICoverable aTileEntity) { return true; }
	@Override public boolean letsEnergyOut(byte aSide, int aCoverID, int aCoverVariable, ICoverable aTileEntity) { return true; }
	@Override public boolean letsLiquidIn(byte aSide, int aCoverID, int aCoverVariable, ICoverable aTileEntity) { return true; }
	@Override public boolean letsLiquidOut(byte aSide, int aCoverID, int aCoverVariable, ICoverable aTileEntity) { return true; }
	@Override public boolean letsItemsIn(byte aSide, int aCoverID, int aCoverVariable, ICoverable aTileEntity) { return true; }
	@Override public boolean letsItemsOut(byte aSide, int aCoverID, int aCoverVariable, ICoverable aTileEntity) { return true; }
}
