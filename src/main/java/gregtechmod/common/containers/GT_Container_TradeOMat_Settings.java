package gregtechmod.common.containers;

import gregtechmod.api.interfaces.*;
import gregtechmod.api.gui.*;
import net.minecraft.entity.player.*;
import net.minecraft.item.*;
import gregtechmod.api.util.*;
import gregtechmod.common.network.SyncedField;
import gregtechmod.common.tileentities.storage.*;
import net.minecraft.inventory.*;

import com.google.gson.JsonObject;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GT_Container_TradeOMat_Settings extends GT_ContainerMetaTile_Machine {
	public final SyncedField<Integer> mPerformedTrades = new SyncedField<>("mPerformedTrades", new Integer(0));

	public GT_Container_TradeOMat_Settings(final InventoryPlayer aInventoryPlayer,
			final IGregTechTileEntity aTileEntity) {
		super(aInventoryPlayer, aTileEntity);
	}

	@Override
	public void addSlots(final InventoryPlayer aInventoryPlayer) {
		this.addSlotToContainer(new Slot((IInventory) this.mTileEntity, 66, 152, 32));
		this.addSlotToContainer(new GT_Slot_Holo((IInventory) this.mTileEntity, 64, 8, 23, false, false, 0));
		this.addSlotToContainer(new GT_Slot_Holo((IInventory) this.mTileEntity, 65, 8, 41, false, false, 0));
	}

	@Override
	public ItemStack slotClick(final int aSlotIndex, final int aMouseclick, net.minecraft.inventory.ClickType aClickType,
			final EntityPlayer aPlayer) {
		int aShifthold = aClickType == null ? 0 : aClickType.ordinal();
		if (aSlotIndex < 1 || aSlotIndex > 2) {
			return super.slotClick(aSlotIndex, aMouseclick, aClickType, aPlayer);
		}
		final Slot tSlot = (Slot) this.inventorySlots.get(aSlotIndex);
		if (tSlot != null) {
			final ItemStack tStack = aPlayer.inventory.getItemStack();
			if (tStack != null) {
				tSlot.putStack(GT_Utility.copy(tStack));
			} else if (tSlot.getStack() != null) {
				if (aMouseclick == 0) {
					final ItemStack func_75211_c = tSlot.getStack();
					func_75211_c.shrink(((aShifthold == 1) ? 8 : 1));
					if (tSlot.getStack().getCount() <= 0) {
						tSlot.putStack((ItemStack) null);
					}
				} else {
					final ItemStack func_75211_c2 = tSlot.getStack();
					func_75211_c2.grow(((aShifthold == 1) ? 8 : 1));
					if (tSlot.getStack().getCount() > tSlot.getStack().getMaxStackSize()) {
						tSlot.getStack().setCount(tSlot.getStack().getMaxStackSize());
					}
				}
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public void prepareChanges(JsonObject data, boolean force) {
		super.prepareChanges(data, force);
		mPerformedTrades.updateAndWriteChanges(data, force, ((GT_MetaTileEntity_TradeOMat) this.mTileEntity.getMetaTileEntity()).mPerformedTrades);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void processChanges(JsonObject data) {
		super.processChanges(data);
		mPerformedTrades.readChanges(data);
	}

	@Override
	public int getSlotCount() {
		return 1;
	}

	@Override
	public int getShiftClickSlotCount() {
		return 1;
	}
}
