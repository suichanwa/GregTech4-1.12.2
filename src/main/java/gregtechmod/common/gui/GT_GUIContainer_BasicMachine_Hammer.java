package gregtechmod.common.gui;

import gregtechmod.api.gui.GT_GUIContainer_BasicMachine;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import net.minecraft.entity.player.InventoryPlayer;

/** Dummy subclass so the forge-hammer GUI can open the hammer recipe page without catching every basic machine. */
public class GT_GUIContainer_BasicMachine_Hammer extends GT_GUIContainer_BasicMachine {
	public GT_GUIContainer_BasicMachine_Hammer(InventoryPlayer aInventoryPlayer, IGregTechTileEntity aTileEntity, String aName, String aTextureFile, byte aProgressBarDirection, byte aProgressBarAmount) {
		super(aInventoryPlayer, aTileEntity, aName, aTextureFile, aProgressBarDirection, aProgressBarAmount);
	}
}
