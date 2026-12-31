package gregtechmod.common.covers;

import gregtechmod.api.interfaces.ICoverable;
import gregtechmod.api.util.GT_CoverBehavior;

public class GT_Cover_Redstone extends GT_Cover_Passthrough {
	public GT_Cover_Redstone() {
		super(-2);
	}
	
	@Override
	public boolean isSimpleCover() {
		return true;
	}
}