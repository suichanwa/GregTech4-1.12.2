package gregtechmod.common.covers;

import gregtechmod.api.interfaces.ICoverable;
import gregtechmod.api.util.GT_CoverBehavior;
import gregtechmod.api.util.GT_Utility;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;

public class GT_Cover_EUMeter extends GT_Cover_Passthrough {
	
	public GT_Cover_EUMeter(ItemStack aStack) {
		super(aStack);
	}
	
	private static void emitScaled(byte aSide, int aCoverVariable, int stored, int capacity, ICoverable aTileEntity) {
		int scale = capacity / 15;
		int level = scale > 0 ? stored / scale : 0;
		aTileEntity.setOutputRedstoneSignal(aSide, (byte) (aCoverVariable % 2 == 0 ? level : (15 - level)));
	}

	@Override
	public int doCoverThings(byte aSide, byte aInputRedstone, int aCoverID, int aCoverVariable, ICoverable aTileEntity) {
		if (aCoverVariable < 2)       emitScaled(aSide, aCoverVariable, aTileEntity.getUniversalEnergyStored(), aTileEntity.getUniversalEnergyCapacity(), aTileEntity);
		else if (aCoverVariable < 4)  emitScaled(aSide, aCoverVariable, aTileEntity.getStoredEU(), aTileEntity.getEUCapacity(), aTileEntity);
		else if (aCoverVariable < 6)  emitScaled(aSide, aCoverVariable, aTileEntity.getStoredRF(), aTileEntity.getRFCapacity(), aTileEntity);
		else if (aCoverVariable < 8)  emitScaled(aSide, aCoverVariable, aTileEntity.getStoredSteam(), aTileEntity.getSteamCapacity(), aTileEntity);
		else if (aCoverVariable < 10) emitScaled(aSide, aCoverVariable, aTileEntity.getAverageElectricInput(), aTileEntity.getInputVoltage(), aTileEntity);
		else if (aCoverVariable < 12) emitScaled(aSide, aCoverVariable, aTileEntity.getAverageElectricOutput(), aTileEntity.getOutputVoltage() * aTileEntity.getOutputAmperage(), aTileEntity);
		return aCoverVariable;
	}
	
	@Override
	public int onCoverScrewdriverclick(byte aSide, int aCoverID, int aCoverVariable, ICoverable aTileEntity, EntityPlayer aPlayer, float aX, float aY, float aZ) {
		aCoverVariable=(aCoverVariable+1)%12;
		GT_Utility.sendChatToPlayer(aPlayer, new TextComponentTranslation("metatileentity.cover.drain.eu_meter." + aCoverVariable));
		return aCoverVariable;
	}
	
	@Override
	public boolean manipulatesSidedRedstoneOutput(byte aSide, int aCoverID, int aCoverVariable, ICoverable aTileEntity) {
		return true;
	}
	
	@Override
	public short getTickRate(byte aSide, int aCoverID, int aCoverVariable, ICoverable aTileEntity) {
		return 5;
	}
}
