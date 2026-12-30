package gregtechmod.api.metatileentity;

import java.lang.ref.SoftReference;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.interfaces.IHasWorldObjectAndCoords;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_Utility;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import gregtechmod.compat.net.minecraftforge.common.util.ForgeDirection;
import gregtechmod.compat.net.minecraftforge.fluids.IFluidHandler;

/**
 * Functions shared by the old tile entities and {@link BaseMetaTileEntity}.
 */
public abstract class BaseTileEntity extends TileEntity implements IHasWorldObjectAndCoords {
	/**
	 * If this TileEntity checks for the Chunk to be loaded before returning World based values.
	 * The AdvPump hacks this to false to ensure everything runs properly even when far Chunks are not actively loaded.
	 */
	public boolean ignoreUnloadedChunks = true;
	/** 1.7.10 tile coordinates. {@link #setPos} keeps them equal to {@link #getPos}. */
	public int xCoord, yCoord, zCoord;

	@Override
	public void setPos(BlockPos pos) {
		super.setPos(pos);
		if (pos != null) {
			xCoord = pos.getX();
			yCoord = pos.getY();
			zCoord = pos.getZ();
		}
	}

	/**
	 * Buffers adjacent TileEntities for faster access.
	 * "this" means that there is no TileEntity, while null means that it still needs to check.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	private final SoftReference<TileEntity>[] mBufferedTileEntities = new SoftReference[6];

	private final void clearNullMarkersFromTileEntityBuffer() {
		for (int i = 0; i < mBufferedTileEntities.length; i++) {
			SoftReference<TileEntity> reference = mBufferedTileEntities[i];
			if (reference != null && reference.get() != null) {
				if (reference.get() == this || reference.get().isInvalid()) {
					mBufferedTileEntities[i] = null;
				}
			}
		}
	}

	public void onPlaced() {}
	public void onRemoved() {}

	@Override public final World getWorld() { return world; }
	@Override public final int getXCoord() { return getPos().getX(); }
	@Override public final short getYCoord() { return (short) getPos().getY(); }
	@Override public final int getZCoord() { return getPos().getZ(); }
	@Override public final int getOffsetX(byte aSide, int aMultiplier) { return getXCoord() + ForgeDirection.getOrientation(aSide).offsetX * aMultiplier; }
	@Override public final short getOffsetY(byte aSide, int aMultiplier) { return (short) (getYCoord() + ForgeDirection.getOrientation(aSide).offsetY * aMultiplier); }
	@Override public final int getOffsetZ(byte aSide, int aMultiplier) { return getZCoord() + ForgeDirection.getOrientation(aSide).offsetZ * aMultiplier; }
	@Override public final boolean isServerSide() { return !world.isRemote; }
	@Override public final boolean isClientSide() { return world.isRemote; }
	@Override public final boolean openGUI(EntityPlayer aPlayer, int aID) { return openGUI(aPlayer, aID, GregTech_API.gregtechmod); }
	@Override public final boolean openGUI(EntityPlayer aPlayer, int aID, Object aMod) { if (aPlayer == null || aMod == null) return false; aPlayer.openGui(aMod, aID, world, getXCoord(), getYCoord(), getZCoord()); return true; }
	@Override public final int getRandomNumber(int aRange) { return world.rand.nextInt(aRange); }
	@Override public final Biome getBiome(int aX, int aZ) { return world.getBiome(new BlockPos(aX, 0, aZ)); }
	@Override public final Biome getBiome() { return getBiome(getXCoord(), getZCoord()); }
	@Override public final Block getBlockOffset(int aX, int aY, int aZ) { return getBlock(getXCoord() + aX, getYCoord() + aY, getZCoord() + aZ); }
	@Override public final Block getBlockAtSide(byte aSide) { return getBlockAtSideAndDistance(aSide, 1); }
	@Override public final Block getBlockAtSideAndDistance(byte aSide, int aDistance) { return getBlock(getOffsetX(aSide, aDistance), getOffsetY(aSide, aDistance), getOffsetZ(aSide, aDistance)); }
	@Override public final byte getMetaIDOffset(int aX, int aY, int aZ) { return getMetaID(getXCoord() + aX, getYCoord() + aY, getZCoord() + aZ); }
	@Override public final byte getMetaIDAtSide(byte aSide) { return getMetaIDAtSideAndDistance(aSide, 1); }
	@Override public final byte getMetaIDAtSideAndDistance(byte aSide, int aDistance) { return getMetaID(getOffsetX(aSide, aDistance), getOffsetY(aSide, aDistance), getOffsetZ(aSide, aDistance)); }
	@Override public final byte getLightLevelOffset(int aX, int aY, int aZ) { return getLightLevel(getXCoord() + aX, getYCoord() + aY, getZCoord() + aZ); }
	@Override public final byte getLightLevelAtSide(byte aSide) { return getLightLevelAtSideAndDistance(aSide, 1); }
	@Override public final byte getLightLevelAtSideAndDistance(byte aSide, int aDistance) { return getLightLevel(getOffsetX(aSide, aDistance), getOffsetY(aSide, aDistance), getOffsetZ(aSide, aDistance)); }
	@Override public final boolean getOpacityOffset(int aX, int aY, int aZ) { return getOpacity(getXCoord() + aX, getYCoord() + aY, getZCoord() + aZ); }
	@Override public final boolean getOpacityAtSide(byte aSide) { return getOpacityAtSideAndDistance(aSide, 1); }
	@Override public final boolean getOpacityAtSideAndDistance(byte aSide, int aDistance) { return getOpacity(getOffsetX(aSide, aDistance), getOffsetY(aSide, aDistance), getOffsetZ(aSide, aDistance)); }
	@Override public final boolean getSkyOffset(int aX, int aY, int aZ) { return getSky(getXCoord() + aX, getYCoord() + aY, getZCoord() + aZ); }
	@Override public final boolean getSkyAtSide(byte aSide) { return getSkyAtSideAndDistance(aSide, 1); }
	@Override public final boolean getSkyAtSideAndDistance(byte aSide, int aDistance) { return getSky(getOffsetX(aSide, aDistance), getOffsetY(aSide, aDistance), getOffsetZ(aSide, aDistance)); }
	@Override public final boolean getAirOffset(int aX, int aY, int aZ) { return getAir(getXCoord() + aX, getYCoord() + aY, getZCoord() + aZ); }
	@Override public final boolean getAirAtSide(byte aSide) { return getAirAtSideAndDistance(aSide, 1); }
	@Override public final boolean getAirAtSideAndDistance(byte aSide, int aDistance) { return getAir(getOffsetX(aSide, aDistance), getOffsetY(aSide, aDistance), getOffsetZ(aSide, aDistance)); }
	@Override public final TileEntity getTileEntityOffset(int aX, int aY, int aZ) { return getTileEntity(getXCoord() + aX, getYCoord() + aY, getZCoord() + aZ); }
	@Override public final TileEntity getTileEntityAtSideAndDistance(byte aSide, int aDistance) { if (aDistance == 1) return getTileEntityAtSide(aSide); return getTileEntity(getOffsetX(aSide, aDistance), getOffsetY(aSide, aDistance), getOffsetZ(aSide, aDistance)); }
	@Override public final IInventory getIInventory(int aX, int aY, int aZ) { TileEntity tTileEntity = getTileEntity(aX, aY, aZ); if (tTileEntity instanceof IInventory) return (IInventory) tTileEntity; return null; }
	@Override public final IInventory getIInventoryOffset(int aX, int aY, int aZ) { TileEntity tTileEntity = getTileEntityOffset(aX, aY, aZ); if (tTileEntity instanceof IInventory) return (IInventory) tTileEntity; return null; }
	@Override public final IInventory getIInventoryAtSide(byte aSide) { TileEntity tTileEntity = getTileEntityAtSide(aSide); if (tTileEntity instanceof IInventory) return (IInventory) tTileEntity; return null; }
	@Override public final IInventory getIInventoryAtSideAndDistance(byte aSide, int aDistance) { TileEntity tTileEntity = getTileEntityAtSideAndDistance(aSide, aDistance); if (tTileEntity instanceof IInventory) return (IInventory) tTileEntity; return null; }
	private IFluidHandler asCompatFluidHandler(TileEntity tTileEntity, net.minecraft.util.EnumFacing side) {
		if (tTileEntity == null) return null;
		if (tTileEntity instanceof IFluidHandler) return (IFluidHandler) tTileEntity;
		if (tTileEntity.hasCapability(net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, side)) {
			net.minecraftforge.fluids.capability.IFluidHandler cap = tTileEntity.getCapability(net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, side);
			if (cap != null) return new gregtechmod.common.compat.GT_ForgeCapabilities.CompatFluidHandlerWrapper(cap);
		}
		return null;
	}

	@Override public final IFluidHandler getITankContainer(int aX, int aY, int aZ) { return asCompatFluidHandler(getTileEntity(aX, aY, aZ), null); }
	@Override public final IFluidHandler getITankContainerOffset(int aX, int aY, int aZ) { return asCompatFluidHandler(getTileEntityOffset(aX, aY, aZ), null); }
	@Override public final IFluidHandler getITankContainerAtSide(byte aSide) {
		net.minecraft.util.EnumFacing opp = net.minecraft.util.EnumFacing.getFront(ForgeDirection.getOrientation(aSide).getOpposite().ordinal());
		return asCompatFluidHandler(getTileEntityAtSide(aSide), opp);
	}
	@Override public final IFluidHandler getITankContainerAtSideAndDistance(byte aSide, int aDistance) {
		net.minecraft.util.EnumFacing opp = net.minecraft.util.EnumFacing.getFront(ForgeDirection.getOrientation(aSide).getOpposite().ordinal());
		return asCompatFluidHandler(getTileEntityAtSideAndDistance(aSide, aDistance), opp);
	}
	@Override public final IGregTechTileEntity getIGregTechTileEntity(int aX, int aY, int aZ) { TileEntity tTileEntity = getTileEntity(aX, aY, aZ); if (tTileEntity instanceof IGregTechTileEntity) return (IGregTechTileEntity) tTileEntity; return null; }
	@Override public final IGregTechTileEntity getIGregTechTileEntityOffset(int aX, int aY, int aZ) { TileEntity tTileEntity = getTileEntityOffset(aX, aY, aZ); if (tTileEntity instanceof IGregTechTileEntity) return (IGregTechTileEntity) tTileEntity; return null; }
	@Override public final IGregTechTileEntity getIGregTechTileEntityAtSide(byte aSide) { TileEntity tTileEntity = getTileEntityAtSide(aSide); if (tTileEntity instanceof IGregTechTileEntity) return (IGregTechTileEntity) tTileEntity; return null; }
	@Override public final IGregTechTileEntity getIGregTechTileEntityAtSideAndDistance(byte aSide, int aDistance) { TileEntity tTileEntity = getTileEntityAtSideAndDistance(aSide, aDistance); if (tTileEntity instanceof IGregTechTileEntity) return (IGregTechTileEntity) tTileEntity; return null; }

	private boolean skipUnloaded(int aX, int aY, int aZ) {
		return ignoreUnloadedChunks && (aX >> 4 != getXCoord() >> 4 || aZ >> 4 != getZCoord() >> 4) && !world.isBlockLoaded(new BlockPos(aX, aY, aZ));
	}

	@Override
	public final Block getBlock(int aX, int aY, int aZ) {
		if (skipUnloaded(aX, aY, aZ)) return Blocks.AIR;
		return world.getBlockState(new BlockPos(aX, aY, aZ)).getBlock();
	}

	@Override
	public final byte getMetaID(int aX, int aY, int aZ) {
		if (skipUnloaded(aX, aY, aZ)) return 0;
		BlockPos pos = new BlockPos(aX, aY, aZ);
		net.minecraft.block.state.IBlockState state = world.getBlockState(pos);
		return (byte) state.getBlock().getMetaFromState(state);
	}

	@Override
	public final byte getLightLevel(int aX, int aY, int aZ) {
		if (skipUnloaded(aX, aY, aZ)) return 0;
		return (byte) (world.getLightBrightness(new BlockPos(aX, aY, aZ)) * 15);
	}

	@Override
	public final boolean getSky(int aX, int aY, int aZ) {
		if (skipUnloaded(aX, aY, aZ)) return true;
		return world.canSeeSky(new BlockPos(aX, aY, aZ));
	}

	@Override
	public final boolean getOpacity(int aX, int aY, int aZ) {
		if (skipUnloaded(aX, aY, aZ)) return false;
		return GT_Utility.isOpaqueBlock(world, aX, aY, aZ);
	}

	@Override
	public final boolean getAir(int aX, int aY, int aZ) {
		if (skipUnloaded(aX, aY, aZ)) return true;
		return world.isAirBlock(new BlockPos(aX, aY, aZ));
	}

	@Override
	public final TileEntity getTileEntity(int aX, int aY, int aZ) {
		if (skipUnloaded(aX, aY, aZ)) return null;
		return world.getTileEntity(new BlockPos(aX, aY, aZ));
	}

	@Override
	public final TileEntity getTileEntityAtSide(byte aSide) {
		if (aSide >= 0 && aSide < 6) {
			SoftReference<TileEntity> reference = mBufferedTileEntities[aSide];
			if (reference != null && reference.get() != null && !reference.get().isInvalid()) {
				if (reference.get() == this || reference.isEnqueued()) this.clearNullMarkersFromTileEntityBuffer();
				return reference.get();
			}
			TileEntity tile = getTileEntity(getOffsetX(aSide, 1), getOffsetY(aSide, 1), getOffsetZ(aSide, 1));
			mBufferedTileEntities[aSide] = new SoftReference<TileEntity>(tile);
			return tile;
		}
		return null;
	}

	@Override
	public void validate() {
		clearNullMarkersFromTileEntityBuffer();
		super.validate();
	}

	@Override
	public void invalidate() {
		clearNullMarkersFromTileEntityBuffer();
		super.invalidate();
	}

	@Override
	public void onChunkUnload() {
		clearNullMarkersFromTileEntityBuffer();
		super.onChunkUnload();
	}

	public final void onAdjacentBlockChange(int aX, int aY, int aZ) {
		clearNullMarkersFromTileEntityBuffer();
	}

	@Override
	public final void sendBlockEvent(byte aID, byte aValue) {
		try {
			world.addBlockEvent(getPos(), getBlockOffset(0, 0, 0), aID, aValue);
		} catch (Throwable e) {
			if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);
		}
	}
}
