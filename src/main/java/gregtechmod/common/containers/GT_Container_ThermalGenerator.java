package gregtechmod.common.containers;

import gregtechmod.api.gui.GT_Container_BasicTank;
import gregtechmod.api.gui.GT_FluidSlot;
import gregtechmod.api.gui.GT_Slot_Output;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.metatileentity.implementations.GT_MetaTileEntity_BasicTank;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

public class GT_Container_ThermalGenerator extends GT_Container_BasicTank {

	public GT_Container_ThermalGenerator(InventoryPlayer aInventoryPlayer, IGregTechTileEntity aTileEntity) {
		super(aInventoryPlayer, aTileEntity);
	}

	@Override
	public void addSlots(InventoryPlayer aInventoryPlayer) {
		addSlotToContainer(new Slot(mTileEntity, 0, 80, 17));
		addSlotToContainer(new GT_Slot_Output(mTileEntity, 1, 80, 53));
		GT_MetaTileEntity_BasicTank tank = (GT_MetaTileEntity_BasicTank) mTileEntity.getMetaTileEntity();
		addFluidSlot(new GT_FluidSlot(mTileEntity, 2, 57, 40, 0, tank.canTankBeEmptied(), tank.canTankBeFilled()).setRenderAmount(false).setRenderOverlay(false));
		addFluidSlot(new GT_FluidSlot(mTileEntity, 3, 107, 42, 1, true, false));
	}
}
