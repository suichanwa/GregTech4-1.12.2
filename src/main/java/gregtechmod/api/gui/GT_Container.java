package gregtechmod.api.gui;

import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_Utility;
import gregtechmod.common.network.GT_NetworkHandler;
import gregtechmod.common.network.packet.FluidInventoryPacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/**
 * NEVER INCLUDE THIS FILE IN YOUR MOD!!!
 * 
 * Main Container-Class, used for all my GUIs
 */
public class GT_Container extends Container {
    public IGregTechTileEntity mTileEntity;
	public InventoryPlayer mPlayerInventory;
	public List<GT_FluidSlot> fluidSlots;
	public List<FluidStack> fluidInventory;
	
	protected int updateTimer;
	
    public GT_Container(InventoryPlayer aPlayerInventory, IGregTechTileEntity aTileEntityInventory) {
        mTileEntity = aTileEntityInventory;
        mPlayerInventory = aPlayerInventory;
        fluidSlots = new ArrayList<>();
        fluidInventory = new ArrayList<>();
    }
    
    /**
     * To add the Slots to your GUI
     */
    public void addSlots(InventoryPlayer aPlayerInventory) {
    	//
    }
    
    public void addFluidSlot(GT_FluidSlot slot) {
    	addSlotToContainer(slot);
    	fluidInventory.add(null);
    	fluidSlots.add(slot);
    }
    
    /**
     * Amount of regular Slots in the GUI (so, non-HoloSlots)
     */
    public int getSlotCount() {
    	return 0;
    }
    
    /**
     * Amount of ALL Slots in the GUI including HoloSlots and ArmorSlots, but excluding regular Player Slots
     */
    protected final int getAllSlotCount() {
    	if (inventorySlots != null) {
    		if (doesBindPlayerInventory()) return inventorySlots.size()-36;
    		return inventorySlots.size();
    	}
    	return getSlotCount();
    }
    
    /**
     * Start-Index of the usable Slots (the first non-HoloSlot)
     */
    public int getSlotStartIndex() {
    	return 0;
    }
    
    /**
     * Amount of Slots in the GUI the player can Shift-Click into. Uses also getSlotStartIndex
     */
    public int getShiftClickSlotCount() {
    	return 0;
    }

    /**
     * Is Player-Inventory visible?
     */
    public boolean doesBindPlayerInventory() {
    	return true;
    }
    
    /**
     * Override this Function with something like "return mTileEntity.isUseableByPlayer(aPlayer);"
     */
    @Override
    public boolean canInteractWith(EntityPlayer aPlayer) {
        return false;
    }
    
	protected void bindPlayerInventory(InventoryPlayer aInventoryPlayer) {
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
	public ItemStack slotClick(int aSlotIndex, int aMouseclick, net.minecraft.inventory.ClickType aClickType, EntityPlayer aPlayer) {
		int aShifthold = aClickType == null ? 0 : aClickType.ordinal();
    	Slot aSlot;
    	
    	if (aSlotIndex >= 0) {
    		aSlot = (Slot) inventorySlots.get(aSlotIndex);
    		
    		if (aSlot == null || aSlot instanceof GT_Slot_Holo) return ItemStack.EMPTY;
    		if (aSlot instanceof GT_FluidSlot) if(((GT_FluidSlot)aSlot).onClick(aMouseclick, aShifthold, aPlayer)) {
    			mTileEntity.markDirty();
    			return ItemStack.EMPTY; 
    		}
    		if (!(aSlot instanceof GT_Slot_Armor)) if (aSlotIndex < getAllSlotCount()) if (aSlotIndex < getSlotStartIndex() || aSlotIndex >= getSlotStartIndex() + getSlotCount()) return ItemStack.EMPTY;
    	}
    	
    	try {return super.slotClick(aSlotIndex, aMouseclick, aClickType, aPlayer);} catch (Throwable e) {GT_Log.log.catching(e);}
    	
        ItemStack rStack = null;
        InventoryPlayer aPlayerInventory = aPlayer.inventory;
        ItemStack tTempStack;
        int tTempStackSize;
        ItemStack aHoldStack;
        
        if ((aShifthold == 0 || aShifthold == 1) && (aMouseclick == 0 || aMouseclick == 1)) {
            if (aSlotIndex == -999) {
                if (aPlayerInventory.getItemStack() != null && aSlotIndex == -999) {
                    if (aMouseclick == 0) {
//                        aPlayer.dropPlayerItem(aPlayerInventory.getItemStack());
                        aPlayerInventory.setItemStack((ItemStack)null);
                    }
                    if (aMouseclick == 1) {
//                        aPlayer.dropPlayerItem(aPlayerInventory.getItemStack().splitStack(1));
                        if (aPlayerInventory.getItemStack().getCount() == 0) {
                            aPlayerInventory.setItemStack((ItemStack)null);
                        }
                    }
                }
            } else if (aShifthold == 1) {
                aSlot = (Slot)this.inventorySlots.get(aSlotIndex);
                if (aSlot != null && aSlot.canTakeStack(aPlayer)) {
                    tTempStack = this.transferStackInSlot(aPlayer, aSlotIndex);
                    if (tTempStack != null) {
                        rStack = GT_Utility.copy(tTempStack);
                        if (aSlot.getStack() != null && aSlot.getStack().getItem() == tTempStack.getItem()) {
                            slotClick(aSlotIndex, aMouseclick, aClickType, aPlayer);
                        }
                    }
                }
            } else {
                if (aSlotIndex < 0) {
                    return ItemStack.EMPTY;
                }
                aSlot = (Slot)this.inventorySlots.get(aSlotIndex);
                if (aSlot != null) {
                    tTempStack = aSlot.getStack();
                    ItemStack var13 = aPlayerInventory.getItemStack();
                    if (tTempStack != null) {
                        rStack = GT_Utility.copy(tTempStack);
                    }
                    if (tTempStack == null) {
                        if (var13 != null && aSlot.isItemValid(var13)) {
                            tTempStackSize = aMouseclick == 0 ? var13.getCount() : 1;
                            if (tTempStackSize > aSlot.getSlotStackLimit()) {
                                tTempStackSize = aSlot.getSlotStackLimit();
                            }
                            aSlot.putStack(var13.splitStack(tTempStackSize));

                            if (var13.getCount() == 0) {
                                aPlayerInventory.setItemStack((ItemStack)null);
                            }
                        }
                    } else if (aSlot.canTakeStack(aPlayer)) {
                        if (var13 == null) {
                            tTempStackSize = aMouseclick == 0 ? tTempStack.getCount() : (tTempStack.getCount() + 1) / 2;
                            aHoldStack = aSlot.decrStackSize(tTempStackSize);
                            aPlayerInventory.setItemStack(aHoldStack);
                            if (tTempStack.getCount() == 0) {
                                aSlot.putStack((ItemStack)null);
                            }
                            aSlot.onTake(aPlayer, aPlayerInventory.getItemStack());
                        } else if (aSlot.isItemValid(var13)) {
                            if (tTempStack.getItem() == var13.getItem() && tTempStack.getItemDamage() == var13.getItemDamage() && ItemStack.areItemStackTagsEqual(tTempStack, var13)) {
                                tTempStackSize = aMouseclick == 0 ? var13.getCount() : 1;
                                if (tTempStackSize > aSlot.getSlotStackLimit() - tTempStack.getCount()) {
                                    tTempStackSize = aSlot.getSlotStackLimit() - tTempStack.getCount();
                                }
                                if (tTempStackSize > var13.getMaxStackSize() - tTempStack.getCount()) {
                                    tTempStackSize = var13.getMaxStackSize() - tTempStack.getCount();
                                }
                                var13.splitStack(tTempStackSize);
                                if (var13.getCount() == 0) {
                                    aPlayerInventory.setItemStack((ItemStack)null);
                                }
                                tTempStack.grow(tTempStackSize);
                            } else if (var13.getCount() <= aSlot.getSlotStackLimit()) {
                                aSlot.putStack(var13);
                                aPlayerInventory.setItemStack(tTempStack);
                            }
                        } else if (tTempStack.getItem() == var13.getItem() && var13.getMaxStackSize() > 1 && (!tTempStack.getHasSubtypes() || tTempStack.getItemDamage() == var13.getItemDamage()) && ItemStack.areItemStackTagsEqual(tTempStack, var13)) {
                            tTempStackSize = tTempStack.getCount();

                            if (tTempStackSize > 0 && tTempStackSize + var13.getCount() <= var13.getMaxStackSize()) {
                                var13.grow(tTempStackSize);
                                tTempStack = aSlot.decrStackSize(tTempStackSize);

                                if (tTempStack.getCount() == 0) {
                                    aSlot.putStack((ItemStack)null);
                                }

                                aSlot.onTake(aPlayer, aPlayerInventory.getItemStack());
                            }
                        }
                    }
                    aSlot.onSlotChanged();
                }
            }
        } else if (aShifthold == 2 && aMouseclick >= 0 && aMouseclick < 9) {
            aSlot = (Slot)this.inventorySlots.get(aSlotIndex);

            if (aSlot.canTakeStack(aPlayer)) {
                tTempStack = aPlayerInventory.getStackInSlot(aMouseclick);
                boolean var9 = tTempStack == null || aSlot.inventory == aPlayerInventory && aSlot.isItemValid(tTempStack);
                tTempStackSize = -1;

                if (!var9) {
                    tTempStackSize = aPlayerInventory.getFirstEmptyStack();
                    var9 |= tTempStackSize > -1;
                }

                if (aSlot.getHasStack() && var9) {
                    aHoldStack = aSlot.getStack();
                    aPlayerInventory.setInventorySlotContents(aMouseclick, aHoldStack);

                    if ((aSlot.inventory != aPlayerInventory || !aSlot.isItemValid(tTempStack)) && tTempStack != null) {
                        if (tTempStackSize > -1) {
                            aPlayerInventory.addItemStackToInventory(tTempStack);
                            aSlot.decrStackSize(aHoldStack.getCount());
                            aSlot.putStack((ItemStack)null);
                            aSlot.onTake(aPlayer, aHoldStack);
                        }
                    } else {
                        aSlot.decrStackSize(aHoldStack.getCount());
                        aSlot.putStack(tTempStack);
                        aSlot.onTake(aPlayer, aHoldStack);
                    }
                } else if (!aSlot.getHasStack() && tTempStack != null && aSlot.isItemValid(tTempStack)) {
                    aPlayerInventory.setInventorySlotContents(aMouseclick, (ItemStack)null);
                    aSlot.putStack(tTempStack);
                }
            }
        } else if (aShifthold == 3 && aPlayer.capabilities.isCreativeMode && aPlayerInventory.getItemStack() == null && aSlotIndex >= 0) {
            aSlot = (Slot)this.inventorySlots.get(aSlotIndex);
            if (aSlot != null && aSlot.getHasStack()) {
                tTempStack = GT_Utility.copy(aSlot.getStack());
                tTempStack.setCount(tTempStack.getMaxStackSize());
                aPlayerInventory.setItemStack(tTempStack);
            }
        }
        return rStack == null ? ItemStack.EMPTY : rStack;
	}
    
    @Override
	public ItemStack transferStackInSlot(EntityPlayer aPlayer, int aSlotIndex) {
        ItemStack stack = ItemStack.EMPTY;
        if (aSlotIndex < 0 || aSlotIndex >= inventorySlots.size()) return ItemStack.EMPTY;
        Slot slotObject = (Slot)inventorySlots.get(aSlotIndex);
        
        //null checks and checks if the item can be stacked (maxStackSize > 1)
        if (getSlotCount() > 0 && slotObject != null && slotObject.getHasStack() && !(slotObject instanceof GT_Slot_Holo)) {
            ItemStack stackInSlot = slotObject.getStack();
            stack = GT_Utility.copy(stackInSlot);
            if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
            
            //TileEntity -> Player
            if (aSlotIndex < getAllSlotCount()) {
            	if (!doesBindPlayerInventory() || !mergeItemStack(stackInSlot, getAllSlotCount(), getAllSlotCount()+36, true)) {
            		return ItemStack.EMPTY;
                }
            //Player -> TileEntity
            } else if (!mergeItemStack(stackInSlot, getSlotStartIndex(), getSlotStartIndex()+getShiftClickSlotCount(), false)) {
                return ItemStack.EMPTY;
            }

            if (stackInSlot.isEmpty() || stackInSlot.getCount() <= 0) {
                slotObject.putStack(ItemStack.EMPTY);
            } else {
                slotObject.onSlotChanged();
            }
            if (stackInSlot.getCount() == stack.getCount()) {
                return ItemStack.EMPTY;
            }
            slotObject.onTake(aPlayer, stackInSlot);
        }
        return stack;
	}
    
    /**
     * merges provided ItemStack with the first avaliable one in the container/player inventory
     */
    @Override
    protected boolean mergeItemStack(ItemStack aStack, int aStartIndex, int aSlotCount, boolean par4) {
        boolean var5 = false;
        int var6 = aStartIndex;
        
        if (par4) {
            var6 = aSlotCount - 1;
        }

        Slot var7;
        ItemStack var8;

        if (aStack.isStackable()) {
            while (aStack.getCount() > 0 && (!par4 && var6 < aSlotCount || par4 && var6 >= aStartIndex)) {
                var7 = (Slot)this.inventorySlots.get(var6);
                var8 = var7.getStack();
                
                if (!(var7 instanceof GT_Slot_Holo) && !(var7 instanceof GT_Slot_Output) && !(var7 instanceof GT_FluidSlot) && (par4 || var7.isItemValid(aStack)) && var8 != null && !var8.isEmpty() && var8.getItem() == aStack.getItem() && (!aStack.getHasSubtypes() || aStack.getItemDamage() == var8.getItemDamage()) && ItemStack.areItemStackTagsEqual(aStack, var8)) {
                    int var9 = var8.getCount() + aStack.getCount();

                    if (var9 <= aStack.getMaxStackSize()) {
                        aStack.setCount(0);
                        var8.setCount(var9);
                        var7.onSlotChanged();
                        var5 = true;
                    } else if (var8.getCount() < aStack.getMaxStackSize()) {
                        aStack.shrink(aStack.getMaxStackSize() - var8.getCount());
                        var8.setCount(aStack.getMaxStackSize());
                        var7.onSlotChanged();
                        var5 = true;
                    }
                }
                
                if (par4) {
                    --var6;
                } else {
                    ++var6;
                }
            }
        }

        if (aStack.getCount() > 0)
        {
            if (par4)
            {
                var6 = aSlotCount - 1;
            }
            else
            {
                var6 = aStartIndex;
            }

            while (!par4 && var6 < aSlotCount || par4 && var6 >= aStartIndex)
            {
                var7 = (Slot)this.inventorySlots.get(var6);
                var8 = var7.getStack();

                if (!(var7 instanceof GT_Slot_Holo) && !(var7 instanceof GT_Slot_Output) && !(var7 instanceof GT_FluidSlot) && (par4 || var7.isItemValid(aStack)) && (var8 == null || var8.isEmpty()))
                {
                    var7.putStack(GT_Utility.copy(aStack));
                    var7.onSlotChanged();
                    aStack.setCount(0);
                    var5 = true;
                    break;
                }

                if (par4)
                {
                    --var6;
                }
                else
                {
                    ++var6;
                }
            }
        }

        return var5;
    }
    
    @Override
    protected Slot addSlotToContainer(Slot par1Slot) {
    	try {
    		return super.addSlotToContainer(par1Slot);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    	return par1Slot;
    }

    @SuppressWarnings("unchecked")
	@Override
    public void addListener(IContainerListener par1IContainerListener) {
    	try {
    		if (this.listeners.contains(par1IContainerListener)) {
                throw new IllegalArgumentException("Listener already listening");
            } else {
                this.listeners.add(par1IContainerListener);
                par1IContainerListener.sendAllContents(this, this.getInventory());
            	if (!fluidSlots.isEmpty()) {
            		Map<Integer, GT_FluidSlot> toUpdate = new HashMap<>();
            		for (int i = 0; i < fluidSlots.size(); ++i)
            			toUpdate.put(i, fluidSlots.get(i));
            		GT_NetworkHandler.sendPacket(new FluidInventoryPacket(toUpdate, this.windowId), (EntityPlayerMP)par1IContainerListener);
            	}
                this.detectAndSendChanges();
            }
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    }
    
    @Override
    public net.minecraft.util.NonNullList<ItemStack> getInventory() {
    	try {
    		return super.getInventory();
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    	return net.minecraft.util.NonNullList.create();
    }
    
    @Override
    public void removeListener(IContainerListener par1IContainerListener) {
    	try {
            super.removeListener(par1IContainerListener);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    }
    
    @Override
    public void detectAndSendChanges() {
    	try {
            super.detectAndSendChanges();

        	if (!fluidSlots.isEmpty() && ++updateTimer % 2 == 0) { // Added timer to update only 10 times per second
        		Map<Integer, GT_FluidSlot> toUpdate = new HashMap<>();
        		for (int i = 0; i < fluidSlots.size(); ++i)  {
        			GT_FluidSlot slot = fluidSlots.get(i);
        			FluidStack f1 = fluidInventory.get(i);
        			FluidStack f2 = slot.getFluid();
        			
        			if (!GT_Utility.areFluidStackSame(f1, f2)) {
        				f1 = f2 == null ? null : f2.copy();
        				fluidInventory.set(i, f1);
        				toUpdate.put(i, slot);
        			}
                }
        		
        		for (int j = 0; !toUpdate.isEmpty() && j < this.listeners.size(); ++j) {
					GT_NetworkHandler.sendPacket(new FluidInventoryPacket(toUpdate, this.windowId), ((EntityPlayerMP)this.listeners.get(j)));
                }
        	}
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    }
    
    @Override
    public boolean enchantItem(EntityPlayer par1EntityPlayer, int par2) {
    	try {
            return super.enchantItem(par1EntityPlayer, par2);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    	return false;
    }
    
    @Override
    public Slot getSlotFromInventory(IInventory par1IInventory, int par2) {
    	try {
            return super.getSlotFromInventory(par1IInventory, par2);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    	return null;
    }
    
    @Override
    public Slot getSlot(int par1) {
    	try {
    		if (this.inventorySlots.size() > par1) return super.getSlot(par1);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
        return null;
    }
    
    @Override
    public boolean canMergeSlot(ItemStack par1ItemStack, Slot par2Slot) {
    	try {
            return super.canMergeSlot(par1ItemStack, par2Slot);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
        return true;
    }
    
    protected void retrySlotClick(int par1, int par2, boolean par3, EntityPlayer par4EntityPlayer) {
    }
    
    @Override
    public void onContainerClosed(EntityPlayer par1EntityPlayer) {
    	try {
            super.onContainerClosed(par1EntityPlayer);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    }
    
    @Override
    public void onCraftMatrixChanged(IInventory par1IInventory) {
    	try {
            super.onCraftMatrixChanged(par1IInventory);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    }
    
    @Override
    public void putStackInSlot(int par1, ItemStack par2ItemStack) {
    	try {
            super.putStackInSlot(par1, par2ItemStack);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    }
    
    public void putStacksInSlots(ItemStack[] par1ArrayOfItemStack) {
    	if (par1ArrayOfItemStack == null) return;
    	for (int i = 0; i < par1ArrayOfItemStack.length; i++) putStackInSlot(i, par1ArrayOfItemStack[i]);
    }
    
    @Override
    public void updateProgressBar(int par1, int par2) {
    	try {
            super.updateProgressBar(par1, par2);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    }
    
    @Override
    public short getNextTransactionID(InventoryPlayer par1InventoryPlayer) {
    	try {
            return super.getNextTransactionID(par1InventoryPlayer);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    	return 0;
    }
    
    public boolean isPlayerNotUsingContainer(EntityPlayer par1EntityPlayer) {
    	return par1EntityPlayer == null || !this.listeners.contains(par1EntityPlayer);
    }
    
    public void setPlayerIsPresent(EntityPlayer par1EntityPlayer, boolean par2) {
    }
    
    protected void resetDrag() {
    	try {
            super.resetDrag();
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    }
    
    @Override
    public boolean canDragIntoSlot(Slot par1Slot) {
    	try {
            return super.canDragIntoSlot(par1Slot);
    	} catch(Throwable e) {
    		GT_Log.log.catching(e);
    	}
    	return true;
    }
}