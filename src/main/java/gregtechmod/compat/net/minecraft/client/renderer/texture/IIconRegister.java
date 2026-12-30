package gregtechmod.compat.net.minecraft.client.renderer.texture;

import gregtechmod.compat.net.minecraft.util.IIcon;

/**
 * Stand-in for the 1.7.10 icon register. Phase 6 replaces every use.
 * Minecraft 1.12.2 does not ship this class.
 */
public interface IIconRegister {
    IIcon registerIcon(String name);
}
