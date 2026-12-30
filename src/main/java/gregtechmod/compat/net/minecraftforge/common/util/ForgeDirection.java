package gregtechmod.compat.net.minecraftforge.common.util;

import net.minecraft.util.EnumFacing;

/**
 * Stand-in for the 1.7.10 side enum. Ordinals of the six directions match
 * {@link EnumFacing}. {@link #UNKNOWN} has no 1.12 equivalent.
 * Forge 1.12.2 does not ship this class.
 */
public enum ForgeDirection {
    DOWN(0, -1, 0),
    UP(0, 1, 0),
    NORTH(0, 0, -1),
    SOUTH(0, 0, 1),
    WEST(-1, 0, 0),
    EAST(1, 0, 0),
    UNKNOWN(0, 0, 0);

    public static final ForgeDirection[] VALID_DIRECTIONS = {DOWN, UP, NORTH, SOUTH, WEST, EAST};

    public final int offsetX;
    public final int offsetY;
    public final int offsetZ;
    public final int flag;

    ForgeDirection(int x, int y, int z) {
        this.offsetX = x;
        this.offsetY = y;
        this.offsetZ = z;
        this.flag = 1 << ordinal();
    }

    public static ForgeDirection getOrientation(int id) {
        if (id >= 0 && id < VALID_DIRECTIONS.length) {
            return VALID_DIRECTIONS[id];
        }
        return UNKNOWN;
    }

    /** Left-hand rotations. Same table as Forge 1.7.10 {@code ForgeDirection}. */
    private static final int[][] ROTATION_MATRIX = {
        {0, 1, 4, 5, 3, 2, 6},
        {0, 1, 5, 4, 2, 3, 6},
        {5, 4, 2, 3, 0, 1, 6},
        {4, 5, 2, 3, 1, 0, 6},
        {2, 3, 1, 0, 4, 5, 6},
        {3, 2, 0, 1, 4, 5, 6},
        {0, 1, 2, 3, 4, 5, 6},
    };

    public ForgeDirection getOpposite() {
        switch (this) {
            case DOWN: return UP;
            case UP: return DOWN;
            case NORTH: return SOUTH;
            case SOUTH: return NORTH;
            case WEST: return EAST;
            case EAST: return WEST;
            default: return UNKNOWN;
        }
    }

    public ForgeDirection getRotation(ForgeDirection axis) {
        if (axis == null) return this;
        return getOrientation(ROTATION_MATRIX[axis.ordinal()][ordinal()]);
    }

    /** Null when this is {@link #UNKNOWN}. */
    public EnumFacing getFacing() {
        if (this == UNKNOWN) {
            return null;
        }
        return EnumFacing.VALUES[ordinal()];
    }
}
