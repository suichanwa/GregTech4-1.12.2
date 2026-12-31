package gregtechmod.common.containers;

import java.util.List;

import com.google.gson.JsonObject;

import gregtechmod.api.gui.GT_Slot_Output;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.metatileentity.implementations.BaseMultiFluidWorkable;
import gregtechmod.common.network.SyncedField;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GT_Container_DistillationTower extends MultiblockContainerBase {

	public final SyncedField<String[]> mFluidNames = new SyncedField<>("mFluidNames", new String[] { "", "", "", "", "" });
	public final SyncedField<Integer[]> mFluidAmounts = new SyncedField<>("mFluidAmounts", new Integer[] { 0, 0, 0, 0, 0 });

	public GT_Container_DistillationTower(InventoryPlayer aInventoryPlayer, IGregTechTileEntity aTileEntity) {
		super(aInventoryPlayer, aTileEntity);
	}
	
    public void addSlots(InventoryPlayer aInventoryPlayer) {
        addSlotToContainer(new Slot(mTileEntity, 0,  62,  41));
        addSlotToContainer(new Slot(mTileEntity, 1,  62,  59));
        addSlotToContainer(new GT_Slot_Output(mTileEntity, 2,  98,   5));
        addSlotToContainer(new GT_Slot_Output(mTileEntity, 3,  98,  23));
        addSlotToContainer(new GT_Slot_Output(mTileEntity, 4,  98,  41));
        addSlotToContainer(new GT_Slot_Output(mTileEntity, 5,  98,  59));
    }

    @Override
    public void prepareChanges(JsonObject data, boolean force) {
    	super.prepareChanges(data, force);
    	if (getMachine() instanceof BaseMultiFluidWorkable) {
    		BaseMultiFluidWorkable mte = (BaseMultiFluidWorkable) getMachine();
    		String[] names = new String[5];
    		Integer[] amounts = new Integer[5];
    		List<FluidStack> in = mte.getFluidInputs();
    		List<FluidStack> out = mte.getFluidOutputs();
    		FluidStack fs0 = in.isEmpty() ? null : in.get(0);
    		names[0] = (fs0 != null && fs0.getFluid() != null) ? FluidRegistry.getFluidName(fs0) : "";
    		amounts[0] = fs0 != null ? fs0.amount : 0;
    		for (int i = 0; i < 4; i++) {
    			FluidStack fs = i < out.size() ? out.get(i) : null;
    			names[i + 1] = (fs != null && fs.getFluid() != null) ? FluidRegistry.getFluidName(fs) : "";
    			amounts[i + 1] = fs != null ? fs.amount : 0;
    		}
    		mFluidNames.updateAndWriteChanges(data, force, names);
    		mFluidAmounts.updateAndWriteChanges(data, force, amounts);
    	}
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void processChanges(JsonObject data) {
    	super.processChanges(data);
    	mFluidNames.readChanges(data);
    	mFluidAmounts.readChanges(data);
    }
    
    public int getSlotCount() {
    	return 6;
    }

    public int getShiftClickSlotCount() {
    	return 2;
    }
}
