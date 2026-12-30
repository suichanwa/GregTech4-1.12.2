package gregtechmod.compat.net.minecraft.util;

/**
 * Stand-in for the 1.7.10 icon type. Phase 6 replaces every use with a model.
 * Minecraft 1.12.2 does not ship this class.
 */
public interface IIcon {
    int getIconWidth();

    int getIconHeight();

    float getMinU();

    float getMaxU();

    float getMinV();

    float getMaxV();

    String getIconName();
}
