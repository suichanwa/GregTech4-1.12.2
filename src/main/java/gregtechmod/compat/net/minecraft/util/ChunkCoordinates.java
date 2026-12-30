package gregtechmod.compat.net.minecraft.util;

/**
 * Stand-in for the 1.7.10 coordinate tuple. 1.12.2 uses {@link BlockPos}.
 * Kept so the sensor kit can store a target until that item is rewritten.
 */
public class ChunkCoordinates {
    public int posX;
    public int posY;
    public int posZ;

    public ChunkCoordinates() {}

    public ChunkCoordinates(int x, int y, int z) {
        this.posX = x;
        this.posY = y;
        this.posZ = z;
    }
}
