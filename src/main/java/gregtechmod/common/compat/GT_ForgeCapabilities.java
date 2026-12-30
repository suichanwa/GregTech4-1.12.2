package gregtechmod.common.compat;

import gregtechmod.api.metatileentity.BaseMetaTileEntity;
import gregtechmod.compat.net.minecraftforge.common.util.ForgeDirection;
import gregtechmod.compat.net.minecraftforge.fluids.IFluidHandler;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.capability.FluidTankProperties;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.items.IItemHandler;

/**
 * Forge 1.12.2 capability adapters between GregTech 4 tiles/pipes and modern
 * capability-based mods such as Thermal Dynamics ducts.
 */
public final class GT_ForgeCapabilities {
	public static final int RF_PER_EU = 4;

	private GT_ForgeCapabilities() {}

	public static final class ItemHandlerAdapter implements IItemHandler {
		private final IInventory inventory;
		private final ISidedInventory sided;
		private final EnumFacing side;

		public ItemHandlerAdapter(IInventory inventory, EnumFacing side) {
			this.inventory = inventory;
			this.sided = inventory instanceof ISidedInventory ? (ISidedInventory) inventory : null;
			this.side = side;
		}

		private int[] slots() {
			if (sided != null && side != null) {
				int[] s = sided.getSlotsForFace(side);
				return s == null ? new int[0] : s;
			}
			int size = inventory.getSizeInventory();
			int[] all = new int[size];
			for (int i = 0; i < size; i++) all[i] = i;
			return all;
		}

		private int mapSlot(int slot) {
			int[] s = slots();
			return (slot >= 0 && slot < s.length) ? s[slot] : -1;
		}

		@Override
		public int getSlots() {
			return slots().length;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			int idx = mapSlot(slot);
			if (idx < 0) return ItemStack.EMPTY;
			ItemStack stack = inventory.getStackInSlot(idx);
			return (stack == null || stack.isEmpty()) ? ItemStack.EMPTY : stack;
		}

		@Override
		public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
			if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
			int idx = mapSlot(slot);
			if (idx < 0) return stack;
			if (sided != null && side != null && !sided.canInsertItem(idx, stack, side)) return stack;
			if (!inventory.isItemValidForSlot(idx, stack)) return stack;

			ItemStack existing = inventory.getStackInSlot(idx);
			int limit = Math.min(stack.getMaxStackSize(), inventory.getInventoryStackLimit());
			if (existing == null || existing.isEmpty()) {
				int toInsert = Math.min(stack.getCount(), limit);
				if (toInsert <= 0) return stack;
				if (!simulate) {
					ItemStack copy = stack.copy();
					copy.setCount(toInsert);
					inventory.setInventorySlotContents(idx, copy);
					inventory.markDirty();
				}
				if (toInsert >= stack.getCount()) return ItemStack.EMPTY;
				ItemStack rem = stack.copy();
				rem.shrink(toInsert);
				return rem;
			}

			if (!ItemStack.areItemsEqual(existing, stack) || !ItemStack.areItemStackTagsEqual(existing, stack)) return stack;
			int space = limit - existing.getCount();
			if (space <= 0) return stack;
			int toInsert = Math.min(stack.getCount(), space);
			if (!simulate) {
				ItemStack merged = existing.copy();
				merged.grow(toInsert);
				inventory.setInventorySlotContents(idx, merged);
				inventory.markDirty();
			}
			if (toInsert >= stack.getCount()) return ItemStack.EMPTY;
			ItemStack rem = stack.copy();
			rem.shrink(toInsert);
			return rem;
		}

		@Override
		public ItemStack extractItem(int slot, int amount, boolean simulate) {
			if (amount <= 0) return ItemStack.EMPTY;
			int idx = mapSlot(slot);
			if (idx < 0) return ItemStack.EMPTY;
			ItemStack existing = inventory.getStackInSlot(idx);
			if (existing == null || existing.isEmpty()) return ItemStack.EMPTY;
			if (sided != null && side != null && !sided.canExtractItem(idx, existing, side)) return ItemStack.EMPTY;

			int toExtract = Math.min(amount, existing.getCount());
			if (!simulate) {
				ItemStack out = inventory.decrStackSize(idx, toExtract);
				inventory.markDirty();
				return out == null ? ItemStack.EMPTY : out;
			}
			ItemStack out = existing.copy();
			out.setCount(toExtract);
			return out;
		}

		@Override
		public int getSlotLimit(int slot) {
			return inventory.getInventoryStackLimit();
		}
	}

	public static final class FluidHandlerAdapter implements net.minecraftforge.fluids.capability.IFluidHandler {
		private final IFluidHandler handler;
		private final ForgeDirection dir;

		public FluidHandlerAdapter(IFluidHandler handler, EnumFacing side) {
			this.handler = handler;
			this.dir = side == null ? ForgeDirection.UNKNOWN : ForgeDirection.getOrientation(side.getIndex());
		}

		@Override
		public IFluidTankProperties[] getTankProperties() {
			FluidTankInfo[] infos = handler.getTankInfo(dir);
			if (infos == null || infos.length == 0) return new IFluidTankProperties[0];
			IFluidTankProperties[] props = new IFluidTankProperties[infos.length];
			for (int i = 0; i < infos.length; i++) {
				FluidTankInfo info = infos[i];
				FluidStack fluid = info == null ? null : info.fluid;
				int cap = info == null ? 0 : info.capacity;
				props[i] = new FluidTankProperties(fluid, cap, true, true);
			}
			return props;
		}

		@Override
		public int fill(FluidStack resource, boolean doFill) {
			if (resource == null || resource.amount <= 0) return 0;
			return handler.fill(dir, resource, doFill);
		}

		@Override
		public FluidStack drain(FluidStack resource, boolean doDrain) {
			if (resource == null || resource.amount <= 0) return null;
			return handler.drain(dir, resource, doDrain);
		}

		@Override
		public FluidStack drain(int maxDrain, boolean doDrain) {
			if (maxDrain <= 0) return null;
			return handler.drain(dir, maxDrain, doDrain);
		}
	}

	public static final class CompatFluidHandlerWrapper implements IFluidHandler {
		private final net.minecraftforge.fluids.capability.IFluidHandler delegate;

		public CompatFluidHandlerWrapper(net.minecraftforge.fluids.capability.IFluidHandler delegate) {
			this.delegate = delegate;
		}

		@Override
		public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
			return resource == null ? 0 : delegate.fill(resource, doFill);
		}

		@Override
		public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
			return resource == null ? null : delegate.drain(resource, doDrain);
		}

		@Override
		public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
			return maxDrain <= 0 ? null : delegate.drain(maxDrain, doDrain);
		}

		@Override
		public boolean canFill(ForgeDirection from, Fluid fluid) {
			return true;
		}

		@Override
		public boolean canDrain(ForgeDirection from, Fluid fluid) {
			return true;
		}

		@Override
		public FluidTankInfo[] getTankInfo(ForgeDirection from) {
			IFluidTankProperties[] props = delegate.getTankProperties();
			if (props == null || props.length == 0) return new FluidTankInfo[0];
			FluidTankInfo[] infos = new FluidTankInfo[props.length];
			for (int i = 0; i < props.length; i++) {
				IFluidTankProperties p = props[i];
				infos[i] = p == null ? new FluidTankInfo(null, 0) : new FluidTankInfo(p.getContents(), p.getCapacity());
			}
			return infos;
		}
	}

	public static final class EnergyStorageAdapter implements IEnergyStorage {
		private final BaseMetaTileEntity tile;
		private final byte side;

		public EnergyStorageAdapter(BaseMetaTileEntity tile, EnumFacing facing) {
			this.tile = tile;
			this.side = facing == null ? 6 : (byte) facing.getIndex();
		}

		@Override
		public int receiveEnergy(int maxReceive, boolean simulate) {
			if (maxReceive <= 0 || !canReceive()) return 0;
			int euSpace = tile.getEUCapacity() - tile.getStoredEU();
			if (euSpace <= 0) return 0;
			int eu = Math.min(euSpace, maxReceive / RF_PER_EU);
			if (eu <= 0) return 0;
			if (!simulate) {
				tile.increaseStoredEnergyUnits(eu, false);
			}
			return eu * RF_PER_EU;
		}

		@Override
		public int extractEnergy(int maxExtract, boolean simulate) {
			if (maxExtract <= 0 || !canExtract()) return 0;
			gregtechmod.api.metatileentity.MetaTileEntity mte = tile.getMetaTileEntity() instanceof gregtechmod.api.metatileentity.MetaTileEntity
				? (gregtechmod.api.metatileentity.MetaTileEntity) tile.getMetaTileEntity() : null;
			int minEu = mte == null ? 0 : mte.getMinimumStoredEU();
			int euAvail = tile.getStoredEU() - minEu;
			if (euAvail <= 0) return 0;
			int eu = Math.min(euAvail, maxExtract / RF_PER_EU);
			if (eu <= 0) return 0;
			if (!simulate) {
				tile.decreaseStoredEU(eu, true);
			}
			return eu * RF_PER_EU;
		}

		@Override
		public int getEnergyStored() {
			long rf = (long) tile.getStoredEU() * RF_PER_EU;
			return rf > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) Math.max(0L, rf);
		}

		@Override
		public int getMaxEnergyStored() {
			long rf = (long) tile.getEUCapacity() * RF_PER_EU;
			return rf > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) Math.max(0L, rf);
		}

		@Override
		public boolean canExtract() {
			if (!(tile.getMetaTileEntity() instanceof gregtechmod.api.metatileentity.MetaTileEntity)) return false;
			gregtechmod.api.metatileentity.MetaTileEntity mte = (gregtechmod.api.metatileentity.MetaTileEntity) tile.getMetaTileEntity();
			return mte.isEnetOutput() && (side == 6 || tile.outputsEnergyTo(side));
		}

		@Override
		public boolean canReceive() {
			if (!(tile.getMetaTileEntity() instanceof gregtechmod.api.metatileentity.MetaTileEntity)) return false;
			gregtechmod.api.metatileentity.MetaTileEntity mte = (gregtechmod.api.metatileentity.MetaTileEntity) tile.getMetaTileEntity();
			return mte.isEnetInput() && (side == 6 || tile.inputEnergyFrom(side));
		}
	}
}
