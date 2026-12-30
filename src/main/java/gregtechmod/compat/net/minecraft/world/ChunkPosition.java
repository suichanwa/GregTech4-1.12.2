package gregtechmod.compat.net.minecraft.world;

/**
 * 1.7.10 position type. 1.12.2 uses {@link net.minecraft.util.math.BlockPos}.
 * GregTech pump scans still store this type.
 */
public class ChunkPosition {
	public final int chunkPosX;
	public final int chunkPosY;
	public final int chunkPosZ;

	public ChunkPosition(int x, int y, int z) {
		this.chunkPosX = x;
		this.chunkPosY = y;
		this.chunkPosZ = z;
	}

	@Override
	public boolean equals(Object other) {
		if (!(other instanceof ChunkPosition)) return false;
		ChunkPosition pos = (ChunkPosition) other;
		return chunkPosX == pos.chunkPosX && chunkPosY == pos.chunkPosY && chunkPosZ == pos.chunkPosZ;
	}

	@Override
	public int hashCode() {
		return (chunkPosY + chunkPosZ * 31) * 31 + chunkPosX;
	}
}
