package gregtechmod.common.containers;

import gregtechmod.api.gui.GT_Slot_Holo;
import gregtechmod.api.util.GT_Utility;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import gregtechmod.compat.net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import gregtechmod.compat.net.minecraftforge.fluids.IFluidContainerItem;

public class GT_Container_Item_Destructopack extends Container {
	
	ItemStack mItem;
	
    public GT_Container_Item_Destructopack (InventoryPlayer aInventoryPlayer, ItemStack aItem) {
    	mItem = aItem;
    	
    	IInventory tInventory = new IInventory() {
			@Override public void setInventorySlotContents(int var1, ItemStack var2) {}
			@Override public void markDirty() {}
			@Override public ItemStack getStackInSlot(int var1) {return ItemStack.EMPTY;}
			@Override public int getSizeInventory() {return 0;}
			@Override public boolean isEmpty() {return true;}
			@Override public int getInventoryStackLimit() {return 0;}
			@Override public ItemStack decrStackSize(int var1, int var2) {return ItemStack.EMPTY;}
			@Override public ItemStack removeStackFromSlot(int var1) {return ItemStack.EMPTY;}
			@Override public boolean isUsableByPlayer(EntityPlayer var1) {return false;}
			@Override public void openInventory(EntityPlayer player) {}
			@Override public void closeInventory(EntityPlayer player) {}
			@Override public boolean isItemValidForSlot(int i, ItemStack itemstack) {return false;}
			@Override public int getField(int id) {return 0;}
			@Override public void setField(int id, int value) {}
			@Override public int getFieldCount() {return 0;}
			@Override public void clear() {}
			@Override public String getName() {return "";}
			@Override public boolean hasCustomName() {return false;}
			@Override public net.minecraft.util.text.ITextComponent getDisplayName() {return new net.minecraft.util.text.TextComponentString("");}
    	};
    	
    	addSlotToContainer(new GT_Slot_Holo(tInventory, 0, 80, 17, false, false, 1));
    	
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
            	addSlotToContainer(new Slot(aInventoryPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int i = 0; i < 9; i++) {
        	addSlotToContainer(new Slot(aInventoryPlayer, i, 8 + i * 18, 142));
        }
    }
    
    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }
	
	@Override
    public ItemStack slotClick(int aSlotIndex, int aMouseclick, net.minecraft.inventory.ClickType aClickType, EntityPlayer aPlayer) {
		int aShifthold = aClickType == null ? 0 : aClickType.ordinal();
    	if (aSlotIndex < 0) return super.slotClick(aSlotIndex, aMouseclick, aClickType, aPlayer);
    	
    	ItemStack ret = null;
    	if (aSlotIndex < 1) {
    		if (aPlayer.inventory.getItemStack() != null) {
    			
    			if (aShifthold == 1 || (ret = emtpyContainer(aPlayer.inventory.getItemStack(), aPlayer, aMouseclick == 0)) == null) {
	    			if (aMouseclick == 0) {
	    				if (aShifthold == 1) {
	    					for (int i = 0; i < aPlayer.inventory.getSizeInventory(); i++) {
	    						ItemStack tStack = aPlayer.inventory.getStackInSlot(i);
	    						if (tStack != null) {
	    							if (GT_Utility.areStacksEqual(tStack, aPlayer.inventory.getItemStack())) {
	    								aPlayer.inventory.setInventorySlotContents(i, null);
	    							}
	    						}
	    					}
	    				}
	    				aPlayer.inventory.setItemStack(null);
	    			} else if (aPlayer.inventory.getItemStack().getCount() < 2) {
	    				aPlayer.inventory.setItemStack(null);
	    			} else {
	    				aPlayer.inventory.getItemStack().shrink(1);
	    				ret = aPlayer.inventory.getItemStack();
	    			}
    			}
    		}
    		
    		return ret;
    	}
    	
    	return super.slotClick(aSlotIndex, aMouseclick, aClickType, aPlayer);
    }
	
	@Override
	public ItemStack transferStackInSlot(EntityPlayer par1EntityPlayer, int aSlotIndex) {
        Slot slotObject = (Slot)inventorySlots.get(aSlotIndex);
        slotObject.putStack(ItemStack.EMPTY);
        return ItemStack.EMPTY;
	}
	
	protected ItemStack emtpyContainer(ItemStack held, EntityPlayer player, boolean leftClick) {
		ItemStack result = null;

		if (held.getCount() > 1) {
			ItemStack copy = this.getContainer(GT_Utility.copyAmount(1, held));
			if (copy != null) {
				if (leftClick) {
					copy.setCount(held.getCount());
					player.inventory.setItemStack(copy);
					result = copy;
				} else {
					held.shrink(1);
					player.inventory.addItemStackToInventory(copy);
					result = held;
				}
			}
		} else {
			result = getContainer(held);
			if (result != null)
				player.inventory.setItemStack(result);
		}
		
		return result;
	}
	
	/**
	 * Gets an empty container of stack
	 * @return null if no fluid in stack, otherwise will return container stack
	 */
	public ItemStack getContainer(ItemStack item) {
		if (FluidContainerRegistry.isContainer(item))
			return FluidContainerRegistry.drainFluidContainer(item);
		else if (item.getItem() instanceof IFluidContainerItem) {
			FluidStack fl = ((IFluidContainerItem)item.getItem()).drain(item, Integer.MAX_VALUE, true);
			if (fl != null && fl.amount > 0)
				return item;
		}
		
		return null;
	}
}
